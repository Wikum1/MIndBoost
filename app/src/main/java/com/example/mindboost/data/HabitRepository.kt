package com.example.mindboost.data

import android.content.Context
import android.content.SharedPreferences
import com.example.mindboost.models.Habit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*
import kotlin.collections.HashMap

/**
 * Repository for managing habit data and daily progress
 */
object HabitRepository {
    private val habits = mutableListOf<Habit>()
    private val dailyProgress = HashMap<String, MutableMap<String, Int>>() // date -> habitId -> count
    private var context: Context? = null
    private val gson = Gson()
    
    /**
     * Initialize the repository with context for persistence
     */
    fun initialize(context: Context) {
        this.context = context
        loadHabits()
        loadDailyProgress()
    }
    
    /**
     * Get SharedPreferences for habits
     */
    private fun getHabitsPrefs(): SharedPreferences? {
        return context?.getSharedPreferences("habits", Context.MODE_PRIVATE)
    }
    
    /**
     * Get SharedPreferences for daily progress
     */
    private fun getProgressPrefs(): SharedPreferences? {
        return context?.getSharedPreferences("daily_progress", Context.MODE_PRIVATE)
    }
    
    /**
     * Load habits from SharedPreferences
     */
    private fun loadHabits() {
        val prefs = getHabitsPrefs() ?: return
        val habitsJson = prefs.getString("habits_list", null)
        if (habitsJson != null) {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                val loadedHabits: List<Habit> = gson.fromJson(habitsJson, type)
                habits.clear()
                habits.addAll(loadedHabits)
            } catch (e: Exception) {
                // If loading fails, start with empty list
                habits.clear()
            }
        }
    }
    
    /**
     * Save habits to SharedPreferences
     */
    private fun saveHabits() {
        val prefs = getHabitsPrefs() ?: return
        val habitsJson = gson.toJson(habits)
        prefs.edit().putString("habits_list", habitsJson).apply()
    }
    
    /**
     * Load daily progress from SharedPreferences
     */
    private fun loadDailyProgress() {
        val prefs = getProgressPrefs() ?: return
        val progressJson = prefs.getString("daily_progress", null)
        if (progressJson != null) {
            try {
                val type = object : TypeToken<HashMap<String, MutableMap<String, Int>>>() {}.type
                val loadedProgress: HashMap<String, MutableMap<String, Int>> = gson.fromJson(progressJson, type)
                dailyProgress.clear()
                dailyProgress.putAll(loadedProgress)
            } catch (e: Exception) {
                // If loading fails, start with empty map
                dailyProgress.clear()
            }
        }
    }
    
    /**
     * Save daily progress to SharedPreferences
     */
    private fun saveDailyProgress() {
        val prefs = getProgressPrefs() ?: return
        val progressJson = gson.toJson(dailyProgress)
        prefs.edit().putString("daily_progress", progressJson).apply()
    }
    
    /**
     * Add a new habit
     */
    fun addHabit(habit: Habit): String {
        val id = UUID.randomUUID().toString()
        val newHabit = habit.copy(id = id)
        habits.add(newHabit)
        saveHabits()
        return id
    }
    
    /**
     * Update an existing habit
     */
    fun updateHabit(habit: Habit) {
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            saveHabits()
        }
    }
    
    /**
     * Delete a habit
     */
    fun deleteHabit(habitId: String) {
        habits.removeAll { it.id == habitId }
        // Remove from daily progress
        dailyProgress.values.forEach { it.remove(habitId) }
        saveHabits()
        saveDailyProgress()
    }
    
    /**
     * Get all habits
     */
    fun getAllHabits(): List<Habit> = habits.toList()
    
    /**
     * Get habit by ID
     */
    fun getHabitById(id: String): Habit? = habits.find { it.id == id }
    
    /**
     * Increment habit count for today
     */
    fun incrementHabitCount(habitId: String) {
        val today = getTodayString()
        val habit = getHabitById(habitId) ?: return
        
        val todayProgress = dailyProgress.getOrPut(today) { mutableMapOf() }
        val currentCount = todayProgress.getOrDefault(habitId, 0)
        val newCount = (currentCount + 1).coerceAtMost(habit.targetCount)
        todayProgress[habitId] = newCount
        saveDailyProgress()
    }
    
    /**
     * Decrement habit count for today
     */
    fun decrementHabitCount(habitId: String) {
        val today = getTodayString()
        val todayProgress = dailyProgress.getOrPut(today) { mutableMapOf() }
        val currentCount = todayProgress.getOrDefault(habitId, 0)
        val newCount = (currentCount - 1).coerceAtLeast(0)
        todayProgress[habitId] = newCount
        saveDailyProgress()
    }
    
    /**
     * Get today's progress for a habit
     */
    fun getTodayProgress(habitId: String): Int {
        val today = getTodayString()
        return dailyProgress[today]?.get(habitId) ?: 0
    }
    
    /**
     * Get habit with today's progress
     */
    fun getHabitWithTodayProgress(habit: Habit): Habit {
        val todayCount = getTodayProgress(habit.id)
        return habit.copy(
            currentCount = todayCount,
            isCompleted = todayCount >= habit.targetCount
        )
    }
    
    /**
     * Get all habits with today's progress
     */
    fun getAllHabitsWithTodayProgress(): List<Habit> {
        return habits.map { getHabitWithTodayProgress(it) }
    }
    
    /**
     * Get completion percentage for today
     */
    fun getTodayCompletionPercentage(): Int {
        val habitsWithProgress = getAllHabitsWithTodayProgress()
        if (habitsWithProgress.isEmpty()) return 0
        
        val totalTarget = habitsWithProgress.sumOf { it.targetCount }
        val totalCompleted = habitsWithProgress.sumOf { it.currentCount }
        
        return if (totalTarget > 0) {
            ((totalCompleted.toFloat() / totalTarget.toFloat()) * 100).toInt()
        } else 0
    }
    
    /**
     * Get today's date as string (YYYY-MM-DD)
     */
    private fun getTodayString(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format("%04d-%02d-%02d", year, month, day)
    }
    
    /**
     * Reset all progress for today
     */
    fun resetTodayProgress() {
        val today = getTodayString()
        dailyProgress.remove(today)
        saveDailyProgress()
    }
    
    /**
     * Clear all habits and progress (for testing or reset)
     */
    fun clearAllData() {
        habits.clear()
        dailyProgress.clear()
        saveHabits()
        saveDailyProgress()
    }
    
    /**
     * Get habit statistics
     */
    fun getHabitStats(): HabitStats {
        val habitsWithProgress = getAllHabitsWithTodayProgress()
        val completedHabits = habitsWithProgress.count { it.isCompleted }
        val totalHabits = habitsWithProgress.size
        val completionPercentage = getTodayCompletionPercentage()
        
        return HabitStats(
            totalHabits = totalHabits,
            completedHabits = completedHabits,
            completionPercentage = completionPercentage
        )
    }
}

/**
 * Data class for habit statistics
 */
data class HabitStats(
    val totalHabits: Int,
    val completedHabits: Int,
    val completionPercentage: Int
)
