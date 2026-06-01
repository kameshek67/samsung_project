package com.example.proff.domain.usecase

import com.example.proff.domain.model.SurveyItem
import com.example.proff.domain.repository.SurveyRepository

class GetSurveysUseCase(
    private val repository: SurveyRepository
) {
    suspend operator fun invoke(isCompleted: Boolean, query: String?): Result<List<SurveyItem>> {
        return repository.getSurveys().map { items ->
            items.filter { item ->
                item.isCompleted == isCompleted &&
                (query.isNullOrBlank() || item.title.contains(query, ignoreCase = true))
            }
        }
    }
}
