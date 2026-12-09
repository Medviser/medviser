package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

@Keep
data class QuestionOptionDto(
    @param:Json(name = "id") val id: String,
    @param:Json(name = "text") val text: String
)

@Keep
data class QuestionSourceDto(
    @param:Json(name = "title") val title: String,
    @param:Json(name = "url") val url: String
)

@Keep
data class QuestionDto(
    @param:Json(name = "id") val id: String,
    @param:Json(name = "specialtyId") val specialtyId: String,
    @param:Json(name = "sectionId") val sectionId: String,
    @param:Json(name = "number") val number: Int,
    @param:Json(name = "stem") val stem: String,
    @param:Json(name = "options") val options: List<QuestionOptionDto>,
    @param:Json(name = "sources") val sources: List<QuestionSourceDto> = emptyList(),
    @param:Json(name = "correctOptionId") val correctOptionId: String? = null,
    @param:Json(name = "explanation") val explanation: String? = null,
    @param:Json(name = "note") val note: String? = null,
    @param:Json(name = "shuffle") val shuffle: Boolean = true,
    @param:Json(name = "version") val version: Int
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