package com.example.proff.data.remote

import com.example.proff.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // Skip auth for login/refresh routes
        if (request.url.encodedPath.contains("auth/send-code") ||
            request.url.encodedPath.contains("auth/verify-code") ||
            request.url.encodedPath.contains("auth/refresh")) {
            return chain.proceed(request)
        }

        val token = runBlocking { tokenManager.accessToken.firstOrNull() }
        
        return if (token != null) {
            val newRequest = request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(request)
        }
    }
}
