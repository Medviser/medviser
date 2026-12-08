package com.arsen.medviser.data

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

data class QuestionOptionDto(
    val id: String,
    val text: String
)

data class QuestionSourceDto(
    val title: String,
    val url: String
)

data class QuestionDto(
    val id: String,
    val specialtyId: String,
    val sectionId: String,
    val number: Int,
    val stem: String,
    val options: List<QuestionOptionDto>,
    val sources: List<QuestionSourceDto> = emptyList(),
    val correctOptionId: String? = null,
    val explanation: String? = null,
    val note: String? = null,
    val shuffle: Boolean = true,
    val version: Int
)

interface QuestionsApi {
    @GET("questions/specialty/{specialtyId}")
    suspend fun getQuestions(
        @Path("specialtyId") specialtyId: String,
        @Query("sectionId") sectionId: String? = null,
        @Header("Authorization") authorization: String? = null
    ): List<QuestionDto>

    @GET("questions/{id}")
    suspend fun getQuestionById(
        @Path("id") id: String,
        @Header("Authorization") authorization: String? = null
    ): QuestionDto

    @GET("questions/random")
    suspend fun getRandomQuestion(
        @Query("specialtyId") specialtyId: String? = null,
        @Header("Authorization") authorization: String? = null
    ): QuestionDto
}