package com.example.proff.data.repository

import com.example.proff.data.local.TokenManager
import com.example.proff.data.remote.ProffApi
import com.example.proff.data.remote.model.EmailRequest
import com.example.proff.data.remote.model.RefreshRequest
import com.example.proff.data.remote.model.VerifyCodeRequest
import com.example.proff.domain.repository.AuthRepository
import com.example.proff.domain.model.User
import com.example.proff.domain.model.UserCharacteristics
import com.example.proff.domain.model.EnterpriseInfo
import kotlinx.coroutines.flow.firstOrNull

class AuthRepositoryImpl(
    private val api: ProffApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun sendCode(email: String): Result<Unit> {
        return try {
            val response = api.sendCode(EmailRequest(email))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to send code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyCode(email: String, code: String): Result<Unit> {
        return try {
            val response = api.verifyCode(VerifyCodeRequest(email, code))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenManager.saveTokens(body.accessToken, body.refreshToken)
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to verify code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            val refreshToken = tokenManager.refreshToken.firstOrNull()
            if (refreshToken != null) {
                api.logout(RefreshRequest(refreshToken))
            }
            tokenManager.clearTokens()
            Result.success(Unit)
        } catch (e: Exception) {
            // Still clear tokens locally even if API fails
            tokenManager.clearTokens()
            Result.failure(e)
        }
    }

    override suspend fun isLoggedIn(): Boolean {
        return tokenManager.accessToken.firstOrNull() != null
    }

    override suspend fun getMyProfile(): Result<User> {
        return try {
            val response = api.getMyProfile()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(
                    User(
                        id = body.id,
                        name = body.name,
                        email = body.email,
                        role = body.role,
                        characteristics = body.characteristics?.let {
                            UserCharacteristics(it.R, it.I, it.A, it.S, it.E, it.C)
                        },
                        enterprise = body.enterprise?.let {
                            EnterpriseInfo(it.name, it.description, it.phone, it.email, it.address, it.website)
                        }
                    )
                )
            } else {
                Result.failure(Exception("Failed to get profile: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
