package com.example.proff.domain.model

enum class FeedItemType {
    STUDY,
    PROFESSION,
    NEWS
}

data class FeedItem(
    val id: String,
    val type: FeedItemType,
    val name: String,
    val description: String?,
    val imageSrc: String?,
    val amount: Int? = null,
    val website: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val skills: List<String>? = null,
    val directions: List<String>? = null,
    val characteristics: Map<String, Int>? = null
)
