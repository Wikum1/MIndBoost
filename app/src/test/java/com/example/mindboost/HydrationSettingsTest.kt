package com.example.mindboost

import com.example.mindboost.services.HydrationSettings
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for HydrationSettings data class
 */
class HydrationSettingsTest {
    
    @Test
    fun testHydrationSettingsDataClass() {
        val settings = HydrationSettings(
            enabled = true,
            intervalMinutes = 30,
            startHour = 8,
            endHour = 22
        )
        
        assertTrue("Settings should be enabled", settings.enabled)
        assertEquals("Interval should be 30 minutes", 30, settings.intervalMinutes)
        assertEquals("Start hour should be 8", 8, settings.startHour)
        assertEquals("End hour should be 22", 22, settings.endHour)
    }
    
    @Test
    fun testSettingsValidation() {
        val validSettings = HydrationSettings(
            enabled = true,
            intervalMinutes = 30,
            startHour = 8,
            endHour = 22
        )
        
        assertTrue("Start hour should be less than end hour", 
            validSettings.startHour < validSettings.endHour)
        assertTrue("Interval should be positive", 
            validSettings.intervalMinutes > 0)
        assertTrue("Start hour should be valid", 
            validSettings.startHour >= 0 && validSettings.startHour <= 23)
        assertTrue("End hour should be valid", 
            validSettings.endHour >= 0 && validSettings.endHour <= 23)
    }
    
    @Test
    fun testSettingsEdgeCases() {
        // Test minimum values
        val minSettings = HydrationSettings(
            enabled = false,
            intervalMinutes = 15,
            startHour = 0,
            endHour = 23
        )
        
        assertFalse("Settings should be disabled", minSettings.enabled)
        assertEquals("Minimum interval should be 15", 15, minSettings.intervalMinutes)
        assertEquals("Start hour should be 0", 0, minSettings.startHour)
        assertEquals("End hour should be 23", 23, minSettings.endHour)
    }
    
    @Test
    fun testSettingsEquality() {
        val settings1 = HydrationSettings(
            enabled = true,
            intervalMinutes = 60,
            startHour = 9,
            endHour = 21
        )
        
        val settings2 = HydrationSettings(
            enabled = true,
            intervalMinutes = 60,
            startHour = 9,
            endHour = 21
        )
        
        assertEquals("Settings should be equal", settings1, settings2)
        assertEquals("Settings hash codes should be equal", settings1.hashCode(), settings2.hashCode())
    }
    
    @Test
    fun testSettingsToString() {
        val settings = HydrationSettings(
            enabled = true,
            intervalMinutes = 45,
            startHour = 8,
            endHour = 20
        )
        
        val string = settings.toString()
        assertTrue("String should contain enabled", string.contains("enabled=true"))
        assertTrue("String should contain interval", string.contains("intervalMinutes=45"))
        assertTrue("String should contain start hour", string.contains("startHour=8"))
        assertTrue("String should contain end hour", string.contains("endHour=20"))
    }
}