package com.example.proff.data.remote.model

import com.google.gson.annotations.SerializedName

data class NewsDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("image_url") val imageUrl: String?,
    @SerializedName("published_at") val publishedAt: String
)

data class TestDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("status") val status: String?
)

data class DirectionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("code") val code: String?
)

data class EducationalInstitutionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("website") val website: String?,
    @SerializedName("directions") val directions: List<DirectionDto>?
)

data class ProfessionCharacteristicsDto(
    @SerializedName("R") val R: Int,
    @SerializedName("I") val I: Int,
    @SerializedName("A") val A: Int,
    @SerializedName("S") val S: Int,
    @SerializedName("E") val E: Int,
    @SerializedName("C") val C: Int
)

data class ProfessionSkillDto(
    @SerializedName("id") val id: Int,
    @SerializedName("skill") val skill: String
)

data class ProfessionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String,
    @SerializedName("average_salary") val averageSalary: Int?,
    @SerializedName("characteristics") val characteristics: ProfessionCharacteristicsDto?,
    @SerializedName("skills") val skills: List<ProfessionSkillDto>?,
    @SerializedName("directions") val directions: List<DirectionDto>?,
    @SerializedName("institutions") val institutions: List<EducationalInstitutionDto>?
)

data class UserTestDto(
    @SerializedName("test_id") val testId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("status") val status: String,
    @SerializedName("result") val result: Map<String, Int>?
)

data class AnswerOptionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("content") val content: String,
    @SerializedName("points") val points: Int?,
    @SerializedName("scale_name") val scaleName: String?
)

data class QuestionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("number") val number: Int,
    @SerializedName("question_type") val questionType: String?,
    @SerializedName("content") val content: String,
    @SerializedName("options") val options: List<AnswerOptionDto>?
)

data class TestDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("questions") val questions: List<QuestionDto>?
)

data class TestSubmitRequest(
    @SerializedName("selected_option_ids") val selectedOptionIds: List<Int>
)

data class TestSubmitResponse(
    @SerializedName("message") val message: String,
    @SerializedName("result") val result: Map<String, Int>
)
