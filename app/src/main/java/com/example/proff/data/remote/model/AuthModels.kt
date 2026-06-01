package com.example.proff.data.remote.model

import com.google.gson.annotations.SerializedName

data class EmailRequest(
    @SerializedName("email") val email: String
)

data class MessageResponse(
    @SerializedName("message") val message: String
)

data class VerifyCodeRequest(
    @SerializedName("email") val email: String,
    @SerializedName("code") val code: String
)

data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("token_type") val tokenType: String,
    @SerializedName("is_new") val isNew: Boolean,
    @SerializedName("role") val role: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserCharacteristicsDto(
    @SerializedName("R") val R: Int,
    @SerializedName("I") val I: Int,
    @SerializedName("A") val A: Int,
    @SerializedName("S") val S: Int,
    @SerializedName("E") val E: Int,
    @SerializedName("C") val C: Int
)

data class EnterpriseBaseDto(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("website") val website: String?
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String,
    @SerializedName("characteristics") val characteristics: UserCharacteristicsDto?,
    @SerializedName("enterprise") val enterprise: EnterpriseBaseDto?
)
