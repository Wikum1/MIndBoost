package com.example.mindboost

import com.example.mindboost.data.HabitRepository
import com.example.mindboost.models.Habit
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for HabitRepository
 */
class HabitRepositoryTest {
    
    @Test
    fun testAddHabit() {
        val habit = Habit(
            name = "Drink Water",
            description = "Stay hydrated",
            targetCount = 8
        )
        
        val habitId = HabitRepository.addHabit(habit)
        assertNotNull(habitId)
        assertTrue(habitId.isNotEmpty())
        
        val retrievedHabit = HabitRepository.getHabitById(habitId)
        assertNotNull(retrievedHabit)
        assertEquals("Drink Water", retrievedHabit?.name)
        assertEquals(8, retrievedHabit?.targetCount)
    }
    
    @Test
    fun testUpdateHabit() {
        val habit = Habit(
            name = "Exercise",
            targetCount = 1
        )
        
        val habitId = HabitRepository.addHabit(habit)
        val updatedHabit = habit.copy(
            id = habitId,
            name = "Daily Exercise",
            targetCount = 2
        )
        
        HabitRepository.updateHabit(updatedHabit)
        val retrievedHabit = HabitRepository.getHabitById(habitId)
        
        assertEquals("Daily Exercise", retrievedHabit?.name)
        assertEquals(2, retrievedHabit?.targetCount)
    }
    
    @Test
    fun testDeleteHabit() {
        val habit = Habit(name = "Test Habit")
        val habitId = HabitRepository.addHabit(habit)
        
        assertNotNull(HabitRepository.getHabitById(habitId))
        
        HabitRepository.deleteHabit(habitId)
        assertNull(HabitRepository.getHabitById(habitId))
    }
    
    @Test
    fun testIncrementHabitCount() {
        val habit = Habit(
            name = "Test Habit",
            targetCount = 3
        )
        val habitId = HabitRepository.addHabit(habit)
        
        // Initially should be 0
        assertEquals(0, HabitRepository.getTodayProgress(habitId))
        
        // Increment twice
        HabitRepository.incrementHabitCount(habitId)
        HabitRepository.incrementHabitCount(habitId)
        
        assertEquals(2, HabitRepository.getTodayProgress(habitId))
    }
    
    @Test
    fun testDecrementHabitCount() {
        val habit = Habit(
            name = "Test Habit",
            targetCount = 5
        )
        val habitId = HabitRepository.addHabit(habit)
        
        // Increment to 3
        HabitRepository.incrementHabitCount(habitId)
        HabitRepository.incrementHabitCount(habitId)
        HabitRepository.incrementHabitCount(habitId)
        
        assertEquals(3, HabitRepository.getTodayProgress(habitId))
        
        // Decrement once
        HabitRepository.decrementHabitCount(habitId)
        
        assertEquals(2, HabitRepository.getTodayProgress(habitId))
    }
    
    @Test
    fun testHabitCompletion() {
        val habit = Habit(
            name = "Test Habit",
            targetCount = 2
        )
        val habitId = HabitRepository.addHabit(habit)
        val habitWithId = HabitRepository.getHabitById(habitId)!!
        
        // Not completed initially
        val habitWithProgress = HabitRepository.getHabitWithTodayProgress(habitWithId)
        assertFalse(habitWithProgress.isCompleted)
        assertEquals(0, habitWithProgress.currentCount)
        
        // Complete the habit
        HabitRepository.incrementHabitCount(habitId)
        HabitRepository.incrementHabitCount(habitId)
        
        val completedHabit = HabitRepository.getHabitWithTodayProgress(habitWithId)
        assertTrue(completedHabit.isCompleted)
        assertEquals(2, completedHabit.currentCount)
        assertEquals(100, completedHabit.getCompletionPercentage())
    }
    
    @Test
    fun testHabitStats() {
        // Add multiple habits
        val habit1 = Habit(name = "Habit 1", targetCount = 2)
        val habit2 = Habit(name = "Habit 2", targetCount = 1)
        
        val id1 = HabitRepository.addHabit(habit1)
        val id2 = HabitRepository.addHabit(habit2)
        
        val stats = HabitRepository.getHabitStats()
        assertEquals(2, stats.totalHabits)
        assertEquals(0, stats.completedHabits)
        assertEquals(0, stats.completionPercentage)
        
        // Complete one habit
        HabitRepository.incrementHabitCount(id1)
        HabitRepository.incrementHabitCount(id1)
        
        val updatedStats = HabitRepository.getHabitStats()
        assertEquals(2, updatedStats.totalHabits)
        assertEquals(1, updatedStats.completedHabits)
        assertTrue(updatedStats.completionPercentage > 0)
    }
}
