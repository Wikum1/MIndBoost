package com.example.mindboost.models

import java.util.Date

/**
 * Data class representing overall wellness data for a specific date
 * @param date The date this data represents
 * @param habitsCompleted List of completed habit IDs
 * @param moodEntry Mood entry for this date
 * @param waterIntake Number of glasses of water consumed
 * @param steps Number of steps taken (if step tracking is enabled)
 */
data class WellnessData(
    val date: Date = Date(),
    val habitsCompleted: List<String> = emptyList(),
    val moodEntry: MoodEntry? = null,
    val waterIntake: Int = 0,
    val steps: Int = 0
) {
    /**
     * Calculate overall wellness score for the day
     * @param totalHabits Total number of habits available
     * @return Wellness score from 0-100
     */
    fun getWellnessScore(totalHabits: Int): Int {
        var score = 0
        
        // Habit completion score (40% weight)
        if (totalHabits > 0) {
            val habitScore = (habitsCompleted.size.toFloat() / totalHabits.toFloat()) * 40
            score += habitScore.toInt()
        }
        
        // Mood score (30% weight)
        moodEntry?.let {
            val moodScore = (it.moodValue.toFloat() / 5f) * 30
            score += moodScore.toInt()
        }
        
        // Water intake score (20% weight)
        val waterScore = (waterIntake.toFloat() / 8f) * 20 // Assuming 8 glasses is ideal
        score += waterScore.toInt().coerceAtMost(20)
        
        // Steps score (10% weight)
        val stepsScore = (steps.toFloat() / 10000f) * 10 // Assuming 10k steps is ideal
        score += stepsScore.toInt().coerceAtMost(10)
        
        return score.coerceIn(0, 100)
    }
}

