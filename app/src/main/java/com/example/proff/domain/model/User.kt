package com.example.proff.domain.model

data class UserCharacteristics(
    val R: Int,
    val I: Int,
    val A: Int,
    val S: Int,
    val E: Int,
    val C: Int
)

data class EnterpriseInfo(
    val name: String,
    val description: String?,
    val phone: String?,
    val email: String?,
    val address: String?,
    val website: String?
)

data class User(
    val id: Int,
    val name: String?,
    val email: String,
    val role: String,
    val characteristics: UserCharacteristics?,
    val enterprise: EnterpriseInfo?
)
