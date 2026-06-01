package com.example.proff.domain.usecase

import com.example.proff.domain.repository.SurveyRepository

class SubmitTestUseCase(
    private val repository: SurveyRepository
) {
    suspend operator fun invoke(testId: Int, selectedOptionIds: List<Int>): Result<Map<String, Int>> {
        return repository.submitTest(testId, selectedOptionIds)
    }
}
