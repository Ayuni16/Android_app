package com.example.madlab3.utils

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.madlab3.R
import com.example.madlab3.activities.HabitActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Helper class to handle asynchronous widget updates with Room database
 */
class WidgetUpdateHelper(private val context: Context) {
    private val habitManager = HabitManager(context)
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    /**
     * Update a widget with habit progress data from Room
     */
    fun updateWidget(appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        coroutineScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            
            // Create the widget views
            val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
            
            // Set a loading state - make sure this ID exists in your layout
            views.setTextViewText(R.id.tvWidgetProgress, "Loading...")
            appWidgetManager.updateAppWidget(appWidgetId, views)
            
            // Perform database operations on IO thread
            withContext(Dispatchers.IO) {
                try {
                    // Get habits and progress data
                    val habits = habitManager.getHabits()
                    val progressList = habitManager.getHabitProgressForDate(today)
                    
                    // Calculate completion percentage
                    val totalHabits = habits.size
                    val completedHabits = progressList.count { it.isCompleted }
                    
                    withContext(Dispatchers.Main) {
                        // Update UI with the results
                        if (totalHabits > 0) {
                            views.setTextViewText(
                                R.id.tvWidgetProgress,
                                "$completedHabits/$totalHabits habits completed"
                            )
                        } else {
                            views.setTextViewText(
                                R.id.tvWidgetProgress,
                                "No habits for today"
                            )
                        }
                        
                        // Create a pendingIntent to open the HabitActivity when widget is clicked
                        val intent = Intent(context, HabitActivity::class.java)
                        val pendingIntent = PendingIntent.getActivity(
                            context, 
                            0, 
                            intent, 
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        
                        // Make sure this ID exists in your layout
                        if (views.getLayoutId() > 0) {
                            views.setOnClickPendingIntent(R.id.tvWidgetAction, pendingIntent)
                        }
                        
                        // Update the widget
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                } catch (e: Exception) {
                    // Handle exceptions gracefully
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        views.setTextViewText(R.id.tvWidgetProgress, "Error loading data")
                        appWidgetManager.updateAppWidget(appWidgetId, views)
                    }
                }
            }
        }
    }
}