package com.example.mindboost

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

/**
 * Guaranteed working activity - no external dependencies
 */
class GuaranteedWorkingActivity : AppCompatActivity() {
    
    private lateinit var habitsList: MutableList<String>
    private lateinit var habitsContainer: LinearLayout
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Create layout programmatically - no XML dependencies
        createSimpleLayout()
        
        habitsList = mutableListOf()
    }
    
    private fun createSimpleLayout() {
        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(android.graphics.Color.parseColor("#F5F5F5"))
        }
        
        // Title
        val title = TextView(this).apply {
            text = "🎯 MindBoost Habits"
            textSize = 28f
            setTextColor(android.graphics.Color.parseColor("#2196F3"))
            gravity = android.view.Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }
        
        // Add button
        val addButton = Button(this).apply {
            text = "➕ Add New Habit"
            setBackgroundColor(android.graphics.Color.parseColor("#2196F3"))
            setTextColor(android.graphics.Color.WHITE)
            textSize = 18f
            setPadding(24, 16, 24, 16)
            setOnClickListener { showAddHabitDialog() }
        }
        
        // Habits container
        habitsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 32, 0, 0)
        }
        
        mainLayout.addView(title)
        mainLayout.addView(addButton)
        mainLayout.addView(habitsContainer)
        
        setContentView(mainLayout)
    }
    
    private fun showAddHabitDialog() {
        val input = EditText(this).apply {
            hint = "Enter habit name (e.g., Drink Water)"
            textSize = 16f
            setPadding(16, 16, 16, 16)
        }
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(input)
        }
        
        AlertDialog.Builder(this)
            .setTitle("Add New Habit")
            .setView(layout)
            .setPositiveButton("Add") { _, _ ->
                val habitName = input.text.toString().trim()
                if (habitName.isNotEmpty()) {
                    addHabit(habitName)
                    Toast.makeText(this, "Habit '$habitName' added!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun addHabit(habitName: String) {
        habitsList.add(habitName)
        refreshHabitsDisplay()
    }
    
    private fun refreshHabitsDisplay() {
        habitsContainer.removeAllViews()
        
        habitsList.forEachIndexed { index, habitName ->
            val habitView = createHabitView(habitName, index)
            habitsContainer.addView(habitView)
        }
    }
    
    private fun createHabitView(habitName: String, index: Int): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(android.graphics.Color.WHITE)
            setPadding(24, 24, 24, 24)
        }
        
        // Habit name
        val habitText = TextView(this).apply {
            text = habitName
            textSize = 18f
            setTextColor(android.graphics.Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        
        // Complete button
        val completeButton = Button(this).apply {
            text = "✅"
            setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"))
            setTextColor(android.graphics.Color.WHITE)
            setPadding(16, 8, 16, 8)
            setOnClickListener { 
                Toast.makeText(this@GuaranteedWorkingActivity, "Habit '$habitName' completed!", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Delete button
        val deleteButton = Button(this).apply {
            text = "🗑️"
            setBackgroundColor(android.graphics.Color.parseColor("#F44336"))
            setTextColor(android.graphics.Color.WHITE)
            setPadding(16, 8, 16, 8)
            setOnClickListener { 
                showDeleteConfirmation(habitName, index)
            }
        }
        
        layout.addView(habitText)
        layout.addView(completeButton)
        layout.addView(deleteButton)
        
        return layout
    }
    
    private fun showDeleteConfirmation(habitName: String, index: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '$habitName'?")
            .setPositiveButton("Delete") { _, _ ->
                habitsList.removeAt(index)
                refreshHabitsDisplay()
                Toast.makeText(this, "Habit '$habitName' deleted!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
