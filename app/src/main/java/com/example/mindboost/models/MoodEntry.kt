package com.example.mindboost.models

import java.util.*

/**
 * Data class representing a mood entry with enhanced tracking
 * @param id Unique identifier for the mood entry
 * @param emoji Emoji representing the mood
 * @param moodText Text description of the mood
 * @param moodValue Numeric value for mood intensity (1-5 scale)
 * @param note Optional note or description
 * @param timestamp Date and time when the mood was logged
 * @param tags Optional tags for categorization
 */
data class MoodEntry(
    val id: String = "",
    val emoji: String = "😊",
    val moodText: String = "Happy",
    val moodValue: Int = 3, // 1 = Very Sad, 2 = Sad, 3 = Neutral, 4 = Happy, 5 = Very Happy
    val note: String = "",
    val timestamp: Date = Date(),
    val tags: List<String> = emptyList()
) {
    /**
     * Get formatted time string for display
     * @return Formatted time string (e.g., "2:30 PM", "Yesterday", "Dec 15")
     */
    fun getFormattedTime(): String {
        val now = Date()
        val diff = now.time - timestamp.time
        
        return when {
            diff < 60 * 1000 -> "Just now"
            diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m ago"
            diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h ago"
            diff < 7 * 24 * 60 * 60 * 1000 -> "${diff / (24 * 60 * 60 * 1000)}d ago"
            else -> {
                val calendar = Calendar.getInstance()
                calendar.time = timestamp
                val month = calendar.get(Calendar.MONTH) + 1
                val day = calendar.get(Calendar.DAY_OF_MONTH)
                "${getMonthName(month)} $day"
            }
        }
    }
    
    /**
     * Get formatted date string for display
     * @return Formatted date string (e.g., "Today", "Yesterday", "Dec 15, 2024")
     */
    fun getFormattedDate(): String {
        val now = Date()
        val today = Calendar.getInstance()
        val entryDate = Calendar.getInstance()
        entryDate.time = timestamp
        
        return when {
            isSameDay(today, entryDate) -> "Today"
            isSameDay(today, entryDate.apply { add(Calendar.DAY_OF_MONTH, -1) }) -> "Yesterday"
            isSameYear(today, entryDate) -> {
                val month = entryDate.get(Calendar.MONTH) + 1
                val day = entryDate.get(Calendar.DAY_OF_MONTH)
                "${getMonthName(month)} $day"
            }
            else -> {
                val month = entryDate.get(Calendar.MONTH) + 1
                val day = entryDate.get(Calendar.DAY_OF_MONTH)
                val year = entryDate.get(Calendar.YEAR)
                "${getMonthName(month)} $day, $year"
            }
        }
    }
    
    /**
     * Get mood intensity color for UI
     * @return Color resource name based on mood value
     */
    fun getMoodColor(): String {
        return when (moodValue) {
            1 -> "#FF5722" // Very Sad - Red
            2 -> "#FF9800" // Sad - Orange
            3 -> "#FFC107" // Neutral - Yellow
            4 -> "#4CAF50" // Happy - Green
            5 -> "#2196F3" // Very Happy - Blue
            else -> "#9E9E9E" // Default - Grey
        }
    }
    
    /**
     * Get mood intensity background color for UI
     * @return Light background color resource name
     */
    fun getMoodBackgroundColor(): String {
        return when (moodValue) {
            1 -> "#FFEBEE" // Very Sad - Light Red
            2 -> "#FFF3E0" // Sad - Light Orange
            3 -> "#FFFDE7" // Neutral - Light Yellow
            4 -> "#E8F5E8" // Happy - Light Green
            5 -> "#E3F2FD" // Very Happy - Light Blue
            else -> "#F5F5F5" // Default - Light Grey
        }
    }
    
    /**
     * Check if mood entry is from today
     * @return True if entry is from today
     */
    fun isToday(): Boolean {
        val today = Calendar.getInstance()
        val entryDate = Calendar.getInstance()
        entryDate.time = timestamp
        return isSameDay(today, entryDate)
    }
    
    /**
     * Check if mood entry is from yesterday
     * @return True if entry is from yesterday
     */
    fun isYesterday(): Boolean {
        val today = Calendar.getInstance()
        val entryDate = Calendar.getInstance()
        entryDate.time = timestamp
        entryDate.add(Calendar.DAY_OF_MONTH, 1)
        return isSameDay(today, entryDate)
    }
    
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    private fun isSameYear(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
    }
    
    private fun getMonthName(month: Int): String {
        val months = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        return months.getOrElse(month - 1) { "Unknown" }
    }
}

/**
 * Companion object with predefined mood options
 */
object MoodOptions {
    val MOODS = listOf(
        MoodOption("😢", "Very Sad", 1, "#FF5722"),
        MoodOption("😔", "Sad", 2, "#FF9800"),
        MoodOption("😐", "Neutral", 3, "#FFC107"),
        MoodOption("😊", "Happy", 4, "#4CAF50"),
        MoodOption("😄", "Very Happy", 5, "#2196F3"),
        MoodOption("😴", "Tired", 2, "#9C27B0"),
        MoodOption("😰", "Anxious", 2, "#795548"),
        MoodOption("😤", "Frustrated", 2, "#F44336"),
        MoodOption("😌", "Peaceful", 4, "#8BC34A"),
        MoodOption("🤗", "Grateful", 5, "#00BCD4"),
        MoodOption("😍", "Excited", 5, "#E91E63"),
        MoodOption("🤔", "Thoughtful", 3, "#607D8B")
    )
    
    val TAGS = listOf(
        "Work", "Family", "Friends", "Health", "Exercise", "Food",
        "Weather", "Travel", "Hobby", "Study", "Sleep", "Social"
    )
}

/**
 * Data class for mood option in selector
 */
data class MoodOption(
    val emoji: String,
    val text: String,
    val value: Int,
    val color: String
)