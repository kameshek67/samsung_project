package com.example.proff.domain.repository

import com.example.proff.domain.model.SurveyItem
import com.example.proff.domain.model.TestDetail

interface SurveyRepository {
    suspend fun getSurveys(): Result<List<SurveyItem>>
    suspend fun getTestDetail(testId: Int): Result<TestDetail>
    suspend fun submitTest(testId: Int, selectedOptionIds: List<Int>): Result<Map<String, Int>>
}
