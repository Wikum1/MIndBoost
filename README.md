# MindBoost - Wellness Tracking App

## Overview
MindBoost is a comprehensive Android wellness application designed to help users manage their daily health routines. The app combines multiple features including habit tracking, mood journaling, hydration reminders, and analytics to promote personal wellness.

## Features

### 1. Daily Habit Tracker
- Add, edit, and delete daily wellness habits
- Track completion progress for each day
- Visual progress indicators
- Habit completion statistics

### 2. Mood Journal with Emoji Selector
- Log mood entries with date/time
- Emoji-based mood selection (5 levels)
- Optional text notes for each mood entry
- Calendar view of past moods
- Mood trend analysis

### 3. Hydration Reminder
- Track daily water intake
- Customizable reminder intervals (15 minutes to 4 hours)
- Push notifications for hydration reminders
- Visual water intake progress

### 4. Advanced Features
- **Home Screen Widget**: Shows today's habit completion percentage
- **Sensor Integration**: Accelerometer for step counting and shake detection
- **Mood Trend Charts**: MPAndroidChart integration for visual analytics
- **Responsive Design**: Adapts to phones, tablets, portrait & landscape

## Technical Implementation

### Architecture
- **Fragments/Activities**: Modular screen design
- **ViewPager2**: Smooth tabbed navigation
- **RecyclerView**: Efficient list management
- **Material Design**: Modern UI components

### Data Persistence
- **SharedPreferences**: No database required
- **JSON Serialization**: Gson for data storage
- **Data Models**: Habit, MoodEntry, WellnessData classes

### Intents & Navigation
- **Explicit Intents**: Fragment navigation
- **Implicit Intents**: Sharing mood summaries
- **PendingIntents**: Widget interactions

### State Management
- **SharedPreferences**: User settings persistence
- **Data Manager**: Centralized data handling
- **Session Management**: Retain user settings

## Project Structure

```
app/
├── src/main/
│   ├── java/com/example/mindboost/
│   │   ├── MainActivity.kt                 # Main activity with ViewPager2
│   │   ├── models/                        # Data models
│   │   │   ├── Habit.kt
│   │   │   ├── MoodEntry.kt
│   │   │   └── WellnessData.kt
│   │   ├── data/                          # Data management
│   │   │   └── WellnessDataManager.kt
│   │   ├── fragments/                     # UI fragments
│   │   │   ├── HabitsFragment.kt
│   │   │   ├── MoodJournalFragment.kt
│   │   │   ├── HydrationFragment.kt
│   │   │   ├── AnalyticsFragment.kt
│   │   │   └── SettingsFragment.kt
│   │   ├── adapters/                      # RecyclerView adapters
│   │   │   ├── HabitsAdapter.kt
│   │   │   └── MoodEntriesAdapter.kt
│   │   ├── services/                      # Background services
│   │   │   ├── HydrationNotificationService.kt
│   │   │   └── SensorService.kt
│   │   └── widget/                        # Home screen widget
│   │       └── WellnessWidgetProvider.kt
│   └── res/
│       ├── layout/                        # UI layouts
│       ├── layout-land/                   # Landscape layouts
│       ├── layout-sw600dp/                # Tablet layouts
│       ├── drawable/                      # Icons and backgrounds
│       ├── values/                        # Colors, strings, themes
│       └── xml/                           # Widget configuration
```

## Dependencies

```kotlin
// Navigation
implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

// ViewPager2
implementation("androidx.viewpager2:viewpager2:1.0.0")

// Charts
implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

// WorkManager for notifications
implementation("androidx.work:work-runtime-ktx:2.9.0")

// Material Design
implementation("com.google.android.material:material:1.10.0")
```

## Color Scheme
- **Primary Blue**: #2196F3
- **Secondary Blue**: #03DAC6
- **Background**: #F5F5F5
- **Text Primary**: #212121
- **Text Secondary**: #757575
- **Success Green**: #4CAF50
- **Error Red**: #F44336

## Key Features Implementation

### 1. Habit Tracking
- CRUD operations for habits
- Progress tracking with visual indicators
- Completion percentage calculation
- Daily reset functionality

### 2. Mood Journaling
- Emoji-based mood selection
- Date/time logging
- Optional text notes
- Mood trend visualization

### 3. Hydration Management
- Water intake tracking
- Customizable reminder intervals
- Notification service integration
- Progress visualization

### 4. Analytics & Charts
- Mood trend line charts
- Habit completion statistics
- Wellness score calculation
- Weekly insights

### 5. Advanced Features
- Home screen widget
- Sensor integration (accelerometer)
- Shake gesture for quick mood entry
- Responsive design for all screen sizes

## Permissions Required
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.VIBRATE" />
```

## Installation & Setup

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run on Android device/emulator

## Testing
- Test on different screen sizes (phone, tablet)
- Test in both portrait and landscape orientations
- Verify notification permissions
- Test widget functionality
- Test sensor integration

## Future Enhancements
- Database integration for better data management
- Cloud backup and sync
- Social features for sharing progress
- Advanced analytics and insights
- Custom themes and personalization

## Academic Context
This project was developed for IT2010 - Mobile Application Development at SLIIT, demonstrating proficiency in:
- Android development with Kotlin
- Material Design principles
- Data persistence without databases
- Sensor integration
- Widget development
- Responsive UI design

## Author
Developed for IT2010 Lab Exam 03 - BSc (Hons) in Information Technology, SLIIT 2025

