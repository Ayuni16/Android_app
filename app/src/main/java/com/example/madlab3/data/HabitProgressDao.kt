package com.example.madlab3.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.madlab3.models.HabitProgress

@Dao
interface HabitProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: HabitProgress)
    
    @Update
    suspend fun updateProgress(progress: HabitProgress): Int

    @Query("SELECT * FROM habit_progress WHERE userId = :userId")
    suspend fun getAllProgressByUser(userId: String): List<HabitProgress>

    @Query("SELECT * FROM habit_progress WHERE date = :date AND userId = :userId")
    suspend fun getProgressByDate(date: String, userId: String): List<HabitProgress>

    @Query("SELECT * FROM habit_progress WHERE habitId = :habitId AND date = :date AND userId = :userId LIMIT 1")
    suspend fun getProgressByHabitAndDate(habitId: String, date: String, userId: String): HabitProgress?
    
    @Query("DELETE FROM habit_progress WHERE habitId = :habitId")
    suspend fun deleteProgressByHabitId(habitId: String)
    
    @Query("DELETE FROM habit_progress WHERE habitId = :habitId AND date = :date")
    suspend fun deleteProgressByHabitAndDate(habitId: String, date: String)
    
    @Query("SELECT COUNT(*) FROM habit_progress WHERE date = :date AND isCompleted = 1 AND userId = :userId")
    suspend fun getCompletedHabitsCountForDate(date: String, userId: String): Int
}