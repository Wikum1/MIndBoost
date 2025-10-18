package com.example.mindboost

import com.example.mindboost.data.MoodRepository
import com.example.mindboost.models.MoodEntry
import com.example.mindboost.models.MoodOptions
import org.junit.Test
import org.junit.Assert.*
import java.util.*

/**
 * Unit tests for MoodRepository and editing functionality
 */
class MoodRepositoryTest {
    
    @Test
    fun testAddMoodEntry() {
        val moodEntry = MoodEntry(
            emoji = "😊",
            moodText = "Happy",
            moodValue = 4,
            note = "Feeling great today!"
        )
        
        val moodId = MoodRepository.addMoodEntry(moodEntry)
        assertNotNull(moodId)
        assertTrue(moodId.isNotEmpty())
        
        val retrievedMood = MoodRepository.getMoodEntryById(moodId)
        assertNotNull(retrievedMood)
        assertEquals("😊", retrievedMood?.emoji)
        assertEquals("Happy", retrievedMood?.moodText)
        assertEquals(4, retrievedMood?.moodValue)
    }
    
    @Test
    fun testUpdateMoodEntry() {
        val moodEntry = MoodEntry(
            emoji = "😊",
            moodText = "Happy",
            moodValue = 4,
            note = "Original note"
        )
        
        val moodId = MoodRepository.addMoodEntry(moodEntry)
        val originalMood = MoodRepository.getMoodEntryById(moodId)!!
        
        val updatedMood = originalMood.copy(
            emoji = "😄",
            moodText = "Very Happy",
            moodValue = 5,
            note = "Updated note"
        )
        
        MoodRepository.updateMoodEntry(updatedMood)
        val retrievedMood = MoodRepository.getMoodEntryById(moodId)
        
        assertEquals("😄", retrievedMood?.emoji)
        assertEquals("Very Happy", retrievedMood?.moodText)
        assertEquals(5, retrievedMood?.moodValue)
        assertEquals("Updated note", retrievedMood?.note)
    }
    
    @Test
    fun testDeleteMoodEntry() {
        val moodEntry = MoodEntry(
            emoji = "😢",
            moodText = "Sad",
            moodValue = 2
        )
        
        val moodId = MoodRepository.addMoodEntry(moodEntry)
        assertNotNull(MoodRepository.getMoodEntryById(moodId))
        
        MoodRepository.deleteMoodEntry(moodId)
        assertNull(MoodRepository.getMoodEntryById(moodId))
    }
    
    @Test
    fun testGetTodayMoodEntries() {
        // Clear any existing data first
        MoodRepository.clearAllMoodEntries()
        
        val today = Date()
        val yesterday = Calendar.getInstance().apply {
            time = today
            add(Calendar.DAY_OF_MONTH, -1)
        }.time
        
        val todayMood = MoodEntry(
            emoji = "😊",
            moodText = "Happy",
            moodValue = 4,
            timestamp = today
        )
        
        val yesterdayMood = MoodEntry(
            emoji = "😐",
            moodText = "Neutral",
            moodValue = 3,
            timestamp = yesterday
        )
        
        MoodRepository.addMoodEntry(todayMood)
        MoodRepository.addMoodEntry(yesterdayMood)
        
        val todayMoods = MoodRepository.getTodayMoodEntries()
        // Should have at least 1 mood for today
        assertTrue(todayMoods.isNotEmpty())
        
        // Check that we have the today mood
        val hasTodayMood = todayMoods.any { it.emoji == "😊" }
        assertTrue(hasTodayMood)
    }
    
    @Test
    fun testMoodStats() {
        // Add multiple mood entries
        val moods = listOf(
            MoodEntry(emoji = "😊", moodText = "Happy", moodValue = 4),
            MoodEntry(emoji = "😄", moodText = "Very Happy", moodValue = 5),
            MoodEntry(emoji = "😐", moodText = "Neutral", moodValue = 3)
        )
        
        moods.forEach { MoodRepository.addMoodEntry(it) }
        
        val stats = MoodRepository.getMoodStats()
        assertEquals(3, stats.totalEntries)
        assertTrue(stats.averageMood > 0)
    }
    
    @Test
    fun testMoodOptions() {
        val moodOptions = MoodOptions.MOODS
        assertTrue(moodOptions.isNotEmpty())
        
        val happyMood = moodOptions.find { it.text == "Happy" }
        assertNotNull(happyMood)
        assertEquals("😊", happyMood?.emoji)
        assertEquals(4, happyMood?.value)
    }
}
