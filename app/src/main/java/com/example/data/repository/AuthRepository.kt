package com.example.data.repository

import com.example.data.local.SessionManager
import kotlinx.coroutines.delay
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await


class AuthRepository(private val sessionManager: SessionManager) {

    val isLoggedIn = sessionManager.isLoggedIn
    val userRole = sessionManager.userRole

    suspend fun login(phoneNumber: String): Boolean {
        // Simulating API call for sending OTP
        delay(1000)
        return true
    }

    suspend fun verifyOtp(phoneNumber: String, otp: String, role: String): Result<String> {
        // Simulating API call for OTP Verification
        delay(1000)
        return if (otp == "1234") { // Mock OTP check
            val token = "mock_token_${System.currentTimeMillis()}"
            sessionManager.saveSession(token, role)
            Result.success(token)
        } else {
            Result.failure(Exception("Invalid OTP"))
        }
    }

    suspend fun signInWithGoogle(idToken: String, role: String): Result<String> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = FirebaseAuth.getInstance().signInWithCredential(credential).await()
            val user = authResult.user
            if (user != null) {
                val token = user.uid
                sessionManager.saveSession(token, role)
                Result.success(token)
            } else {
                Result.failure(Exception("User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}
