package com.example.madlab3.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.madlab3.models.Habit
import com.example.madlab3.models.HabitProgress
import com.example.madlab3.models.MoodEntry
import com.example.madlab3.models.User

@Database(
    entities = [User::class, Habit::class, HabitProgress::class, MoodEntry::class],
    version = 4, // Increase version to add MoodEntry
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun habitDao(): HabitDao
    abstract fun habitProgressDao(): HabitProgressDao
    abstract fun moodEntryDao(): MoodEntryDao  // Add this line

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wellnest_database"
                )
                .fallbackToDestructiveMigration() // This will drop and recreate tables
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}