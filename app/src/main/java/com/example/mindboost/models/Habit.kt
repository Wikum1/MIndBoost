package com.example.mindboost.models

import java.util.Date

/**
 * Data class representing a daily habit
 * @param id Unique identifier for the habit
 * @param name Name of the habit (e.g., "Drink Water", "Meditate")
 * @param description Optional description of the habit
 * @param targetCount Target number of times to complete the habit per day
 * @param currentCount Current completion count for today
 * @param isCompleted Whether the habit is completed for today
 * @param createdAt Date when the habit was created
 * @param color Color theme for the habit (for UI customization)
 */
data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val targetCount: Int = 1,
    val currentCount: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val color: String = "#2196F3" // Default blue color
) {
    /**
     * Calculate completion percentage for the habit
     * @return Percentage of completion (0-100)
     */
    fun getCompletionPercentage(): Int {
        return if (targetCount > 0) {
            ((currentCount.toFloat() / targetCount.toFloat()) * 100).toInt().coerceAtMost(100)
        } else 0
    }
    
    /**
     * Check if habit is fully completed for today
     * @return True if current count >= target count
     */
    fun isFullyCompleted(): Boolean {
        return currentCount >= targetCount
    }
}

