package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

@Keep
data class SubmitAnswerRequest(
    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "questionVersion")
    val questionVersion: Int,

    @param:Json(name = "selectedOptionId")
    val selectedOptionId: String,

    @param:Json(name = "mode")
    val mode: String = "practice"
)

@Keep
data class SubmitAnswerResponse(
    @param:Json(name = "answerId")
    val answerId: String,

    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "isCorrect")
    val isCorrect: Boolean,

    @param:Json(name = "correctOptionId")
    val correctOptionId: String,

    @param:Json(name = "explanation")
    val explanation: String
)

@Keep
data class AnswerDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "userId")
    val userId: String,

    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "questionVersion")
    val questionVersion: Int,

    @param:Json(name = "selectedOptionId")
    val selectedOptionId: String,

    @param:Json(name = "isCorrect")
    val isCorrect: Boolean,

    @param:Json(name = "mode")
    val mode: String,

    @param:Json(name = "answeredAt")
    val answeredAt: String,

    @param:Json(name = "examSessionId")
    val examSessionId: String? = null
)

interface AnswersApi {

    @POST("answers")
    suspend fun submitAnswer(
        @Header("Authorization") authorization: String,
        @Body request: SubmitAnswerRequest
    ): SubmitAnswerResponse

    @GET("answers")
    suspend fun getAnswers(
        @Header("Authorization") authorization: String,
        @Query("specialtyId") specialtyId: String? = null
    ): List<AnswerDto>

    @GET("answers/wrong")
    suspend fun getWrongAnswers(
        @Header("Authorization") authorization: String,
        @Query("specialtyId") specialtyId: String? = null
    ): List<AnswerDto>
}