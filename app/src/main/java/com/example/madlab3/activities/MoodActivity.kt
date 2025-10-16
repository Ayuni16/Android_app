package com.example.madlab3.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.madlab3.R
import com.example.madlab3.adapters.MoodEntryAdapter
import com.example.madlab3.fragments.AddMoodDialogFragment
import com.example.madlab3.models.MoodEntry
import com.example.madlab3.utils.MoodManager
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MoodActivity : AppCompatActivity(), AddMoodDialogFragment.MoodDialogListener {
    private lateinit var moodManager: MoodManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MoodEntryAdapter
    private lateinit var moodChart: PieChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood)

        moodManager = MoodManager(this)
        
        // Initialize UI components
        recyclerView = findViewById(R.id.recyclerMoods)
        moodChart = findViewById(R.id.moodChart)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnShare = findViewById<ImageButton>(R.id.btnShare)
        val fabAddMood = findViewById<FloatingActionButton>(R.id.fabAddMood)
        
        // Set up back button
        btnBack.setOnClickListener { finish() }
        
        // Set up share button
        btnShare.setOnClickListener { shareMoodSummary() }
        
        // Set up RecyclerView
        setupRecyclerView()
        
        // Set up mood chart
        setupMoodChart()
        
        // Set up FAB for adding moods
        fabAddMood.setOnClickListener {
            val dialogFragment = AddMoodDialogFragment()
            dialogFragment.show(supportFragmentManager, "AddMoodDialog")
        }
    }

    private fun setupRecyclerView() {
        adapter = MoodEntryAdapter(moodManager.getMoodEntries()) { moodEntry ->
            // Show edit dialog when mood entry is clicked
            val dialogFragment = AddMoodDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable("mood_entry", moodEntry)
                }
            }
            dialogFragment.show(supportFragmentManager, "EditMoodDialog")
        }
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MoodActivity)
            adapter = this@MoodActivity.adapter
        }
    }
    
    private fun setupMoodChart() {
        // Get mood entries for the past 7 days
        val pastWeekEntries = getLastWeekMoodData()
        
        // Map to count occurrences of each mood
        val moodCounts = mutableMapOf<String, Int>()
        
        // Count mood occurrences
        pastWeekEntries.forEach { entry ->
            val mood = entry.mood
            moodCounts[mood] = (moodCounts[mood] ?: 0) + 1
        }
        
        // Create pie entries
        val entries = ArrayList<PieEntry>()
        val colors = ArrayList<Int>()
        
        // Add entries for each mood type
        moodCounts.forEach { (mood, count) ->
            entries.add(PieEntry(count.toFloat(), mood))
            
            // Add a color based on mood
            val color = when(mood) {
                "Excited" -> Color.rgb(255, 193, 7) // Amber
                "Happy" -> Color.rgb(76, 175, 80) // Green
                "Neutral" -> Color.rgb(33, 150, 243) // Blue
                "Sad" -> Color.rgb(121, 85, 72) // Brown
                "Angry" -> Color.rgb(244, 67, 54) // Red
                else -> Color.rgb(158, 158, 158) // Grey
            }
            colors.add(color)
        }
        
        // If no moods, add a placeholder
        if (entries.isEmpty()) {
            entries.add(PieEntry(1f, getString(R.string.no_moods_recorded)))
            colors.add(Color.LTGRAY)
        }
        
        // Create dataset
        val dataSet = PieDataSet(entries, getString(R.string.mood_distribution))
        dataSet.colors = colors
        dataSet.sliceSpace = 3f
        dataSet.selectionShift = 5f
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = Color.WHITE
        
        // Create PieData and set to chart
        val pieData = PieData(dataSet)
        moodChart.data = pieData
        
        // Style chart
        moodChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            centerText = getString(R.string.your_moods)
            animateY(1000)
            legend.isEnabled = true
        }
        
        // Refresh
        moodChart.invalidate()
    }
    
    private fun getLastWeekMoodData(): List<MoodEntry> {
        val allEntries = moodManager.getMoodEntries()
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7) // One week ago
        
        val cutoffDate = calendar.time
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        // Find entries from the last 7 days, and take the most recent for each day
        return allEntries
            .groupBy { it.date }
            .filter {
                try {
                    val entryDate = dateFormat.parse(it.key)
                    entryDate != null && entryDate.after(cutoffDate)
                } catch (e: Exception) {
                    false
                }
            }
            .map { it.value.maxByOrNull { entry -> entry.id } ?: it.value.first() }
    }
    
    private fun shareMoodSummary() {
        val moodEntries = moodManager.getMoodEntries().take(10) // Get the most recent 10 entries
        
        // Create a summary text
        val summary = buildString {
            append(getString(R.string.share_mood_summary_title))
            append("\n\n")
            
            if (moodEntries.isEmpty()) {
                append(getString(R.string.no_mood_entries))
            } else {
                moodEntries.forEach { entry ->
                    append("${entry.date} (${entry.time}): ${entry.emoji} ${entry.mood}")
                    if (entry.note.isNotEmpty()) {
                        append(" - \"${entry.note}\"")
                    }
                    append("\n")
                }
                
                // Add a conclusion based on the most recent mood
                val mostRecentMood = moodEntries.first()
                append("\n")
                append(getString(R.string.mood_summary_conclusion, mostRecentMood.mood, mostRecentMood.emoji))
            }
        }
        
        // Create a share intent
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_mood_subject))
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        
        // Show the share sheet
        startActivity(Intent.createChooser(intent, getString(R.string.share_mood_via)))
    }

    override fun onMoodAdded(moodEntry: MoodEntry) {
        moodManager.saveMoodEntry(moodEntry)
        refreshData()
    }

    override fun onMoodUpdated(moodEntry: MoodEntry) {
        moodManager.updateMoodEntry(moodEntry)
        refreshData()
    }

    private fun refreshData() {
        // Use the existing adapter.updateData method with latest data
        adapter.updateData(moodManager.getMoodEntries())
        setupMoodChart() // Refresh chart with updated data
    }
}