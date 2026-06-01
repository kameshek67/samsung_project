package com.example.proff.domain.usecase

import com.example.proff.domain.model.TestDetail
import com.example.proff.domain.repository.SurveyRepository

class GetTestDetailUseCase(
    private val repository: SurveyRepository
) {
    suspend operator fun invoke(testId: Int): Result<TestDetail> {
        return repository.getTestDetail(testId)
    }
}
