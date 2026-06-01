package com.example.proff.data.remote

import com.example.proff.data.remote.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ProffApi {
    @POST("auth/send-code")
    suspend fun sendCode(@Body request: EmailRequest): Response<MessageResponse>

    @POST("auth/verify-code")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): Response<TokenResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<TokenResponse>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshRequest): Response<MessageResponse>

    @GET("news")
    suspend fun getNews(): Response<List<NewsDto>>

    @GET("tests")
    suspend fun getTests(): Response<List<TestDto>>

    @GET("professions")
    suspend fun getProfessions(): Response<List<ProfessionDto>>

    @GET("institutions")
    suspend fun getInstitutions(): Response<List<EducationalInstitutionDto>>

    @GET("users/me")
    suspend fun getMyProfile(): Response<UserDto>

    @GET("users/me/tests")
    suspend fun getMyTests(): Response<List<UserTestDto>>

    @GET("tests/{test_id}")
    suspend fun getTestDetail(@Path("test_id") testId: Int): Response<TestDetailDto>

    @POST("tests/{test_id}/submit")
    suspend fun submitTest(@Path("test_id") testId: Int, @Body request: TestSubmitRequest): Response<TestSubmitResponse>
}
