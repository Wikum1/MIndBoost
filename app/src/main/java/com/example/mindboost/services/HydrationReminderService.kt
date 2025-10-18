package com.example.mindboost.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.example.mindboost.R
import com.example.mindboost.UltraSimpleApp
import com.example.mindboost.WellnessStore
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker for hydration reminders
 */
class HydrationReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            showHydrationNotification()
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun showHydrationNotification() {
        val notificationManager = NotificationManagerCompat.from(applicationContext)
        
        // Create notification channel if needed
        createNotificationChannel()
        
        // Create intent to open the app
        val intent = Intent(applicationContext, UltraSimpleApp::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create "I drank water" action
        val drinkWaterIntent = Intent(applicationContext, HydrationActionReceiver::class.java).apply {
            action = "DRINK_WATER"
        }
        val drinkWaterPendingIntent = PendingIntent.getBroadcast(
            applicationContext, 1, drinkWaterIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create "Snooze" action
        val snoozeIntent = Intent(applicationContext, HydrationActionReceiver::class.java).apply {
            action = "SNOOZE_REMINDER"
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            applicationContext, 2, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("Stay healthy - drink a glass of water")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_water_drop,
                "I Drank Water",
                drinkWaterPendingIntent
            )
            .addAction(
                R.drawable.ic_snooze,
                "Snooze 30min",
                snoozePendingIntent
            )
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Remember to stay hydrated! Drinking water regularly helps maintain your energy levels and overall health.")
            )
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders to drink water throughout the day"
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "hydration_reminders"
        const val NOTIFICATION_ID = 1001
    }
}

/**
 * Broadcast receiver to handle notification actions
 */
class HydrationActionReceiver : android.content.BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "DRINK_WATER" -> {
                // Increment water count
                WellnessStore.waterCount++
                
                // Show confirmation notification
                showConfirmationNotification(context, "Great! Water logged ✅")
                
                // Cancel the reminder notification
                val notificationManager = NotificationManagerCompat.from(context)
                notificationManager.cancel(HydrationReminderWorker.NOTIFICATION_ID)
            }
            "SNOOZE_REMINDER" -> {
                // Schedule a new reminder in 30 minutes
                HydrationReminderManager.scheduleHydrationReminder(context, 30)
                
                // Show snooze confirmation
                showConfirmationNotification(context, "Reminder snoozed for 30 minutes ⏰")
                
                // Cancel the current notification
                val notificationManager = NotificationManagerCompat.from(context)
                notificationManager.cancel(HydrationReminderWorker.NOTIFICATION_ID)
            }
        }
    }

    private fun showConfirmationNotification(context: Context, message: String) {
        val notificationManager = NotificationManagerCompat.from(context)
        
        val notification = NotificationCompat.Builder(context, HydrationReminderWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle("Hydration Update")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1002, notification)
    }
}

/**
 * Manager class for hydration reminders
 */
object HydrationReminderManager {
    private const val WORK_TAG = "hydration_reminder"
    
    /**
     * Schedule recurring hydration reminders
     */
    fun scheduleHydrationReminders(context: Context, intervalMinutes: Int, startHour: Int = 8, endHour: Int = 22) {
        // Cancel existing reminders
        cancelHydrationReminders(context)
        
        // Create constraints
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        // Schedule reminders every intervalMinutes between startHour and endHour
        val currentTime = System.currentTimeMillis()
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = currentTime
        
        // Start from the next hour if current time is before start hour
        if (calendar.get(java.util.Calendar.HOUR_OF_DAY) < startHour) {
            calendar.set(java.util.Calendar.HOUR_OF_DAY, startHour)
            calendar.set(java.util.Calendar.MINUTE, 0)
            calendar.set(java.util.Calendar.SECOND, 0)
        }
        
        var reminderTime = calendar.timeInMillis
        
        // Schedule reminders throughout the day
        while (calendar.get(java.util.Calendar.HOUR_OF_DAY) <= endHour) {
            val workRequest = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
                .setInitialDelay(reminderTime - currentTime, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .addTag(WORK_TAG)
                .build()
            
            WorkManager.getInstance(context).enqueue(workRequest)
            
            // Move to next reminder time
            calendar.add(java.util.Calendar.MINUTE, intervalMinutes)
            reminderTime = calendar.timeInMillis
        }
    }
    
    /**
     * Schedule a single hydration reminder
     */
    fun scheduleHydrationReminder(context: Context, delayMinutes: Int) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()
        
        val workRequest = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
            .setInitialDelay(delayMinutes.toLong(), TimeUnit.MINUTES)
            .setConstraints(constraints)
            .addTag(WORK_TAG)
            .build()
        
        WorkManager.getInstance(context).enqueue(workRequest)
    }
    
    /**
     * Cancel all hydration reminders
     */
    fun cancelHydrationReminders(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG)
    }
    
    /**
     * Check if reminders are enabled
     */
    fun areRemindersEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences("hydration_settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("reminders_enabled", false)
    }
    
    /**
     * Enable or disable reminders
     */
    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences("hydration_settings", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("reminders_enabled", enabled).apply()
        
        if (enabled) {
            val interval = prefs.getInt("reminder_interval", 60) // Default 60 minutes
            val startHour = prefs.getInt("start_hour", 8)
            val endHour = prefs.getInt("end_hour", 22)
            scheduleHydrationReminders(context, interval, startHour, endHour)
        } else {
            cancelHydrationReminders(context)
        }
    }
    
    /**
     * Set reminder interval
     */
    fun setReminderInterval(context: Context, intervalMinutes: Int) {
        val prefs = context.getSharedPreferences("hydration_settings", Context.MODE_PRIVATE)
        prefs.edit().putInt("reminder_interval", intervalMinutes).apply()
        
        if (areRemindersEnabled(context)) {
            val startHour = prefs.getInt("start_hour", 8)
            val endHour = prefs.getInt("end_hour", 22)
            scheduleHydrationReminders(context, intervalMinutes, startHour, endHour)
        }
    }
    
    /**
     * Set reminder time range
     */
    fun setReminderTimeRange(context: Context, startHour: Int, endHour: Int) {
        val prefs = context.getSharedPreferences("hydration_settings", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("start_hour", startHour)
            .putInt("end_hour", endHour)
            .apply()
        
        if (areRemindersEnabled(context)) {
            val interval = prefs.getInt("reminder_interval", 60)
            scheduleHydrationReminders(context, interval, startHour, endHour)
        }
    }
    
    /**
     * Get current reminder settings
     */
    fun getReminderSettings(context: Context): HydrationSettings {
        val prefs = context.getSharedPreferences("hydration_settings", Context.MODE_PRIVATE)
        return HydrationSettings(
            enabled = prefs.getBoolean("reminders_enabled", false),
            intervalMinutes = prefs.getInt("reminder_interval", 60),
            startHour = prefs.getInt("start_hour", 8),
            endHour = prefs.getInt("end_hour", 22)
        )
    }
}

/**
 * Data class for hydration reminder settings
 */
data class HydrationSettings(
    val enabled: Boolean,
    val intervalMinutes: Int,
    val startHour: Int,
    val endHour: Int
)
