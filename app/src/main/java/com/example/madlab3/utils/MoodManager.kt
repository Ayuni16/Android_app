package com.example.madlab3.utils

import android.content.Context
import com.example.madlab3.data.AppDatabase
import com.example.madlab3.data.MoodRepository
import com.example.madlab3.models.MoodEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MoodManager(private val context: Context) {
    private val moodRepository: MoodRepository
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    private val userManager = UserManager(context)
    
    init {
        val database = AppDatabase.getDatabase(context)
        moodRepository = MoodRepository(database.moodEntryDao())
    }

    // Get current user ID (needed for all operations)
    private fun getUserId(): String {
        val currentUser = userManager.getCurrentUserSync()
        return currentUser?.email ?: ""
    }

    // Get all mood entries for the current user
    fun getMoodEntries(): List<MoodEntry> {
        val userId = getUserId()
        return runBlocking {
            moodRepository.getMoodEntries(userId)
        }
    }

    // Save a new mood entry
    fun saveMoodEntry(entry: MoodEntry) {
        val userId = getUserId()
        val entryWithUser = entry.copy(userId = userId)
        
        coroutineScope.launch {
            moodRepository.saveMoodEntry(entryWithUser)
        }
    }

    // Update an existing mood entry
    fun updateMoodEntry(entry: MoodEntry) {
        val userId = getUserId()
        val entryWithUser = entry.copy(userId = userId)
        
        coroutineScope.launch {
            moodRepository.updateMoodEntry(entryWithUser)
        }
    }

    // Delete a mood entry by ID
    fun deleteMoodEntry(id: Long) {
        coroutineScope.launch {
            moodRepository.deleteMoodEntry(id)
        }
    }
}