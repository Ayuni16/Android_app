package com.example.madlab3.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey
    val email: String,
    val username: String,
    val password: String,
    val fullName: String,
    val createdAt: Long,
    var isLoggedIn: Boolean = false
)