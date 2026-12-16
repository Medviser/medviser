package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.*

@Keep
data class StartExamRequest(
    @param:Json(name = "specialtyId")
    val specialtyId: String,

    @param:Json(name = "questionCount")
    val questionCount: Int = 50
)

@Keep
data class ExamSessionDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "specialtyId")
    val specialtyId: String,

    @param:Json(name = "durationSeconds")
    val durationSeconds: Int,

    @param:Json(name = "questions")
    val questions: List<QuestionDto>
)

@Keep
data class ExamAnswerDto(
    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "questionVersion")
    val questionVersion: Int,

    @param:Json(name = "selectedOptionId")
    val selectedOptionId: String
)

@Keep
data class FinishExamRequest(
    @param:Json(name = "answers")
    val answers: List<ExamAnswerDto>
)

@Keep
data class ExamQuestionResultDto(
    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "number")
    val number: Int,

    @param:Json(name = "stem")
    val stem: String,

    @param:Json(name = "selectedOptionId")
    val selectedOptionId: String? = null,

    @param:Json(name = "selectedOptionText")
    val selectedOptionText: String? = null,

    @param:Json(name = "correctOptionText")
    val correctOptionText: String? = null,

    @param:Json(name = "isCorrect")
    val isCorrect: Boolean? = null,

    @param:Json(name = "explanation")
    val explanation: String? = null
)

@Keep
data class ExamResultDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "specialtyId")
    val specialtyId: String,

    @param:Json(name = "totalQuestions")
    val totalQuestions: Int,

    @param:Json(name = "correctCount")
    val correctCount: Int,

    @param:Json(name = "wrongCount")
    val wrongCount: Int,

    @param:Json(name = "unansweredCount")
    val unansweredCount: Int,

    @param:Json(name = "score")
    val score: Float,

    @param:Json(name = "passed")
    val passed: Boolean,

    @param:Json(name = "finishedAt")
    val finishedAt: String,

    @param:Json(name = "questions")
    val questions: List<ExamQuestionResultDto> = emptyList()
)

interface ExamsApi {

    @POST("exams/start")
    suspend fun startExam(
        @Header("Authorization")
        authorization: String,

        @Body
        request: StartExamRequest
    ): ExamSessionDto

    @POST("exams/{id}/finish")
    suspend fun finishExam(
        @Header("Authorization")
        authorization: String,

        @Path("id")
        examId: String,

        @Body
        request: FinishExamRequest
    ): ExamResultDto

    @GET("exams")
    suspend fun getResults(
        @Header("Authorization")
        authorization: String
    ): List<ExamResultDto>

    @GET("exams/{id}")
    suspend fun getResult(
        @Header("Authorization")
        authorization: String,

        @Path("id")
        examId: String
    ): ExamResultDto
}