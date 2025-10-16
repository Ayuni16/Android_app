package com.example.madlab3.utils

import android.content.Context
import com.example.madlab3.data.AppDatabase
import com.example.madlab3.data.UserRepository
import com.example.madlab3.models.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class UserManager(context: Context) {
    private val userRepository: UserRepository
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    
    init {
        val userDao = AppDatabase.getDatabase(context).userDao()
        userRepository = UserRepository(userDao)
    }

    // Register a new user
    fun registerUser(user: User, callback: (Boolean) -> Unit) {
        coroutineScope.launch {
            val result = userRepository.registerUser(user)
            callback(result)
        }
    }
    

    
    // Login user
    fun loginUser(email: String, password: String, callback: (User?) -> Unit) {
        coroutineScope.launch {
            val user = userRepository.loginUser(email, password)
            callback(user)
        }
    }
    
    // Synchronous version for direct calls
    fun loginUserSync(email: String, password: String): User? {
        return runBlocking {
            userRepository.loginUser(email, password)
        }
    }
    
    // Logout user
    fun logoutUser(callback: () -> Unit) {
        coroutineScope.launch {
            userRepository.logoutUser()
            callback()
        }
    }
    
    // Check if user is logged in
    fun isLoggedIn(callback: (Boolean) -> Unit) {
        coroutineScope.launch {
            val isLoggedIn = userRepository.isLoggedIn()
            callback(isLoggedIn)
        }
    }
    
    // Synchronous version for direct calls
    fun isLoggedInSync(): Boolean {
        return runBlocking {
            userRepository.isLoggedIn()
        }
    }
    
    // Get current logged in user
    fun getCurrentUser(callback: (User?) -> Unit) {
        coroutineScope.launch {
            val user = userRepository.getCurrentUser()
            callback(user)
        }
    }
    
    // Synchronous version for direct calls
    fun getCurrentUserSync(): User? {
        return runBlocking {
            userRepository.getCurrentUser()
        }
    }
    
    // Update user profile
    fun updateUserProfile(user: User, callback: (Boolean) -> Unit) {
        coroutineScope.launch {
            val success = userRepository.updateUserProfile(user)
            callback(success)
        }
    }
}