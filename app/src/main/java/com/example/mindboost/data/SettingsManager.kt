package com.example.mindboost.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Manager for app settings and user preferences
 * Handles persistence of user settings across sessions
 */
object SettingsManager {
    private var context: Context? = null
    private var prefs: SharedPreferences? = null
    
    // Setting keys
    private const val KEY_FIRST_LAUNCH = "first_launch"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
    private const val KEY_WIDGET_ENABLED = "widget_enabled"
    private const val KEY_DEFAULT_WATER_GOAL = "default_water_goal"
    private const val KEY_MOOD_REMINDERS = "mood_reminders"
    private const val KEY_HABIT_REMINDERS = "habit_reminders"
    private const val KEY_ANALYTICS_ENABLED = "analytics_enabled"
    private const val KEY_LAST_BACKUP = "last_backup"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_APP_VERSION = "app_version"
    
    /**
     * Initialize the settings manager
     */
    fun initialize(context: Context) {
        this.context = context
        this.prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    }
    
    /**
     * Check if this is the first app launch
     */
    fun isFirstLaunch(): Boolean {
        return prefs?.getBoolean(KEY_FIRST_LAUNCH, true) ?: true
    }
    
    /**
     * Mark first launch as completed
     */
    fun setFirstLaunchCompleted() {
        prefs?.edit()?.putBoolean(KEY_FIRST_LAUNCH, false)?.apply()
    }
    
    /**
     * Get theme mode (0 = system, 1 = light, 2 = dark)
     */
    fun getThemeMode(): Int {
        return prefs?.getInt(KEY_THEME_MODE, 0) ?: 0
    }
    
    /**
     * Set theme mode
     */
    fun setThemeMode(mode: Int) {
        prefs?.edit()?.putInt(KEY_THEME_MODE, mode)?.apply()
    }
    
    /**
     * Check if notifications are enabled
     */
    fun areNotificationsEnabled(): Boolean {
        return prefs?.getBoolean(KEY_NOTIFICATIONS_ENABLED, true) ?: true
    }
    
    /**
     * Set notifications enabled/disabled
     */
    fun setNotificationsEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled)?.apply()
    }
    
    /**
     * Check if widget is enabled
     */
    fun isWidgetEnabled(): Boolean {
        return prefs?.getBoolean(KEY_WIDGET_ENABLED, true) ?: true
    }
    
    /**
     * Set widget enabled/disabled
     */
    fun setWidgetEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_WIDGET_ENABLED, enabled)?.apply()
    }
    
    /**
     * Get default water goal (glasses per day)
     */
    fun getDefaultWaterGoal(): Int {
        return prefs?.getInt(KEY_DEFAULT_WATER_GOAL, 8) ?: 8
    }
    
    /**
     * Set default water goal
     */
    fun setDefaultWaterGoal(goal: Int) {
        prefs?.edit()?.putInt(KEY_DEFAULT_WATER_GOAL, goal)?.apply()
    }
    
    /**
     * Check if mood reminders are enabled
     */
    fun areMoodRemindersEnabled(): Boolean {
        return prefs?.getBoolean(KEY_MOOD_REMINDERS, true) ?: true
    }
    
    /**
     * Set mood reminders enabled/disabled
     */
    fun setMoodRemindersEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_MOOD_REMINDERS, enabled)?.apply()
    }
    
    /**
     * Check if habit reminders are enabled
     */
    fun areHabitRemindersEnabled(): Boolean {
        return prefs?.getBoolean(KEY_HABIT_REMINDERS, true) ?: true
    }
    
    /**
     * Set habit reminders enabled/disabled
     */
    fun setHabitRemindersEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_HABIT_REMINDERS, enabled)?.apply()
    }
    
    /**
     * Check if analytics are enabled
     */
    fun isAnalyticsEnabled(): Boolean {
        return prefs?.getBoolean(KEY_ANALYTICS_ENABLED, true) ?: true
    }
    
    /**
     * Set analytics enabled/disabled
     */
    fun setAnalyticsEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_ANALYTICS_ENABLED, enabled)?.apply()
    }
    
    /**
     * Get last backup timestamp
     */
    fun getLastBackupTimestamp(): Long {
        return prefs?.getLong(KEY_LAST_BACKUP, 0) ?: 0
    }
    
    /**
     * Set last backup timestamp
     */
    fun setLastBackupTimestamp(timestamp: Long) {
        prefs?.edit()?.putLong(KEY_LAST_BACKUP, timestamp)?.apply()
    }
    
    /**
     * Get user name
     */
    fun getUserName(): String? {
        return prefs?.getString(KEY_USER_NAME, null)
    }
    
    /**
     * Set user name
     */
    fun setUserName(name: String) {
        prefs?.edit()?.putString(KEY_USER_NAME, name)?.apply()
    }
    
    /**
     * Get app version
     */
    fun getAppVersion(): String? {
        return prefs?.getString(KEY_APP_VERSION, null)
    }
    
    /**
     * Set app version
     */
    fun setAppVersion(version: String) {
        prefs?.edit()?.putString(KEY_APP_VERSION, version)?.apply()
    }
    
    /**
     * Reset all settings to default
     */
    fun resetToDefaults() {
        prefs?.edit()?.clear()?.apply()
    }
    
    /**
     * Export settings as a map
     */
    fun exportSettings(): Map<String, Any?> {
        return mapOf(
            KEY_FIRST_LAUNCH to isFirstLaunch(),
            KEY_THEME_MODE to getThemeMode(),
            KEY_NOTIFICATIONS_ENABLED to areNotificationsEnabled(),
            KEY_WIDGET_ENABLED to isWidgetEnabled(),
            KEY_DEFAULT_WATER_GOAL to getDefaultWaterGoal(),
            KEY_MOOD_REMINDERS to areMoodRemindersEnabled(),
            KEY_HABIT_REMINDERS to areHabitRemindersEnabled(),
            KEY_ANALYTICS_ENABLED to isAnalyticsEnabled(),
            KEY_LAST_BACKUP to getLastBackupTimestamp(),
            KEY_USER_NAME to getUserName(),
            KEY_APP_VERSION to getAppVersion()
        )
    }
    
    /**
     * Import settings from a map
     */
    fun importSettings(settings: Map<String, Any?>) {
        val editor = prefs?.edit() ?: return
        
        settings.forEach { (key, value) ->
            when (key) {
                KEY_FIRST_LAUNCH -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_THEME_MODE -> if (value is Int) editor.putInt(key, value)
                KEY_NOTIFICATIONS_ENABLED -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_WIDGET_ENABLED -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_DEFAULT_WATER_GOAL -> if (value is Int) editor.putInt(key, value)
                KEY_MOOD_REMINDERS -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_HABIT_REMINDERS -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_ANALYTICS_ENABLED -> if (value is Boolean) editor.putBoolean(key, value)
                KEY_LAST_BACKUP -> if (value is Long) editor.putLong(key, value)
                KEY_USER_NAME -> if (value is String) editor.putString(key, value)
                KEY_APP_VERSION -> if (value is String) editor.putString(key, value)
            }
        }
        
        editor.apply()
    }
}

