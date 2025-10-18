package com.example.mindboost

import android.Manifest
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.mindboost.data.HabitRepository
import com.example.mindboost.data.MoodRepository
import com.example.mindboost.data.MoodStats
import com.example.mindboost.data.SettingsManager
import com.example.mindboost.models.Habit
import com.example.mindboost.models.MoodEntry
import com.example.mindboost.models.MoodOptions
import com.example.mindboost.services.HydrationReminderManager
import com.example.mindboost.widget.WellnessWidgetProvider
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import java.util.*

/**
 * Modern wellness app with proper XML layouts
 */
class UltraSimpleApp : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize repositories and settings manager
        HabitRepository.initialize(this)
        MoodRepository.initialize(this)
        SettingsManager.initialize(this)

        // Check if first launch and show welcome if needed
        if (SettingsManager.isFirstLaunch()) {
            showWelcomeDialog()
        }

        setupViewPager()
        setupTabs()
        setupSwipeRefresh()
        
        // Setup toolbar image click listener
        val toolbarImage = findViewById<ImageView>(R.id.toolbarImage)
        toolbarImage.setOnClickListener {
            Toast.makeText(this, "Opening Profile...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
        toolbarImage.isClickable = true
        toolbarImage.isFocusable = true
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        // Update widget when returning to app
        WellnessWidgetProvider.updateAllWidgets(this)
    }

    private fun showWelcomeDialog() {
        AlertDialog.Builder(this)
            .setTitle("Welcome to MindBoost! 🌟")
            .setMessage("Track your daily habits, mood, and hydration to build a healthier lifestyle. Let's start your wellness journey!")
            .setPositiveButton("Get Started") { _, _ ->
                SettingsManager.setFirstLaunchCompleted()
                Toast.makeText(this, "Welcome! Let's begin your wellness journey.", Toast.LENGTH_LONG).show()
            }
            .setCancelable(false)
            .show()
    }

    private fun setupViewPager() {
        viewPager = findViewById(R.id.viewPager)
        val adapter = WellnessPagerAdapter(this)
        viewPager.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)

        // Set refresh colors
        swipeRefreshLayout.setColorSchemeColors(
            ContextCompat.getColor(this, R.color.primary_blue),
            ContextCompat.getColor(this, R.color.mood_accent),
            ContextCompat.getColor(this, R.color.water_primary),
            ContextCompat.getColor(this, R.color.stats_primary)
        )

        // Set refresh listener
        swipeRefreshLayout.setOnRefreshListener {
            refreshCurrentFragment()
        }
    }

    private fun refreshCurrentFragment() {
        val currentFragment = getCurrentFragment()
        when (currentFragment) {
            is HabitsFragment -> currentFragment.refreshData()
            is MoodFragment -> currentFragment.refreshData()
            is WaterFragment -> currentFragment.refreshData()
            is StatsFragment -> currentFragment.refreshData()
            is SettingsFragment -> currentFragment.refreshData()
        }

        // Update widget data
        WellnessWidgetProvider.updateAllWidgets(this)

        // Stop refresh animation after a short delay
        swipeRefreshLayout.postDelayed({
            swipeRefreshLayout.isRefreshing = false
        }, 1000)
    }

    private fun getCurrentFragment(): Fragment? {
        val fragmentManager = supportFragmentManager
        val fragments = fragmentManager.fragments
        return fragments.find { it.isVisible }
    }

    private fun setupTabs() {
        tabLayout = findViewById(R.id.tabLayout)
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Habits"
                1 -> "Mood"
                2 -> "Water"
                3 -> "Stats"
                4 -> "Settings"
                else -> ""
            }
        }.attach()
    }

    inner class WellnessPagerAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount(): Int = 5

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> HabitsFragment()
                1 -> MoodFragment()
                2 -> WaterFragment()
                3 -> StatsFragment()
                4 -> SettingsFragment()
                else -> HabitsFragment()
            }
        }
    }
}

// Simple shared in-memory store so all fragments see the same data
object WellnessStore {
    val habits: MutableList<String> = mutableListOf()
    val moods: MutableList<String> = mutableListOf()
    var waterCount: Int = 0
}

class HabitsFragment : Fragment() {
    private lateinit var habitsContainer: LinearLayout
    private lateinit var emptyState: LinearLayout
    private lateinit var overallProgressBar: ProgressBar
    private lateinit var tvOverallProgress: TextView
    private lateinit var tvOverallProgressText: TextView
    private lateinit var overallProgressCircular: com.google.android.material.progressindicator.CircularProgressIndicator
    private lateinit var tvOverallPercentage: TextView
    private lateinit var chipCompleted: com.google.android.material.chip.Chip
    private lateinit var chipRemaining: com.google.android.material.chip.Chip

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        habitsContainer = view.findViewById(R.id.habitsContainer)
        emptyState = view.findViewById(R.id.emptyState)
        overallProgressBar = view.findViewById(R.id.overallProgressBar)
        tvOverallProgress = view.findViewById(R.id.tvOverallProgress)
        tvOverallProgressText = view.findViewById(R.id.tvOverallProgressText)
        overallProgressCircular = view.findViewById(R.id.overallProgressCircular)
        tvOverallPercentage = view.findViewById(R.id.tvOverallPercentage)
        chipCompleted = view.findViewById(R.id.chipCompleted)
        chipRemaining = view.findViewById(R.id.chipRemaining)

        view.findViewById<Button>(R.id.btnAddHabit).setOnClickListener { showAddHabitDialog() }
        updateHabitsList()
    }

    override fun onResume() {
        super.onResume()
        updateHabitsList()
        // Ensure the top cards are visible when returning
        (view as? android.widget.ScrollView)?.scrollTo(0, 0)
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etHabitDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        val tvTargetCount = dialogView.findViewById<TextView>(R.id.tvTargetCount)
        val btnDecreaseTarget = dialogView.findViewById<Button>(R.id.btnDecreaseTarget)
        val btnIncreaseTarget = dialogView.findViewById<Button>(R.id.btnIncreaseTarget)

        var targetCount = 1
        var selectedColor = "#2196F3"

        // Target count controls
        btnDecreaseTarget.setOnClickListener {
            if (targetCount > 1) {
                targetCount--
                tvTargetCount.text = targetCount.toString()
            }
        }

        btnIncreaseTarget.setOnClickListener {
            if (targetCount < 10) {
                targetCount++
                tvTargetCount.text = targetCount.toString()
            }
        }

        // Color selection
        val colorViews = listOf(
            dialogView.findViewById<View>(R.id.colorOption1),
            dialogView.findViewById<View>(R.id.colorOption2),
            dialogView.findViewById<View>(R.id.colorOption3),
            dialogView.findViewById<View>(R.id.colorOption4),
            dialogView.findViewById<View>(R.id.colorOption5)
        )

        val colors = listOf("#2196F3", "#4CAF50", "#FF9800", "#E91E63", "#9C27B0")

        colorViews.forEachIndexed { index, colorView ->
            colorView.setOnClickListener {
                selectedColor = colors[index]
                // Update visual selection (you could add a border or checkmark)
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Add Habit") { _, _ ->
                val habitName = etHabitName.text.toString().trim()
                val habitDescription = etHabitDescription.text.toString().trim()

                if (habitName.isNotEmpty()) {
                    val habit = Habit(
                        name = habitName,
                        description = habitDescription,
                        targetCount = targetCount,
                        color = selectedColor
                    )

                    HabitRepository.addHabit(habit)
                    Toast.makeText(requireContext(), "Habit added: $habitName", Toast.LENGTH_SHORT).show()
                    updateHabitsList()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etHabitDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        val tvTargetCount = dialogView.findViewById<TextView>(R.id.tvTargetCount)
        val btnDecreaseTarget = dialogView.findViewById<Button>(R.id.btnDecreaseTarget)
        val btnIncreaseTarget = dialogView.findViewById<Button>(R.id.btnIncreaseTarget)

        // Pre-fill with existing data
        etHabitName.setText(habit.name)
        etHabitDescription.setText(habit.description)
        tvTargetCount.text = habit.targetCount.toString()

        var targetCount = habit.targetCount
        var selectedColor = habit.color

        // Target count controls
        btnDecreaseTarget.setOnClickListener {
            if (targetCount > 1) {
                targetCount--
                tvTargetCount.text = targetCount.toString()
            }
        }

        btnIncreaseTarget.setOnClickListener {
            if (targetCount < 10) {
                targetCount++
                tvTargetCount.text = targetCount.toString()
            }
        }

        // Color selection
        val colorViews = listOf(
            dialogView.findViewById<View>(R.id.colorOption1),
            dialogView.findViewById<View>(R.id.colorOption2),
            dialogView.findViewById<View>(R.id.colorOption3),
            dialogView.findViewById<View>(R.id.colorOption4),
            dialogView.findViewById<View>(R.id.colorOption5)
        )

        val colors = listOf("#2196F3", "#4CAF50", "#FF9800", "#E91E63", "#9C27B0")

        colorViews.forEachIndexed { index, colorView ->
            colorView.setOnClickListener {
                selectedColor = colors[index]
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Update Habit") { _, _ ->
                val habitName = etHabitName.text.toString().trim()
                val habitDescription = etHabitDescription.text.toString().trim()

                if (habitName.isNotEmpty()) {
                    val updatedHabit = habit.copy(
                        name = habitName,
                        description = habitDescription,
                        targetCount = targetCount,
                        color = selectedColor
                    )

                    HabitRepository.updateHabit(updatedHabit)
                    Toast.makeText(requireContext(), "Habit updated: $habitName", Toast.LENGTH_SHORT).show()
                    updateHabitsList()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateHabitsList() {
        habitsContainer.removeAllViews()

        val habits = HabitRepository.getAllHabitsWithTodayProgress()

        for (habit in habits) {
            val habitView = createHabitItem(habit)
            habitsContainer.addView(habitView)
        }

        updateEmptyState()
        updateOverallProgress()
    }

    private fun createHabitItem(habit: Habit): View {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.item_habit, habitsContainer, false)

        val tvHabitName = view.findViewById<TextView>(R.id.tvHabitName)
        val tvHabitDescription = view.findViewById<TextView>(R.id.tvHabitDescription)
        val tvCompletionStatus = view.findViewById<TextView>(R.id.tvCompletionStatus)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val tvProgressText = view.findViewById<TextView>(R.id.tvProgressText)
        val btnIncrement = view.findViewById<Button>(R.id.btnIncrement)
        val btnDecrement = view.findViewById<Button>(R.id.btnDecrement)
        val btnEdit = view.findViewById<Button>(R.id.btnEdit)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        // Set habit data
        tvHabitName.text = habit.name
        if (habit.description.isNotEmpty()) {
            tvHabitDescription.text = habit.description
            tvHabitDescription.visibility = View.VISIBLE
        }

        // Update progress
        val completionPercentage = habit.getCompletionPercentage()
        tvCompletionStatus.text = "${habit.currentCount}/${habit.targetCount}"
        progressBar.progress = completionPercentage
        tvProgressText.text = "$completionPercentage% Complete"

        // Set completion status color
        if (habit.isCompleted) {
            tvCompletionStatus.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark, null))
        } else {
            tvCompletionStatus.setBackgroundColor(resources.getColor(android.R.color.holo_orange_light, null))
        }

        // Button listeners
        btnIncrement.setOnClickListener {
            HabitRepository.incrementHabitCount(habit.id)
            updateHabitsList()
            Toast.makeText(requireContext(), "${habit.name} +1", Toast.LENGTH_SHORT).show()
            WellnessWidgetProvider.updateAllWidgets(requireContext())
        }

        btnDecrement.setOnClickListener {
            HabitRepository.decrementHabitCount(habit.id)
            updateHabitsList()
            Toast.makeText(requireContext(), "${habit.name} -1", Toast.LENGTH_SHORT).show()
            WellnessWidgetProvider.updateAllWidgets(requireContext())
        }

        btnEdit.setOnClickListener {
            showEditHabitDialog(habit)
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete '${habit.name}'?")
                .setPositiveButton("Delete") { _, _ ->
                    HabitRepository.deleteHabit(habit.id)
                    Toast.makeText(requireContext(), "Habit deleted: ${habit.name}", Toast.LENGTH_SHORT).show()
            updateHabitsList()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        return view
    }

    private fun updateEmptyState() {
        val habits = HabitRepository.getAllHabits()
        emptyState.visibility = if (habits.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateOverallProgress() {
        val stats = HabitRepository.getHabitStats()
        val totalTarget = HabitRepository.getAllHabits().sumOf { it.targetCount }
        val totalCompleted = HabitRepository.getAllHabitsWithTodayProgress().sumOf { it.currentCount }

        tvOverallProgress.text = "$totalCompleted/$totalTarget"
        overallProgressBar.progress = stats.completionPercentage
        tvOverallProgressText.text = "${stats.completionPercentage}% Complete"
        overallProgressCircular.progress = stats.completionPercentage
        tvOverallPercentage.text = "${stats.completionPercentage}%"
        chipCompleted.text = "Completed: ${stats.completedHabits}"
        val remaining = (stats.totalHabits - stats.completedHabits).coerceAtLeast(0)
        chipRemaining.text = "Remaining: $remaining"
    }

    fun refreshData() {
        updateHabitsList()
        Toast.makeText(requireContext(), "Habits refreshed! 📋", Toast.LENGTH_SHORT).show()
    }
}

class MoodFragment : Fragment() {
    private lateinit var moodContainer: LinearLayout
    private lateinit var emptyState: LinearLayout
    private lateinit var listViewContainer: LinearLayout
    private lateinit var calendarViewContainer: LinearLayout
    private lateinit var btnListView: Button
    private lateinit var btnCalendarView: Button
    private lateinit var tvTodayMoodEmoji: TextView
    private lateinit var tvTodayMoodText: TextView
    private lateinit var tvMoodCount: TextView
    private lateinit var moodAverageCircular: com.google.android.material.progressindicator.CircularProgressIndicator
    private lateinit var tvMoodAveragePercent: TextView
    private lateinit var chipTodayEntries: com.google.android.material.chip.Chip
    private lateinit var chipTotalEntries: com.google.android.material.chip.Chip
    private lateinit var calendarGrid: LinearLayout
    private lateinit var tvCurrentMonth: TextView
    private lateinit var btnPrevMonth: Button
    private lateinit var btnNextMonth: Button

    private var isListView = true
    private var currentCalendar = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        setupClickListeners()
        updateMoodDisplay()
    }

    override fun onResume() {
        super.onResume()
        updateMoodDisplay()
        // Ensure the top cards are visible when returning
        (view as? android.widget.ScrollView)?.scrollTo(0, 0)
    }

    private fun initializeViews(view: View) {
        moodContainer = view.findViewById(R.id.moodContainer)
        emptyState = view.findViewById(R.id.emptyState)
        listViewContainer = view.findViewById(R.id.listViewContainer)
        calendarViewContainer = view.findViewById(R.id.calendarViewContainer)
        btnListView = view.findViewById(R.id.btnListView)
        btnCalendarView = view.findViewById(R.id.btnCalendarView)
        tvTodayMoodEmoji = view.findViewById(R.id.tvTodayMoodEmoji)
        tvTodayMoodText = view.findViewById(R.id.tvTodayMoodText)
        tvMoodCount = view.findViewById(R.id.tvMoodCount)
        moodAverageCircular = view.findViewById(R.id.moodAverageCircular)
        tvMoodAveragePercent = view.findViewById(R.id.tvMoodAveragePercent)
        chipTodayEntries = view.findViewById(R.id.chipTodayEntries)
        chipTotalEntries = view.findViewById(R.id.chipTotalEntries)
        calendarGrid = view.findViewById(R.id.calendarGrid)
        tvCurrentMonth = view.findViewById(R.id.tvCurrentMonth)
        btnPrevMonth = view.findViewById(R.id.btnPrevMonth)
        btnNextMonth = view.findViewById(R.id.btnNextMonth)
    }

    private fun setupClickListeners() {
        view?.findViewById<Button>(R.id.btnAddMood)?.setOnClickListener { showMoodSelector() }

        btnListView.setOnClickListener { switchToListView() }
        btnCalendarView.setOnClickListener { switchToCalendarView() }
        btnPrevMonth.setOnClickListener { navigateMonth(-1) }
        btnNextMonth.setOnClickListener { navigateMonth(1) }

        // Add some sample data for testing (remove in production)
        addSampleMoodData()
    }

    private fun addSampleMoodData() {
        // Only add sample data if no moods exist
        if (MoodRepository.getAllMoodEntries().isEmpty()) {
            val calendar = Calendar.getInstance()

            // Add moods for the last few days
            repeat(5) { i ->
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_MONTH, -i)

                val moodOptions = listOf(
                    MoodOptions.MOODS[3], // Happy
                    MoodOptions.MOODS[4], // Very Happy
                    MoodOptions.MOODS[2], // Neutral
                    MoodOptions.MOODS[1], // Sad
                    MoodOptions.MOODS[0]  // Very Sad
                )
2
                val selectedMood = moodOptions[i % moodOptions.size]
                val moodEntry = MoodEntry(
                    emoji = selectedMood.emoji,
                    moodText = selectedMood.text,
                    moodValue = selectedMood.value,
                    note = "Sample mood entry for testing",
                    timestamp = calendar.time,
                    tags = listOf("Work", "Family").take(i % 2 + 1)
                )

                MoodRepository.addMoodEntry(moodEntry)
            }
        }
    }

    private fun showMoodSelector() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mood_selector, null)
        val selectedMoodContainer = dialogView.findViewById<LinearLayout>(R.id.selectedMoodContainer)
        val tvSelectedEmoji = dialogView.findViewById<TextView>(R.id.tvSelectedEmoji)
        val tvSelectedMoodText = dialogView.findViewById<TextView>(R.id.tvSelectedMoodText)
        val etMoodNote = dialogView.findViewById<EditText>(R.id.etMoodNote)

        var selectedMood: com.example.mindboost.models.MoodOption? = null

        // Mood button click listeners
        val moodButtons = listOf(
            dialogView.findViewById<Button>(R.id.btnMood1),
            dialogView.findViewById<Button>(R.id.btnMood2),
            dialogView.findViewById<Button>(R.id.btnMood3),
            dialogView.findViewById<Button>(R.id.btnMood4),
            dialogView.findViewById<Button>(R.id.btnMood5),
            dialogView.findViewById<Button>(R.id.btnMood6),
            dialogView.findViewById<Button>(R.id.btnMood7),
            dialogView.findViewById<Button>(R.id.btnMood8),
            dialogView.findViewById<Button>(R.id.btnMood9),
            dialogView.findViewById<Button>(R.id.btnMood10),
            dialogView.findViewById<Button>(R.id.btnMood11),
            dialogView.findViewById<Button>(R.id.btnMood12)
        )

        moodButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                selectedMood = MoodOptions.MOODS[index]
                tvSelectedEmoji.text = selectedMood!!.emoji
                tvSelectedMoodText.text = selectedMood!!.text
                selectedMoodContainer.visibility = View.VISIBLE
            }
        }

        // Tag selection
        val tagChips = listOf(
            dialogView.findViewById<Chip>(R.id.chipWork),
            dialogView.findViewById<Chip>(R.id.chipFamily),
            dialogView.findViewById<Chip>(R.id.chipFriends),
            dialogView.findViewById<Chip>(R.id.chipHealth),
            dialogView.findViewById<Chip>(R.id.chipExercise),
            dialogView.findViewById<Chip>(R.id.chipFood)
        )

        val selectedTags = mutableListOf<String>()
        tagChips.forEach { chip ->
            chip.setOnClickListener {
                if (chip.isChecked) {
                    selectedTags.add(chip.text.toString())
                } else {
                    selectedTags.remove(chip.text.toString())
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Log Mood") { _, _ ->
                if (selectedMood != null) {
                    val moodEntry = MoodEntry(
                        emoji = selectedMood!!.emoji,
                        moodText = selectedMood!!.text,
                        moodValue = selectedMood!!.value,
                        note = etMoodNote.text.toString().trim(),
                        tags = selectedTags
                    )

                    MoodRepository.addMoodEntry(moodEntry)
                    Toast.makeText(requireContext(), "Mood logged: ${selectedMood!!.text}", Toast.LENGTH_SHORT).show()
                    updateMoodDisplay()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())

                    // Force refresh calendar view if currently viewing calendar
                    if (!isListView) {
                        println("Mood Debug: Forcing calendar refresh after mood addition")
                        updateCalendarView()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun switchToListView() {
        isListView = true
        btnListView.setBackgroundColor(resources.getColor(R.color.primary_blue, null))
        btnCalendarView.setBackgroundColor(resources.getColor(R.color.text_secondary, null))
        listViewContainer.visibility = View.VISIBLE
        calendarViewContainer.visibility = View.GONE
        updateMoodList()
    }

    private fun switchToCalendarView() {
        println("Mood Debug: switchToCalendarView called")
        isListView = false
        btnCalendarView.setBackgroundColor(resources.getColor(R.color.primary_blue, null))
        btnListView.setBackgroundColor(resources.getColor(R.color.text_secondary, null))
        calendarViewContainer.visibility = View.VISIBLE
        listViewContainer.visibility = View.GONE
        println("Mood Debug: Calendar view container visibility set to VISIBLE")
        updateCalendarView()
    }

    private fun navigateMonth(direction: Int) {
        currentCalendar.add(Calendar.MONTH, direction)
        updateCalendarView()
    }

    private fun updateMoodDisplay() {
        updateTodayMood()
        println("Mood Debug: updateMoodDisplay called, isListView = $isListView")
        if (isListView) {
            updateMoodList()
        } else {
            updateCalendarView()
        }
        updateEmptyState()
    }

    private fun updateTodayMood() {
        val todayMoods = MoodRepository.getTodayMoodEntries()
        if (todayMoods.isNotEmpty()) {
            val latestMood = todayMoods.first()
            tvTodayMoodEmoji.text = latestMood.emoji
            tvTodayMoodText.text = latestMood.moodText
            tvMoodCount.text = "${todayMoods.size} entries today"
        } else {
            tvTodayMoodEmoji.text = "😊"
            tvTodayMoodText.text = "No mood logged today"
            tvMoodCount.text = "0 entries today"
        }

        // Update statistics visuals
        val stats = MoodRepository.getMoodStats()
        val averagePercent = (stats.averageMood / 5.0 * 100).toInt().coerceIn(0, 100)
        moodAverageCircular.progress = averagePercent
        tvMoodAveragePercent.text = "$averagePercent%"
        chipTodayEntries.text = "Today: ${stats.todayEntries}"
        chipTotalEntries.text = "Total: ${stats.totalEntries}"
    }

    private fun updateMoodList() {
        moodContainer.removeAllViews()

        val moodEntries = MoodRepository.getAllMoodEntries()

        for (moodEntry in moodEntries) {
            val moodView = createMoodItem(moodEntry)
            moodContainer.addView(moodView)
        }
    }

    private fun createMoodItem(moodEntry: MoodEntry): View {
        val view = LayoutInflater.from(requireContext()).inflate(R.layout.item_mood, moodContainer, false)

        val tvMoodEmoji = view.findViewById<TextView>(R.id.tvMoodEmoji)
        val tvMoodText = view.findViewById<TextView>(R.id.tvMoodText)
        val tvMoodTime = view.findViewById<TextView>(R.id.tvMoodTime)
        val tvMoodValue = view.findViewById<TextView>(R.id.tvMoodValue)
        val tvMoodNote = view.findViewById<TextView>(R.id.tvMoodNote)
        val tagsContainer = view.findViewById<LinearLayout>(R.id.tagsContainer)
        val btnEditMood = view.findViewById<Button>(R.id.btnEditMood)
        val btnDeleteMood = view.findViewById<Button>(R.id.btnDeleteMood)

        // Set mood data
        tvMoodEmoji.text = moodEntry.emoji
        tvMoodText.text = moodEntry.moodText
        tvMoodTime.text = moodEntry.getFormattedTime()
        tvMoodValue.text = "${moodEntry.moodValue}/5"

        // Set mood value background color
        tvMoodValue.setBackgroundColor(android.graphics.Color.parseColor(moodEntry.getMoodColor()))

        // Show note if available
        if (moodEntry.note.isNotEmpty()) {
            tvMoodNote.text = moodEntry.note
            tvMoodNote.visibility = View.VISIBLE
        }

        // Show tags if available
        if (moodEntry.tags.isNotEmpty()) {
            tagsContainer.visibility = View.VISIBLE
            val tagChips = listOf(
                view.findViewById<Chip>(R.id.chipTag1),
                view.findViewById<Chip>(R.id.chipTag2)
            )

            moodEntry.tags.take(2).forEachIndexed { index, tag ->
                if (index < tagChips.size) {
                    tagChips[index].text = tag
                    tagChips[index].visibility = View.VISIBLE
                }
            }
        }

        // Button listeners
        btnEditMood.setOnClickListener {
            showEditMoodDialog(moodEntry)
        }

        btnDeleteMood.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Mood Entry")
                .setMessage("Are you sure you want to delete this mood entry?")
                .setPositiveButton("Delete") { _, _ ->
                    MoodRepository.deleteMoodEntry(moodEntry.id)
                    Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
                    updateMoodDisplay()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        return view
    }

    private fun showEditMoodDialog(moodEntry: MoodEntry) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mood_selector, null)
        val selectedMoodContainer = dialogView.findViewById<LinearLayout>(R.id.selectedMoodContainer)
        val tvSelectedEmoji = dialogView.findViewById<TextView>(R.id.tvSelectedEmoji)
        val tvSelectedMoodText = dialogView.findViewById<TextView>(R.id.tvSelectedMoodText)
        val etMoodNote = dialogView.findViewById<EditText>(R.id.etMoodNote)

        // Pre-fill with existing data
        etMoodNote.setText(moodEntry.note)

        // Find and select the current mood
        val currentMoodIndex = MoodOptions.MOODS.indexOfFirst {
            it.emoji == moodEntry.emoji && it.text == moodEntry.moodText
        }

        var selectedMood: com.example.mindboost.models.MoodOption? = if (currentMoodIndex >= 0) {
            MoodOptions.MOODS[currentMoodIndex]
        } else {
            // Fallback to closest match by mood value
            MoodOptions.MOODS.find { it.value == moodEntry.moodValue }
        }

        // Show selected mood
        if (selectedMood != null) {
            tvSelectedEmoji.text = selectedMood.emoji
            tvSelectedMoodText.text = selectedMood.text
            selectedMoodContainer.visibility = View.VISIBLE
        }

        // Mood button click listeners
        val moodButtons = listOf(
            dialogView.findViewById<Button>(R.id.btnMood1),
            dialogView.findViewById<Button>(R.id.btnMood2),
            dialogView.findViewById<Button>(R.id.btnMood3),
            dialogView.findViewById<Button>(R.id.btnMood4),
            dialogView.findViewById<Button>(R.id.btnMood5),
            dialogView.findViewById<Button>(R.id.btnMood6),
            dialogView.findViewById<Button>(R.id.btnMood7),
            dialogView.findViewById<Button>(R.id.btnMood8),
            dialogView.findViewById<Button>(R.id.btnMood9),
            dialogView.findViewById<Button>(R.id.btnMood10),
            dialogView.findViewById<Button>(R.id.btnMood11),
            dialogView.findViewById<Button>(R.id.btnMood12)
        )

        moodButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                selectedMood = MoodOptions.MOODS[index]
                tvSelectedEmoji.text = selectedMood!!.emoji
                tvSelectedMoodText.text = selectedMood!!.text
                selectedMoodContainer.visibility = View.VISIBLE
            }
        }

        // Tag selection - pre-select existing tags
        val tagChips = listOf(
            dialogView.findViewById<Chip>(R.id.chipWork),
            dialogView.findViewById<Chip>(R.id.chipFamily),
            dialogView.findViewById<Chip>(R.id.chipFriends),
            dialogView.findViewById<Chip>(R.id.chipHealth),
            dialogView.findViewById<Chip>(R.id.chipExercise),
            dialogView.findViewById<Chip>(R.id.chipFood)
        )

        val selectedTags = mutableListOf<String>()

        // Pre-select existing tags
        moodEntry.tags.forEach { tag ->
            val chipIndex = when (tag) {
                "Work" -> 0
                "Family" -> 1
                "Friends" -> 2
                "Health" -> 3
                "Exercise" -> 4
                "Food" -> 5
                else -> -1
            }
            if (chipIndex >= 0 && chipIndex < tagChips.size) {
                tagChips[chipIndex].isChecked = true
                selectedTags.add(tag)
            }
        }

        tagChips.forEach { chip ->
            chip.setOnClickListener {
                if (chip.isChecked) {
                    selectedTags.add(chip.text.toString())
                } else {
                    selectedTags.remove(chip.text.toString())
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setTitle("Edit Mood Entry")
            .setPositiveButton("Update Mood") { _, _ ->
                if (selectedMood != null) {
                    val updatedMoodEntry = moodEntry.copy(
                        emoji = selectedMood!!.emoji,
                        moodText = selectedMood!!.text,
                        moodValue = selectedMood!!.value,
                        note = etMoodNote.text.toString().trim(),
                        tags = selectedTags
                    )

                    MoodRepository.updateMoodEntry(updatedMoodEntry)
                    Toast.makeText(requireContext(), "Mood updated: ${selectedMood!!.text}", Toast.LENGTH_SHORT).show()
                    updateMoodDisplay()
                    WellnessWidgetProvider.updateAllWidgets(requireContext())
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateCalendarView() {
        println("Mood Debug: updateCalendarView called")
        val monthNames = arrayOf("January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December")

        val month = monthNames[currentCalendar.get(Calendar.MONTH)]
        val year = currentCalendar.get(Calendar.YEAR)
        tvCurrentMonth.text = "$month $year"

        // Clear existing calendar
        calendarGrid.removeAllViews()
        println("Mood Debug: Calendar grid cleared, about to get mood entries for month")

        // Get mood entries for the current month
        val monthMoods = getMoodEntriesForMonth()
        println("Calendar Debug: Found ${monthMoods.size} days with moods")

        // Create calendar rows
        val calendar = Calendar.getInstance()
        calendar.time = currentCalendar.time
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        println("Calendar Debug: First day of week: $firstDayOfWeek, Days in month: $daysInMonth")

        // Add empty cells for days before the first day of the month
        val firstRow = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }

        for (i in 1 until firstDayOfWeek) {
            val emptyView = createCalendarDayView("", null)
            firstRow.addView(emptyView)
        }

        // Add days of the month
        var currentRow = firstRow
        for (day in 1..daysInMonth) {
            if (currentRow.childCount >= 7) {
                calendarGrid.addView(currentRow)
                currentRow = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = 8 }
                }
            }

            val dayMoods = monthMoods[day] ?: emptyList()
            val dayView = createCalendarDayView(day.toString(), dayMoods)
            currentRow.addView(dayView)
        }

        // Add the last row if it has any days
        if (currentRow.childCount > 0) {
            calendarGrid.addView(currentRow)
        }
    }

    private fun getMoodEntriesForMonth(): Map<Int, List<MoodEntry>> {
        val calendar = Calendar.getInstance()
        calendar.time = currentCalendar.time
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.time

        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.DAY_OF_MONTH, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfMonth = calendar.time

        val monthMoods = MoodRepository.getMoodEntriesForDateRange(startOfMonth, endOfMonth)
        println("Calendar Debug: Found ${monthMoods.size} mood entries for month")
        monthMoods.forEach { entry ->
            println("Calendar Debug: Mood entry - ${entry.emoji} on ${entry.timestamp}")
        }

        val groupedMoods = monthMoods.groupBy { entry ->
            val entryCalendar = Calendar.getInstance()
            entryCalendar.time = entry.timestamp
            entryCalendar.get(Calendar.DAY_OF_MONTH)
        }

        println("Calendar Debug: Grouped moods by day: $groupedMoods")
        return groupedMoods
    }

    private fun createCalendarDayView(dayText: String, moodEntries: List<MoodEntry>?): View {
        println("Calendar Debug: Creating day view for day $dayText with ${moodEntries?.size ?: 0} mood entries")
        val view = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                setMargins(2, 2, 2, 2)
            }
            setPadding(8, 8, 8, 8)
        }

        // Day number
        val dayTextView = TextView(requireContext()).apply {
            text = dayText
            textSize = 14f
            gravity = android.view.Gravity.CENTER
            setTextColor(resources.getColor(R.color.text_primary, null))
        }
        view.addView(dayTextView)

        // Mood indicators
        if (moodEntries != null && moodEntries.isNotEmpty()) {
            println("Calendar Debug: Adding mood indicator for day $dayText, mood value: ${moodEntries.first().moodValue}")
            val moodIndicator = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(16, 16).apply {
                    gravity = android.view.Gravity.CENTER
                    topMargin = 4
                }
                background = when (moodEntries.first().moodValue) {
                    1 -> resources.getDrawable(R.drawable.mood_legend_very_sad, null)
                    2 -> resources.getDrawable(R.drawable.mood_legend_sad, null)
                    3 -> resources.getDrawable(R.drawable.mood_legend_neutral, null)
                    4 -> resources.getDrawable(R.drawable.mood_legend_happy, null)
                    5 -> resources.getDrawable(R.drawable.mood_legend_very_happy, null)
                    else -> resources.getDrawable(R.drawable.mood_legend_neutral, null)
                }
            }
            view.addView(moodIndicator)
        }

        return view
    }

    private fun updateEmptyState() {
        val moodEntries = MoodRepository.getAllMoodEntries()
        emptyState.visibility = if (moodEntries.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun shareMoodSummary() {
        val moodStats = MoodRepository.getMoodStats()
        val recentMoods = MoodRepository.getRecentMoodEntries(7)

        if (recentMoods.isEmpty()) {
            Toast.makeText(requireContext(), "No mood entries to share", Toast.LENGTH_SHORT).show()
            return
        }

        val moodSummary = buildMoodSummary(moodStats, recentMoods)

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, moodSummary)
            putExtra(Intent.EXTRA_SUBJECT, "My MindBoost Mood Summary")
        }

        val chooserIntent = Intent.createChooser(shareIntent, "Share Mood Summary")
        startActivity(chooserIntent)
    }

    private fun buildMoodSummary(stats: MoodStats, recentMoods: List<MoodEntry>): String {
        val calendar = Calendar.getInstance()
        val dateFormat = java.text.SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        val averageMoodText = when {
            stats.averageMood >= 4.5 -> "Very Happy 😊"
            stats.averageMood >= 3.5 -> "Happy 😄"
            stats.averageMood >= 2.5 -> "Neutral 😐"
            stats.averageMood >= 1.5 -> "Sad 😔"
            else -> "Very Sad 😢"
        }

        val recentMoodEntries = recentMoods.take(3).joinToString("\n") { mood ->
            val timeFormat = java.text.SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            "• ${mood.emoji} ${mood.moodText} (${timeFormat.format(mood.timestamp)})"
        }

        return """
            🌟 MindBoost Mood Summary 🌟
            
            📊 Overall Stats:
            • Average Mood: $averageMoodText
            • Total Entries: ${stats.totalEntries}
            • This Week: ${stats.weekEntries} entries
            
            📝 Recent Moods:
            $recentMoodEntries
            
            💭 Keep tracking your wellness journey with MindBoost!
            
            #MindBoost #Wellness #MoodTracking
        """.trimIndent()
    }

    fun refreshData() {
        updateMoodDisplay()
        Toast.makeText(requireContext(), "Mood data refreshed! 😊", Toast.LENGTH_SHORT).show()
    }
}

class WaterFragment : Fragment() {
    private var waterCount = 0
    private lateinit var waterCountText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var waterCircular: com.google.android.material.progressindicator.CircularProgressIndicator
    private lateinit var waterPercentText: TextView
    private lateinit var chipWaterGoal: com.google.android.material.chip.Chip
    private lateinit var chipWaterRemaining: com.google.android.material.chip.Chip

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_water, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        waterCountText = view.findViewById(R.id.tvWaterCount)
        progressBar = view.findViewById(R.id.progressBar)
        waterCircular = view.findViewById(R.id.waterCircular)
        waterPercentText = view.findViewById(R.id.tvWaterPercent)
        chipWaterGoal = view.findViewById(R.id.chipWaterGoal)
        chipWaterRemaining = view.findViewById(R.id.chipWaterRemaining)

        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddWater).setOnClickListener { addWater() }
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnResetWater).setOnClickListener { resetWater() }
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnReminderSettings).setOnClickListener {
            Toast.makeText(requireContext(), "Opening reminder settings...", Toast.LENGTH_SHORT).show()
            showReminderSettings()
        }

        // Initialize from shared store
        waterCount = WellnessStore.waterCount
        updateWaterDisplay()

        // Request notification permission if needed
        requestNotificationPermission()
    }

    override fun onResume() {
        super.onResume()
        // Ensure the top cards are visible when returning
        (view as? android.widget.ScrollView)?.scrollTo(0, 0)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Notification permission granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Notification permission denied. Reminders won't work.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun addWater() {
        waterCount++
        WellnessStore.waterCount = waterCount
        updateWaterDisplay()
        Toast.makeText(requireContext(), "Water added! $waterCount/8", Toast.LENGTH_SHORT).show()

        // Save water count to shared preferences for widget
        val sharedPrefs = requireContext().getSharedPreferences("wellness_data", Context.MODE_PRIVATE)
        sharedPrefs.edit().putInt("water_count", waterCount).apply()

        WellnessWidgetProvider.updateAllWidgets(requireContext())
    }

    private fun resetWater() {
        waterCount = 0
        WellnessStore.waterCount = waterCount
        updateWaterDisplay()
        Toast.makeText(requireContext(), "Water reset", Toast.LENGTH_SHORT).show()

        // Save water count to shared preferences for widget
        val sharedPrefs = requireContext().getSharedPreferences("wellness_data", Context.MODE_PRIVATE)
        sharedPrefs.edit().putInt("water_count", waterCount).apply()

        WellnessWidgetProvider.updateAllWidgets(requireContext())
    }

    private fun updateWaterDisplay() {
        val goal = com.example.mindboost.data.SettingsManager.getDefaultWaterGoal()
        waterCountText.text = "$waterCount / $goal glasses"
        progressBar.max = goal
        progressBar.progress = waterCount
        val percent = (waterCount.toDouble() / goal * 100).toInt().coerceIn(0, 100)
        waterCircular.progress = percent
        waterPercentText.text = "$percent%"
        chipWaterGoal.text = "Goal: $goal"
        val remaining = (goal - waterCount).coerceAtLeast(0)
        chipWaterRemaining.text = "Remaining: $remaining"
    }

    private fun showReminderSettings() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_reminder_settings, null)

        val switchEnableReminders = dialogView.findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.switchEnableReminders)
        val tvIntervalValue = dialogView.findViewById<TextView>(R.id.tvIntervalValue)
        val btnDecreaseInterval = dialogView.findViewById<View>(R.id.btnDecreaseInterval)
        val btnIncreaseInterval = dialogView.findViewById<View>(R.id.btnIncreaseInterval)
        val tvStartHour = dialogView.findViewById<TextView>(R.id.tvStartHour)
        val btnDecreaseStartHour = dialogView.findViewById<View>(R.id.btnDecreaseStartHour)
        val btnIncreaseStartHour = dialogView.findViewById<View>(R.id.btnIncreaseStartHour)
        val tvEndHour = dialogView.findViewById<TextView>(R.id.tvEndHour)
        val btnDecreaseEndHour = dialogView.findViewById<View>(R.id.btnDecreaseEndHour)
        val btnIncreaseEndHour = dialogView.findViewById<View>(R.id.btnIncreaseEndHour)
        val btnTestReminder = dialogView.findViewById<View>(R.id.btnTestReminder)

        // Load current settings
        val settings = HydrationReminderManager.getReminderSettings(requireContext())
        switchEnableReminders.isChecked = settings.enabled

        var intervalMinutes = settings.intervalMinutes
        var startHour = settings.startHour
        var endHour = settings.endHour

        updateIntervalDisplay(tvIntervalValue, intervalMinutes)
        updateHourDisplay(tvStartHour, startHour)
        updateHourDisplay(tvEndHour, endHour)

        // Interval controls
        btnDecreaseInterval.setOnClickListener {
            if (intervalMinutes > 15) {
                intervalMinutes -= 15
                updateIntervalDisplay(tvIntervalValue, intervalMinutes)
            }
        }

        btnIncreaseInterval.setOnClickListener {
            if (intervalMinutes < 240) {
                intervalMinutes += 15
                updateIntervalDisplay(tvIntervalValue, intervalMinutes)
            }
        }

        // Start hour controls
        btnDecreaseStartHour.setOnClickListener {
            if (startHour > 0) {
                startHour--
                updateHourDisplay(tvStartHour, startHour)
            }
        }

        btnIncreaseStartHour.setOnClickListener {
            if (startHour < endHour - 1) {
                startHour++
                updateHourDisplay(tvStartHour, startHour)
            }
        }

        // End hour controls
        btnDecreaseEndHour.setOnClickListener {
            if (endHour > startHour + 1) {
                endHour--
                updateHourDisplay(tvEndHour, endHour)
            }
        }

        btnIncreaseEndHour.setOnClickListener {
            if (endHour < 23) {
                endHour++
                updateHourDisplay(tvEndHour, endHour)
            }
        }

        // Test reminder button
        btnTestReminder.setOnClickListener {
            HydrationReminderManager.scheduleHydrationReminder(requireContext(), 1) // 1 minute test
            Toast.makeText(requireContext(), "Test reminder scheduled for 1 minute!", Toast.LENGTH_SHORT).show()
        }

        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Save Settings") { _, _ ->
                val enabled = switchEnableReminders.isChecked

                if (enabled) {
                    HydrationReminderManager.setReminderInterval(requireContext(), intervalMinutes)
                    HydrationReminderManager.setReminderTimeRange(requireContext(), startHour, endHour)
                    HydrationReminderManager.setRemindersEnabled(requireContext(), true)
                    Toast.makeText(requireContext(), "Hydration reminders enabled!", Toast.LENGTH_SHORT).show()
                } else {
                    HydrationReminderManager.setRemindersEnabled(requireContext(), false)
                    Toast.makeText(requireContext(), "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateIntervalDisplay(textView: TextView, minutes: Int) {
        textView.text = when {
            minutes < 60 -> "$minutes minutes"
            minutes == 60 -> "1 hour"
            minutes % 60 == 0 -> "${minutes / 60} hours"
            else -> "${minutes / 60}h ${minutes % 60}m"
        }
    }

    private fun updateHourDisplay(textView: TextView, hour: Int) {
        val displayHour = when {
            hour == 0 -> "12:00 AM"
            hour < 12 -> "$hour:00 AM"
            hour == 12 -> "12:00 PM"
            else -> "${hour - 12}:00 PM"
        }
        textView.text = displayHour
    }

    fun refreshData() {
        // Reload water count from shared preferences
        val sharedPrefs = requireContext().getSharedPreferences("wellness_data", Context.MODE_PRIVATE)
        waterCount = sharedPrefs.getInt("water_count", 0)
        WellnessStore.waterCount = waterCount
        updateWaterDisplay()
        Toast.makeText(requireContext(), "Water data refreshed! 💧", Toast.LENGTH_SHORT).show()
    }
}

class StatsFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateStats(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { updateStats(it) }
        // Ensure the top cards are visible when returning
        (view as? android.widget.ScrollView)?.scrollTo(0, 0)
    }

    private fun updateStats(view: View) {
        val habitStats = HabitRepository.getHabitStats()
        val moodStats = MoodRepository.getMoodStats()
        val water = WellnessStore.waterCount

        view.findViewById<TextView>(R.id.tvHabitsCount).text = habitStats.totalHabits.toString()
        view.findViewById<TextView>(R.id.tvMoodCount).text = moodStats.totalEntries.toString()
        view.findViewById<TextView>(R.id.tvWaterCount).text = "$water glasses"

        // Enhanced wellness score calculation
        val habitScore = habitStats.completionPercentage * 0.4 // 40% weight for habits
        val moodScore = if (moodStats.averageMood > 0) {
            (moodStats.averageMood * 5.0).coerceAtMost(30.0) // 30% weight for mood (max 30 points)
        } else 0.0
        val waterScore = (water * 3.0).coerceAtMost(30.0) // 30% weight for water (max 30 points)

        val totalScore = (habitScore + moodScore + waterScore).toInt().coerceAtMost(100)
        view.findViewById<TextView>(R.id.tvWellnessScore).text = "$totalScore%"
        view.findViewById<com.google.android.material.progressindicator.CircularProgressIndicator>(R.id.wellnessCircular).progress = totalScore
        view.findViewById<com.google.android.material.chip.Chip>(R.id.chipHabitScore).text = "Habits: ${habitStats.completionPercentage}%"
        val moodPct = if (moodStats.averageMood > 0) (moodStats.averageMood * 20).toInt().coerceAtMost(100) else 0
        view.findViewById<com.google.android.material.chip.Chip>(R.id.chipMoodScore).text = "Mood: ${moodPct}%"
        val waterPct = (water * 3.0).coerceAtMost(30.0).toInt() * (100/30)
        view.findViewById<com.google.android.material.chip.Chip>(R.id.chipWaterScore).text = "Water: ${((water * 3.0).coerceAtMost(30.0)).toInt()}%"

        // Add habit completion details if available
        if (habitStats.totalHabits > 0) {
            // Note: tvHabitDetails would need to be added to the stats layout
            // For now, we'll just log the information
            println("Habit completion: ${habitStats.completedHabits}/${habitStats.totalHabits} habits")
        }

        // Add mood insights if available
        if (moodStats.totalEntries > 0) {
            println("Mood insights: Average mood ${String.format("%.1f", moodStats.averageMood)}/5, ${moodStats.todayEntries} entries today")
        }
    }

    fun refreshData() {
        view?.let { updateStats(it) }
        Toast.makeText(requireContext(), "Statistics refreshed! 📊", Toast.LENGTH_SHORT).show()
    }
}

class SettingsFragment : Fragment() {
    private lateinit var switchNotifications: Switch
    private lateinit var switchWidget: Switch
    private lateinit var switchAnalytics: Switch
    private lateinit var etUserName: EditText
    private lateinit var tvWaterGoal: TextView
    private lateinit var btnDecreaseWaterGoal: Button
    private lateinit var btnIncreaseWaterGoal: Button

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeViews(view)
        loadSettings()
        setupClickListeners()
    }

    private fun initializeViews(view: View) {
        switchNotifications = view.findViewById(R.id.switchNotifications)
        switchWidget = view.findViewById(R.id.switchWidget)
        switchAnalytics = view.findViewById(R.id.switchAnalytics)
        etUserName = view.findViewById(R.id.etUserName)
        tvWaterGoal = view.findViewById(R.id.tvWaterGoal)
        btnDecreaseWaterGoal = view.findViewById(R.id.btnDecreaseWaterGoal)
        btnIncreaseWaterGoal = view.findViewById(R.id.btnIncreaseWaterGoal)
    }

    private fun loadSettings() {
        // Load current settings
        switchNotifications.isChecked = SettingsManager.areNotificationsEnabled()
        switchWidget.isChecked = SettingsManager.isWidgetEnabled()
        switchAnalytics.isChecked = SettingsManager.isAnalyticsEnabled()
        etUserName.setText(SettingsManager.getUserName() ?: "")

        val waterGoal = SettingsManager.getDefaultWaterGoal()
        tvWaterGoal.text = "$waterGoal glasses"
    }

    private fun setupClickListeners() {
        // Notification toggle
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            SettingsManager.setNotificationsEnabled(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Notifications enabled" else "Notifications disabled",
                Toast.LENGTH_SHORT).show()
        }

        // Widget toggle
        switchWidget.setOnCheckedChangeListener { _, isChecked ->
            SettingsManager.setWidgetEnabled(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Widget enabled" else "Widget disabled",
                Toast.LENGTH_SHORT).show()
        }

        // Analytics toggle
        switchAnalytics.setOnCheckedChangeListener { _, isChecked ->
            SettingsManager.setAnalyticsEnabled(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Analytics enabled" else "Analytics disabled",
                Toast.LENGTH_SHORT).show()
        }

        // User name save
        etUserName.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val name = etUserName.text.toString().trim()
                SettingsManager.setUserName(name)
                if (name.isNotEmpty()) {
                    Toast.makeText(requireContext(), "Name saved: $name", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Water goal controls
        btnDecreaseWaterGoal.setOnClickListener {
            val currentGoal = SettingsManager.getDefaultWaterGoal()
            if (currentGoal > 1) {
                val newGoal = currentGoal - 1
                SettingsManager.setDefaultWaterGoal(newGoal)
                tvWaterGoal.text = "$newGoal glasses"
            }
        }

        btnIncreaseWaterGoal.setOnClickListener {
            val currentGoal = SettingsManager.getDefaultWaterGoal()
            if (currentGoal < 20) {
                val newGoal = currentGoal + 1
                SettingsManager.setDefaultWaterGoal(newGoal)
                tvWaterGoal.text = "$newGoal glasses"
            }
        }

        // Clear data button
        view?.findViewById<Button>(R.id.btnClearData)?.setOnClickListener { clearAllData() }

        // Export data button
        view?.findViewById<Button>(R.id.btnExportData)?.setOnClickListener { exportData() }

        // Import data button
        view?.findViewById<Button>(R.id.btnImportData)?.setOnClickListener { importData() }
    }

    private fun clearAllData() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure? This will delete all your data including habits, mood entries, and water tracking.")
            .setPositiveButton("Clear") { _, _ ->
                // Clear all data using repository methods
                HabitRepository.clearAllData()
                MoodRepository.clearAllMoodEntries()

                // Clear water data
                WellnessStore.waterCount = 0

                Toast.makeText(requireContext(), "All data cleared!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetTodayProgress() {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset Today's Progress")
            .setMessage("This will reset all habit progress for today. Are you sure?")
            .setPositiveButton("Reset") { _, _ ->
                HabitRepository.resetTodayProgress()
                Toast.makeText(requireContext(), "Today's progress reset!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun viewHabitStats() {
        val stats = HabitRepository.getHabitStats()
        val message = """
            Total Habits: ${stats.totalHabits}
            Completed Today: ${stats.completedHabits}
            Completion Rate: ${stats.completionPercentage}%
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Habit Statistics")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun exportData() {
        try {
            val habits = HabitRepository.getAllHabits()
            val moods = MoodRepository.getAllMoodEntries()
            val settings = SettingsManager.exportSettings()

            val exportData = mapOf(
                "habits" to habits,
                "moods" to moods,
                "settings" to settings,
                "export_date" to System.currentTimeMillis()
            )

            val gson = com.google.gson.Gson()
            val jsonData = gson.toJson(exportData)

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, jsonData)
                putExtra(Intent.EXTRA_SUBJECT, "MindBoost Data Export")
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Export Data")
            startActivity(chooserIntent)

            SettingsManager.setLastBackupTimestamp(System.currentTimeMillis())
            Toast.makeText(requireContext(), "Data exported successfully!", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun importData() {
        // For now, show a message about manual import
        AlertDialog.Builder(requireContext())
            .setTitle("Import Data")
            .setMessage("To import data, paste the exported JSON data into a text file and share it with MindBoost. This feature will be enhanced in future updates.")
            .setPositiveButton("OK", null)
            .show()
    }

    fun refreshData() {
        loadSettings()
        Toast.makeText(requireContext(), "Settings refreshed! ⚙️", Toast.LENGTH_SHORT).show()
    }
}