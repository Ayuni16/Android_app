package com.example.madlab3.utils

import android.content.Context
import com.example.madlab3.data.AppDatabase
import com.example.madlab3.data.HabitRepository
import com.example.madlab3.models.Habit
import com.example.madlab3.models.HabitProgress
import com.example.madlab3.widgets.HabitProgressWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class HabitManager(private val context: Context) {
    private val habitRepository: HabitRepository
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    private val userManager = UserManager(context)
    
    init {
        val database = AppDatabase.getDatabase(context)
        habitRepository = HabitRepository(database.habitDao(), database.habitProgressDao())
    }

    // Get current user ID (needed for all operations)
    private fun getUserId(): String {
        val currentUser = userManager.getCurrentUserSync()
        return currentUser?.email ?: ""
    }

    // Habit CRUD operations with coroutines
    fun getHabits(): List<Habit> {
        val userId = getUserId()
        return runBlocking {
            habitRepository.getHabits(userId)
        }
    }

    fun saveHabit(habit: Habit) {
        val userId = getUserId()
        val habitWithUser = habit.copy(userId = userId)
        
        coroutineScope.launch {
            habitRepository.saveHabit(habitWithUser)
            // Update widget when a habit is added
            HabitProgressWidget.updateAllWidgets(context)
        }
    }

    fun updateHabit(habit: Habit) {
        val userId = getUserId()
        val habitWithUser = habit.copy(userId = userId)
        
        coroutineScope.launch {
            habitRepository.updateHabit(habitWithUser)
            // Update widget when a habit is updated
            HabitProgressWidget.updateAllWidgets(context)
        }
    }

    fun deleteHabit(habitId: String) {
        coroutineScope.launch {
            habitRepository.deleteHabit(habitId)
            // Update widget when a habit is deleted
            HabitProgressWidget.updateAllWidgets(context)
        }
    }

    // Habit Progress operations with coroutines
    fun getAllHabitProgress(): List<HabitProgress> {
        val userId = getUserId()
        return runBlocking {
            habitRepository.getAllHabitProgress(userId)
        }
    }

    fun getHabitProgressForDate(date: String): List<HabitProgress> {
        val userId = getUserId()
        return runBlocking {
            habitRepository.getHabitProgressForDate(date, userId)
        }
    }

    fun getHabitProgressForDate(date: String, habitId: String): HabitProgress? {
        val userId = getUserId()
        return runBlocking {
            habitRepository.getHabitProgressForDate(date, habitId, userId)
        }
    }

    fun saveHabitProgress(progress: HabitProgress) {
        val userId = getUserId()
        val progressWithUser = progress.copy(userId = userId)
        
        coroutineScope.launch {
            habitRepository.saveHabitProgress(progressWithUser)
            // Update widget when progress changes
            HabitProgressWidget.updateAllWidgets(context)
        }
    }
}