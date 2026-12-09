package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

@Keep
data class SectionDto(
    @param:Json(name = "id") val id: String,
    @param:Json(name = "specialty_id") val specialtyId: String,
    @param:Json(name = "name_hy") val nameHy: String,
    @param:Json(name = "sort_order") val sortOrder: Int,
    @param:Json(name = "questionCount") val questionCount: Int,
    @param:Json(name = "correctCount") val correctCount: Int,
    @param:Json(name = "wrongCount") val wrongCount: Int
) {
    val answeredCount: Int
        get() = correctCount + wrongCount

    val accuracy: Int
        get() = if (answeredCount == 0) {
            0
        } else {
            correctCount * 100 / answeredCount
        }

    val description: String
        get() = "Պատասխանված է $answeredCount / $questionCount, ճիշտ է $accuracy%"
}

interface SectionsApi {
    @GET("sections")
    suspend fun getSections(
        @Query("specialtyId") specialtyId: String? = null,
        @Header("Authorization") authorization: String? = null
    ): List<SectionDto>

    @GET("sections/{id}")
    suspend fun getSectionById(
        @Path("id") id: String,
        @Header("Authorization") authorization: String? = null
    ): SectionDto
}