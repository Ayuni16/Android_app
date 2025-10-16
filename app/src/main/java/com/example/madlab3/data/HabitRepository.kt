package com.example.madlab3.data

import androidx.annotation.WorkerThread
import com.example.madlab3.models.Habit
import com.example.madlab3.models.HabitProgress

class HabitRepository(
    private val habitDao: HabitDao,
    private val habitProgressDao: HabitProgressDao
) {

    // Habit CRUD operations
    @WorkerThread
    suspend fun getHabits(userId: String): List<Habit> {
        return habitDao.getHabitsByUser(userId)
    }

    @WorkerThread
    suspend fun saveHabit(habit: Habit) {
        habitDao.insertHabit(habit)
    }

    @WorkerThread
    suspend fun updateHabit(habit: Habit): Boolean {
        val result = habitDao.updateHabit(habit)
        return result > 0
    }

    @WorkerThread
    suspend fun deleteHabit(habitId: String) {
        habitDao.deleteHabitById(habitId)
        // Progress will be automatically deleted due to the CASCADE relationship
    }

    // Habit Progress operations
    @WorkerThread
    suspend fun getAllHabitProgress(userId: String): List<HabitProgress> {
        return habitProgressDao.getAllProgressByUser(userId)
    }

    @WorkerThread
    suspend fun getHabitProgressForDate(date: String, userId: String): List<HabitProgress> {
        return habitProgressDao.getProgressByDate(date, userId)
    }

    @WorkerThread
    suspend fun getHabitProgressForDate(date: String, habitId: String, userId: String): HabitProgress? {
        return habitProgressDao.getProgressByHabitAndDate(habitId, date, userId)
    }

    @WorkerThread
    suspend fun saveHabitProgress(progress: HabitProgress) {
        habitProgressDao.insertProgress(progress)
    }
}