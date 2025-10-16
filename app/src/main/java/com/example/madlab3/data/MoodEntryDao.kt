package com.example.madlab3.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.madlab3.models.MoodEntry

@Dao
interface MoodEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodEntry(entry: MoodEntry): Long

    @Update
    suspend fun updateMoodEntry(entry: MoodEntry): Int

    @Delete
    suspend fun deleteMoodEntry(entry: MoodEntry)

    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun deleteMoodEntryById(id: Long)

    @Query("SELECT * FROM mood_entries WHERE userId = :userId ORDER BY id DESC")
    suspend fun getMoodEntriesByUser(userId: String): List<MoodEntry>

    @Query("SELECT * FROM mood_entries WHERE id = :id LIMIT 1")
    suspend fun getMoodEntryById(id: Long): MoodEntry?
}