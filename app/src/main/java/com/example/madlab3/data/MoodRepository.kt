package com.example.madlab3.data

import androidx.annotation.WorkerThread
import com.example.madlab3.models.MoodEntry

class MoodRepository(private val moodEntryDao: MoodEntryDao) {
    
    @WorkerThread
    suspend fun getMoodEntries(userId: String): List<MoodEntry> {
        return moodEntryDao.getMoodEntriesByUser(userId)
    }

    @WorkerThread
    suspend fun saveMoodEntry(entry: MoodEntry): Long {
        return moodEntryDao.insertMoodEntry(entry)
    }

    @WorkerThread
    suspend fun updateMoodEntry(entry: MoodEntry): Boolean {
        val result = moodEntryDao.updateMoodEntry(entry)
        return result > 0
    }

    @WorkerThread
    suspend fun deleteMoodEntry(id: Long) {
        moodEntryDao.deleteMoodEntryById(id)
    }
}