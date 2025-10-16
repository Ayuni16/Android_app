package com.example.madlab3.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val emoji: String,
    val mood: String,
    val date: String,
    val time: String,
    val note: String,
    val colorResId: Int,
    var userId: String = "" // To associate mood entries with specific users
) : Serializable