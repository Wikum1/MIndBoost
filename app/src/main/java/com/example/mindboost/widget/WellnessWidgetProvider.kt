package com.example.mindboost.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.mindboost.R
import com.example.mindboost.UltraSimpleApp
import com.example.mindboost.data.HabitRepository
import com.example.mindboost.data.MoodRepository
import com.example.mindboost.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * Home screen widget provider for MindBoost wellness tracking
 * Shows today's habit completion percentage and quick stats
 */
class WellnessWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Initialize repositories
        HabitRepository.initialize(context)
        MoodRepository.initialize(context)
        
        // Update all widget instances
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
        super.onDisabled(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        // Handle widget updates
        if (intent.action == ACTION_WIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, WellnessWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_WIDGET_UPDATE = "com.example.mindboost.WIDGET_UPDATE"
        
        fun updateAllWidgets(context: Context) {
            val intent = Intent(context, WellnessWidgetProvider::class.java).apply {
                action = ACTION_WIDGET_UPDATE
            }
            context.sendBroadcast(intent)
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            // Get habit data
            val habitStats = HabitRepository.getHabitStats()
            val habits = HabitRepository.getAllHabitsWithTodayProgress()
            val totalHabits = habits.size
            val completedHabits = habits.count { it.isCompleted }
            val completionPercentage = if (totalHabits > 0) {
                (completedHabits * 100) / totalHabits
            } else 0

            // Get mood data
            val todayMoods = MoodRepository.getTodayMoodEntries()
            val latestMood = todayMoods.firstOrNull()

            // Get water data (from shared preferences for now)
            val sharedPrefs = context.getSharedPreferences("wellness_data", Context.MODE_PRIVATE)
            val waterCount = sharedPrefs.getInt("water_count", 0)

            // Calculate wellness score
            val habitScore = completionPercentage * 0.4
            val moodScore = if (latestMood != null) {
                (latestMood.moodValue * 5.0).coerceAtMost(30.0)
            } else 0.0
            val waterScore = (waterCount * 3.0).coerceAtMost(30.0)
            val wellnessScore = (habitScore + moodScore + waterScore).toInt().coerceAtMost(100)

            // Create pending intent to open the app
            val intent = Intent(context, UltraSimpleApp::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Determine widget size and use appropriate layout
            val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
            val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH)
            val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT)
            
            val views = when {
                minWidth >= 250 && minHeight >= 110 -> {
                    // Large widget
                    val largeViews = RemoteViews(context.packageName, R.layout.widget_wellness_large)
                    updateLargeWidget(largeViews, context, completionPercentage, totalHabits, completedHabits, 
                        waterCount, latestMood, wellnessScore)
                    largeViews
                }
                minWidth >= 180 && minHeight >= 110 -> {
                    // Medium widget
                    val mediumViews = RemoteViews(context.packageName, R.layout.widget_wellness_medium)
                    updateMediumWidget(mediumViews, context, completionPercentage, totalHabits, completedHabits, 
                        waterCount, latestMood)
                    mediumViews
                }
                else -> {
                    // Small widget
                    val smallViews = RemoteViews(context.packageName, R.layout.widget_wellness_small)
                    updateSmallWidget(smallViews, context, completionPercentage, totalHabits, completedHabits)
                    smallViews
                }
            }

            // Set click intent
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            // Update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun updateSmallWidget(
            views: RemoteViews,
            context: Context,
            completionPercentage: Int,
            totalHabits: Int,
            completedHabits: Int
        ) {
            views.setTextViewText(R.id.widget_percentage, "$completionPercentage%")
            views.setProgressBar(R.id.widget_progress_bar, 100, completionPercentage, false)
            views.setTextViewText(R.id.widget_status, "$completedHabits/$totalHabits habits completed")
            
            // Update date
            val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            views.setTextViewText(R.id.widget_date, dateFormat.format(Date()))
        }

        private fun updateMediumWidget(
            views: RemoteViews,
            context: Context,
            completionPercentage: Int,
            totalHabits: Int,
            completedHabits: Int,
            waterCount: Int,
            latestMood: MoodEntry?
        ) {
            views.setTextViewText(R.id.widget_percentage, "$completionPercentage%")
            views.setProgressBar(R.id.widget_progress_bar, 100, completionPercentage, false)
            views.setTextViewText(R.id.widget_status, "$completedHabits/$totalHabits habits completed")
            views.setTextViewText(R.id.widget_water_count, "$waterCount/8 glasses")
            
            // Update mood status
            val moodText = if (latestMood != null) {
                "${latestMood.emoji} ${latestMood.moodText}"
            } else {
                "No mood logged"
            }
            views.setTextViewText(R.id.widget_mood_status, moodText)
            
            // Update date
            val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            views.setTextViewText(R.id.widget_date, dateFormat.format(Date()))
        }

        private fun updateLargeWidget(
            views: RemoteViews,
            context: Context,
            completionPercentage: Int,
            totalHabits: Int,
            completedHabits: Int,
            waterCount: Int,
            latestMood: MoodEntry?,
            wellnessScore: Int
        ) {
            views.setTextViewText(R.id.widget_percentage, "$completionPercentage%")
            views.setProgressBar(R.id.widget_progress_bar, 100, completionPercentage, false)
            views.setTextViewText(R.id.widget_status, "$completedHabits/$totalHabits habits completed")
            views.setTextViewText(R.id.widget_water_count, "$waterCount/8 glasses")
            views.setProgressBar(R.id.widget_water_progress, 8, waterCount, false)
            
            // Update mood status
            if (latestMood != null) {
                views.setTextViewText(R.id.widget_mood_emoji, latestMood.emoji)
                views.setTextViewText(R.id.widget_mood_status, latestMood.moodText)
            } else {
                views.setTextViewText(R.id.widget_mood_emoji, "😊")
                views.setTextViewText(R.id.widget_mood_status, "No mood logged")
            }
            
            // Update wellness score
            views.setTextViewText(R.id.widget_wellness_score, "$wellnessScore%")
            
            // Update date
            val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
            views.setTextViewText(R.id.widget_date, dateFormat.format(Date()))
        }
    }
}
