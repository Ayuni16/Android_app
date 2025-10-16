package com.example.madlab3.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable
import java.util.UUID

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    var name: String = "",
    var icon: String = "📝", // Using emoji as default icon
    var goal: Int = 1,
    var unit: String = "times",
    var createdAt: Long = System.currentTimeMillis(),
    var userId: String = "" // To associate habits with specific users
) : Serializable