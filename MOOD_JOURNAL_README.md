# Mood Journal with Emoji Selector - Feature Documentation

## Overview
The Mood Journal is a comprehensive emotional tracking feature that allows users to log their daily moods with rich emoji selection, detailed notes, and multiple visualization options including both list and calendar views.

## Features

### 🎭 Core Functionality
- **Emoji Selector**: 12 different mood emojis with color-coded buttons
- **Rich Mood Logging**: Log mood with emoji, text description, intensity value (1-5), notes, and tags
- **Date/Time Tracking**: Automatic timestamping with smart relative time display
- **Dual View Modes**: Switch between detailed list view and visual calendar view
- **Mood Statistics**: Real-time insights and mood patterns

### 📊 Data Management
- **Enhanced Mood Model**: Comprehensive data structure with emoji, text, value, notes, tags, and timestamp
- **Mood Repository**: Centralized data management with CRUD operations and analytics
- **Date-based Storage**: Efficient organization by date for quick retrieval
- **Mood Analytics**: Statistics including average mood, distribution, and trends

### 🎨 User Interface
- **Interactive Emoji Grid**: 12 mood options in a 4x3 grid layout
- **Color-coded Selection**: Each mood has its own color theme
- **Tag System**: Categorize moods with predefined tags (Work, Family, Friends, Health, etc.)
- **Note Support**: Optional detailed notes for each mood entry
- **Visual Feedback**: Selected mood preview with confirmation

### 📅 Calendar View
- **Monthly Calendar**: Full calendar grid showing mood entries by day
- **Mood Indicators**: Color-coded dots showing mood intensity
- **Navigation**: Previous/next month navigation
- **Legend**: Visual guide for mood color coding
- **Day Details**: Click on days to see mood entries

### 📝 List View
- **Chronological List**: All mood entries sorted by timestamp (newest first)
- **Rich Cards**: Detailed mood cards with emoji, text, time, notes, and tags
- **Mood Value Display**: Visual intensity indicator (1-5 scale)
- **Edit/Delete Actions**: Full CRUD operations for mood entries
- **Smart Time Display**: Relative time formatting (e.g., "2h ago", "Yesterday")

### 📈 Statistics & Insights
- **Today's Mood Summary**: Quick overview of current day's mood
- **Mood Count**: Number of entries logged today
- **Average Mood**: Calculated mood intensity across all entries
- **Mood Distribution**: Breakdown by mood intensity levels
- **Trend Analysis**: 7-day mood trend visualization

## Technical Implementation

### Data Models
- **MoodEntry.kt**: Core data class with emoji, text, value, notes, tags, and timestamp
- **MoodOption.kt**: Predefined mood options with emoji, text, value, and color
- **MoodStats.kt**: Statistics data class for analytics

### Data Management
- **MoodRepository.kt**: Centralized repository for CRUD operations and analytics
- **Date-based Storage**: HashMap organization for efficient date queries
- **Automatic Sorting**: Entries sorted by timestamp for chronological display

### User Interface
- **Enhanced Mood Cards**: Rich UI with progress indicators, tags, and actions
- **Emoji Selector Dialog**: Interactive mood selection with visual feedback
- **Calendar Grid**: Dynamic calendar generation with mood indicators
- **View Switching**: Seamless toggle between list and calendar views

## Usage Guide

### Logging a Mood
1. Tap "➕ Log Your Mood" button
2. Select an emoji from the 12-option grid
3. Add optional note in the text field
4. Select relevant tags (Work, Family, Friends, etc.)
5. Tap "Log Mood" to save

### Viewing Moods
- **List View**: See all mood entries in chronological order
- **Calendar View**: Visual calendar with mood indicators
- **Today's Summary**: Quick overview of current day's mood

### Managing Moods
- **Edit**: Tap edit button on any mood entry (coming soon)
- **Delete**: Tap delete button with confirmation dialog
- **View Details**: Tap on mood cards to see full details

### Calendar Navigation
- **Month Navigation**: Use arrow buttons to navigate months
- **Mood Indicators**: Colored dots show mood intensity for each day
- **Legend**: Reference guide for mood color coding

## File Structure
```
app/src/main/
├── java/com/example/mindboost/
│   ├── data/
│   │   └── MoodRepository.kt              # Data management
│   ├── models/
│   │   ├── MoodEntry.kt                   # Mood data model
│   │   └── MoodOptions.kt                 # Predefined mood options
│   └── UltraSimpleApp.kt                 # Enhanced MoodFragment
└── res/
    ├── layout/
    │   ├── fragment_mood.xml              # Enhanced mood layout
    │   ├── item_mood.xml                  # Rich mood item layout
    │   ├── dialog_mood_selector.xml       # Emoji selector dialog
    │   └── calendar_mood_view.xml         # Calendar view layout
    ├── drawable/
    │   ├── mood_legend_*.xml              # Calendar legend colors
    │   ├── mood_value_background.xml      # Mood value indicator
    │   ├── note_background.xml            # Note section styling
    │   └── selected_mood_background.xml   # Selected mood highlight
    └── values/
        └── colors.xml                     # Mood color definitions
```

## Key Benefits
- **Emotional Awareness**: Track mood patterns and emotional trends
- **Visual Clarity**: Color-coded system makes mood tracking intuitive
- **Flexibility**: Multiple view options and rich data capture
- **Insights**: Statistical analysis helps understand mood patterns
- **User Experience**: Intuitive emoji selection and smooth navigation

## Mood Options Available
1. 😢 Very Sad (Red) - Value: 1
2. 😔 Sad (Orange) - Value: 2
3. 😐 Neutral (Yellow) - Value: 3
4. 😊 Happy (Green) - Value: 4
5. 😄 Very Happy (Blue) - Value: 5
6. 😴 Tired (Purple) - Value: 2
7. 😰 Anxious (Brown) - Value: 2
8. 😤 Frustrated (Red) - Value: 2
9. 😌 Peaceful (Light Green) - Value: 4
10. 🤗 Grateful (Cyan) - Value: 5
11. 😍 Excited (Pink) - Value: 5
12. 🤔 Thoughtful (Blue Grey) - Value: 3

## Tags Available
- Work, Family, Friends, Health, Exercise, Food, Weather, Travel, Hobby, Study, Sleep, Social

## Future Enhancements
- Mood trend charts and graphs
- Mood reminders and notifications
- Mood journaling prompts
- Export mood data
- Mood correlation with habits
- Advanced analytics and insights
- Mood sharing and social features

