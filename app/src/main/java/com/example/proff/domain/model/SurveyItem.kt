package com.example.proff.domain.model

data class SurveyItem(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val result: Map<String, Int>? = null
)
