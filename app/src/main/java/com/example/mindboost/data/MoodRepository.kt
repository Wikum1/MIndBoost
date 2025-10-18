package com.example.mindboost.data

import android.content.Context
import android.content.SharedPreferences
import com.example.mindboost.models.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*
import kotlin.collections.HashMap

/**
 * Repository for managing mood entries and analytics
 */
object MoodRepository {
    private val moodEntries = mutableListOf<MoodEntry>()
    private val moodByDate = HashMap<String, MutableList<MoodEntry>>() // date -> mood entries
    private var context: Context? = null
    private val gson = Gson()
    
    /**
     * Initialize the repository with context for persistence
     */
    fun initialize(context: Context) {
        this.context = context
        loadMoodEntries()
    }
    
    /**
     * Get SharedPreferences for mood entries
     */
    private fun getMoodPrefs(): SharedPreferences? {
        return context?.getSharedPreferences("mood_entries", Context.MODE_PRIVATE)
    }
    
    /**
     * Load mood entries from SharedPreferences
     */
    private fun loadMoodEntries() {
        val prefs = getMoodPrefs() ?: return
        val moodJson = prefs.getString("mood_entries_list", null)
        if (moodJson != null) {
            try {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedMoods: List<MoodEntry> = gson.fromJson(moodJson, type)
                moodEntries.clear()
                moodEntries.addAll(loadedMoods)
                
                // Rebuild date-based storage
                moodByDate.clear()
                loadedMoods.forEach { mood ->
                    val dateKey = getDateKey(mood.timestamp)
                    moodByDate.getOrPut(dateKey) { mutableListOf() }.add(mood)
                }
            } catch (e: Exception) {
                // If loading fails, start with empty list
                moodEntries.clear()
                moodByDate.clear()
            }
        }
    }
    
    /**
     * Save mood entries to SharedPreferences
     */
    private fun saveMoodEntries() {
        val prefs = getMoodPrefs() ?: return
        val moodJson = gson.toJson(moodEntries)
        prefs.edit().putString("mood_entries_list", moodJson).apply()
    }
    
    /**
     * Add a new mood entry
     */
    fun addMoodEntry(moodEntry: MoodEntry): String {
        val id = UUID.randomUUID().toString()
        val newMoodEntry = moodEntry.copy(id = id)
        moodEntries.add(newMoodEntry)
        
        // Add to date-based storage
        val dateKey = getDateKey(newMoodEntry.timestamp)
        moodByDate.getOrPut(dateKey) { mutableListOf() }.add(newMoodEntry)
        
        // Sort by timestamp (newest first)
        moodEntries.sortByDescending { it.timestamp }
        
        saveMoodEntries()
        return id
    }
    
    /**
     * Update an existing mood entry
     */
    fun updateMoodEntry(moodEntry: MoodEntry) {
        val index = moodEntries.indexOfFirst { it.id == moodEntry.id }
        if (index != -1) {
            val oldEntry = moodEntries[index]
            moodEntries[index] = moodEntry
            
            // Update date-based storage
            val oldDateKey = getDateKey(oldEntry.timestamp)
            val newDateKey = getDateKey(moodEntry.timestamp)
            
            if (oldDateKey != newDateKey) {
                moodByDate[oldDateKey]?.remove(oldEntry)
                moodByDate.getOrPut(newDateKey) { mutableListOf() }.add(moodEntry)
            }
            
            // Re-sort
            moodEntries.sortByDescending { it.timestamp }
            saveMoodEntries()
        }
    }
    
    /**
     * Delete a mood entry
     */
    fun deleteMoodEntry(moodId: String) {
        val moodEntry = moodEntries.find { it.id == moodId }
        if (moodEntry != null) {
            moodEntries.remove(moodEntry)
            val dateKey = getDateKey(moodEntry.timestamp)
            moodByDate[dateKey]?.remove(moodEntry)
            saveMoodEntries()
        }
    }
    
    /**
     * Get all mood entries
     */
    fun getAllMoodEntries(): List<MoodEntry> = moodEntries.toList()
    
    /**
     * Get mood entries for a specific date
     */
    fun getMoodEntriesForDate(date: Date): List<MoodEntry> {
        val dateKey = getDateKey(date)
        return moodByDate[dateKey]?.toList() ?: emptyList()
    }
    
    /**
     * Get mood entries for today
     */
    fun getTodayMoodEntries(): List<MoodEntry> {
        return getMoodEntriesForDate(Date())
    }
    
    /**
     * Get mood entries for a date range
     */
    fun getMoodEntriesForDateRange(startDate: Date, endDate: Date): List<MoodEntry> {
        return moodEntries.filter { 
            it.timestamp >= startDate && it.timestamp <= endDate 
        }
    }
    
    /**
     * Get mood entries grouped by date
     */
    fun getMoodEntriesGroupedByDate(): Map<String, List<MoodEntry>> {
        return moodByDate.mapValues { it.value.toList() }
    }
    
    /**
     * Get recent mood entries (last N days)
     */
    fun getRecentMoodEntries(days: Int = 7): List<MoodEntry> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -days)
        val startDate = calendar.time
        return getMoodEntriesForDateRange(startDate, Date())
    }
    
    /**
     * Get mood statistics
     */
    fun getMoodStats(): MoodStats {
        val totalEntries = moodEntries.size
        val todayEntries = getTodayMoodEntries().size
        val weekEntries = getRecentMoodEntries(7).size
        
        val averageMood = if (totalEntries > 0) {
            moodEntries.map { it.moodValue }.average()
        } else 0.0
        
        val moodDistribution = moodEntries.groupBy { it.moodValue }
            .mapValues { it.value.size }
        
        val mostCommonMood = moodDistribution.maxByOrNull { it.value }?.key ?: 3
        
        return MoodStats(
            totalEntries = totalEntries,
            todayEntries = todayEntries,
            weekEntries = weekEntries,
            averageMood = averageMood,
            mostCommonMood = mostCommonMood,
            moodDistribution = moodDistribution
        )
    }
    
    /**
     * Get mood trend for the last N days
     */
    fun getMoodTrend(days: Int = 7): List<MoodTrendDay> {
        val calendar = Calendar.getInstance()
        val trends = mutableListOf<MoodTrendDay>()
        
        repeat(days) { i ->
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val date = calendar.time
            val entries = getMoodEntriesForDate(date)
            
            val averageMood = if (entries.isNotEmpty()) {
                entries.map { it.moodValue }.average()
            } else null
            
            trends.add(
                MoodTrendDay(
                    date = date,
                    moodEntries = entries,
                    averageMood = averageMood
                )
            )
        }
        
        return trends.reversed() // Return in chronological order
    }
    
    /**
     * Get mood by ID
     */
    fun getMoodEntryById(id: String): MoodEntry? {
        return moodEntries.find { it.id == id }
    }
    
    /**
     * Get date key for storage (YYYY-MM-DD format)
     */
    private fun getDateKey(date: Date): String {
        val calendar = Calendar.getInstance()
        calendar.time = date
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format("%04d-%02d-%02d", year, month, day)
    }
    
    /**
     * Clear all mood entries (for testing or reset)
     */
    fun clearAllMoodEntries() {
        moodEntries.clear()
        moodByDate.clear()
        saveMoodEntries()
    }
}

/**
 * Data class for mood statistics
 */
data class MoodStats(
    val totalEntries: Int,
    val todayEntries: Int,
    val weekEntries: Int,
    val averageMood: Double,
    val mostCommonMood: Int,
    val moodDistribution: Map<Int, Int>
)

/**
 * Data class for mood trend per day
 */
data class MoodTrendDay(
    val date: Date,
    val moodEntries: List<MoodEntry>,
    val averageMood: Double?
)
