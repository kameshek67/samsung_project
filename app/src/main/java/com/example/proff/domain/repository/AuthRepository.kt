package com.example.proff.domain.repository

interface AuthRepository {
    suspend fun sendCode(email: String): Result<Unit>
    suspend fun verifyCode(email: String, code: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    suspend fun isLoggedIn(): Boolean
    suspend fun getMyProfile(): Result<com.example.proff.domain.model.User>
}
