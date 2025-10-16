package com.example.madlab3.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "habit_progress",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("habitId")]
)
data class HabitProgress(
    val habitId: String,
    val date: String, // Format: yyyy-MM-dd
    var progress: Int = 0,
    var isCompleted: Boolean = false,
    var userId: String = "" // To associate progress with specific users
) {
    companion object {
        /**
         * Create a HabitProgress instance for today
         */
        fun forToday(habitId: String, progress: Int = 0, isCompleted: Boolean = false, userId: String = ""): HabitProgress {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            return HabitProgress(habitId, today, progress, isCompleted, userId)
        }
    }
}