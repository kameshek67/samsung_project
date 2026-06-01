package com.example.proff.data.repository

import com.example.proff.data.remote.ProffApi
import com.example.proff.data.remote.model.TestSubmitRequest
import com.example.proff.domain.model.AnswerOption
import com.example.proff.domain.model.Question
import com.example.proff.domain.model.SurveyItem
import com.example.proff.domain.model.TestDetail
import com.example.proff.domain.repository.SurveyRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SurveyRepositoryImpl(
    private val api: ProffApi
) : SurveyRepository {
    override suspend fun getSurveys(): Result<List<SurveyItem>> = coroutineScope {
        try {
            val testsDeferred = async { api.getTests() }
            val myTestsDeferred = async {
                try {
                    api.getMyTests()
                } catch (e: Exception) {
                    null
                }
            }

            val testsResponse = testsDeferred.await()
            val myTestsResponse = myTestsDeferred.await()

            val testsBody = testsResponse.body()
            if (testsResponse.isSuccessful && testsBody != null) {
                val resultsMap = if (myTestsResponse != null && myTestsResponse.isSuccessful) {
                    myTestsResponse.body()?.associate { it.testId to it.result } ?: emptyMap()
                } else {
                    emptyMap()
                }

                val items = testsBody.map { dto ->
                    SurveyItem(
                        id = dto.id.toString(),
                        title = dto.title,
                        description = dto.description,
                        isCompleted = dto.status == "completed",
                        result = resultsMap[dto.id]
                    )
                }
                Result.success(items)
            } else {
                Result.failure(Exception("Failed to fetch surveys: ${testsResponse.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTestDetail(testId: Int): Result<TestDetail> {
        return try {
            val response = api.getTestDetail(testId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(
                    TestDetail(
                        id = body.id.toString(),
                        title = body.title,
                        description = body.description.orEmpty(),
                        questions = body.questions?.map { q ->
                            Question(
                                id = q.id,
                                content = q.content,
                                options = q.options?.map { o ->
                                    AnswerOption(id = o.id, content = o.content)
                                }.orEmpty()
                            )
                        }.orEmpty()
                    )
                )
            } else {
                Result.failure(Exception("Failed to fetch test detail: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitTest(testId: Int, selectedOptionIds: List<Int>): Result<Map<String, Int>> {
        return try {
            val response = api.submitTest(testId, TestSubmitRequest(selectedOptionIds))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.result)
            } else {
                Result.failure(Exception("Failed to submit test: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
