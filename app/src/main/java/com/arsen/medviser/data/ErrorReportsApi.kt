package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@Keep
data class SendReportRequest(
    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "type")
    val type: String,

    @param:Json(name = "text")
    val text: String
)

@Keep
data class ErrorReportDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "userId")
    val userId: String? = null,

    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "type")
    val type: String,

    @param:Json(name = "text")
    val text: String
)

interface ErrorReportsApi {
    @POST("error-reports")
    suspend fun sendReport(
        @Body request: SendReportRequest,
        @Header("Authorization") authorization: String? = null
    ): ErrorReportDto
}

enum class ErrorReportType(
    val value: String,
    val label: String
) {
    INCORRECT_ANSWER(
        "incorrect_answer",
        "Սխալ ճիշտ պատասխան"
    ),

    INCORRECT_EXPLANATION(
        "incorrect_explanation",
        "Սխալ բացատրություն"
    ),

    INCORRECT_QUESTION(
        "incorrect_question",
        "Հարցի բովանդակության սխալ"
    ),

    TYPO(
        "typo",
        "Ուղղագրական սխալ"
    ),

    OUTDATED(
        "outdated",
        "Հնացած տեղեկատվություն"
    ),

    OTHER(
        "other",
        "Այլ խնդիր"
    )
}