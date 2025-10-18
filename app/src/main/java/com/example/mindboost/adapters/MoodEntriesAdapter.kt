package com.example.mindboost.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindboost.R
import com.example.mindboost.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * RecyclerView Adapter for displaying mood entries
 * Shows mood history with emoji, date, and notes
 */
class MoodEntriesAdapter(
    private var moodEntriesList: MutableList<MoodEntry>,
    private val onMoodClick: (MoodEntry) -> Unit,
    private val onMoodEdit: (MoodEntry) -> Unit,
    private val onMoodDelete: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodEntriesAdapter.MoodEntryViewHolder>() {
    
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_entry, parent, false)
        return MoodEntryViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        val moodEntry = moodEntriesList[position]
        holder.bind(moodEntry)
    }
    
    override fun getItemCount(): Int = moodEntriesList.size
    
    /**
     * Update the mood entries list and notify adapter
     */
    fun updateMoodEntries(newMoodEntries: List<MoodEntry>) {
        moodEntriesList.clear()
        moodEntriesList.addAll(newMoodEntries)
        notifyDataSetChanged()
    }
    
    /**
     * ViewHolder for mood entry items
     */
    inner class MoodEntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvMoodEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
        private val tvMoodDescription: TextView = itemView.findViewById(R.id.tvMoodDescription)
        private val tvMoodDate: TextView = itemView.findViewById(R.id.tvMoodDate)
        private val tvMoodTime: TextView = itemView.findViewById(R.id.tvMoodTime)
        private val tvMoodNote: TextView = itemView.findViewById(R.id.tvMoodNote)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
        
        fun bind(moodEntry: MoodEntry) {
            tvMoodEmoji.text = moodEntry.emoji
            tvMoodDescription.text = moodEntry.moodText
            tvMoodDate.text = moodEntry.getFormattedDate()
            tvMoodTime.text = moodEntry.getFormattedTime()
            
            // Show note if available
            if (moodEntry.note.isNotEmpty()) {
                tvMoodNote.text = moodEntry.note
                tvMoodNote.visibility = View.VISIBLE
            } else {
                tvMoodNote.visibility = View.GONE
            }
            
            // Set mood color based on mood level
            val moodColor = moodEntry.getMoodColor()
            tvMoodDescription.setTextColor(android.graphics.Color.parseColor(moodColor))
            
            // Set click listeners
            itemView.setOnClickListener { onMoodClick(moodEntry) }
            btnEdit.setOnClickListener { onMoodEdit(moodEntry) }
            btnDelete.setOnClickListener { onMoodDelete(moodEntry) }
        }
    }
}

