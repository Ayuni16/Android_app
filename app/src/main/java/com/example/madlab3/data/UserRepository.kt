package com.example.madlab3.data

import androidx.annotation.WorkerThread
import com.example.madlab3.models.User

class UserRepository(private val userDao: UserDao) {

    // Register a new user
    @WorkerThread
    suspend fun registerUser(user: User): Boolean {
        return try {
            // Check if user already exists
            val existingUser = userDao.getUserByEmail(user.email)
            if (existingUser != null) {
                return false
            }
            
            userDao.insertUser(user)
            true
        } catch (e: Exception) {
            false
        }
    }

    // Login user
    @WorkerThread
    suspend fun loginUser(email: String, password: String): User? {
        val user = userDao.getUserByEmailAndPassword(email, password)
        if (user != null) {
            // Log out all users first
            userDao.logoutAllUsers()
            // Then log in this user
            userDao.loginUser(user.email)
            // Return the updated user
            return userDao.getUserByEmail(user.email)
        }
        return null
    }

    // Logout current user
    @WorkerThread
    suspend fun logoutUser() {
        userDao.logoutAllUsers()
    }

    // Get logged-in user
    @WorkerThread
    suspend fun getCurrentUser(): User? {
        return userDao.getLoggedInUser()
    }

    // Check if a user is logged in
    @WorkerThread
    suspend fun isLoggedIn(): Boolean {
        return userDao.getLoggedInUser() != null
    }

    // Get all users
    @WorkerThread
    suspend fun getAllUsers(): List<User> {
        return userDao.getAllUsers()
    }

    // Update user profile
    @WorkerThread
    suspend fun updateUserProfile(user: User): Boolean {
        val result = userDao.updateUser(user)
        return result > 0
    }
}