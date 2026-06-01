package com.example.proff.domain.model

data class AnswerOption(
    val id: Int,
    val content: String
)

data class Question(
    val id: Int,
    val content: String,
    val options: List<AnswerOption>
)

data class TestDetail(
    val id: String,
    val title: String,
    val description: String,
    val questions: List<Question>
)
