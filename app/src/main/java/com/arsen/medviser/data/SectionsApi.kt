package com.arsen.medviser.data

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

data class SectionDto(
    val id: String,
    @param:Json(name = "specialty_id") val specialtyId: String,
    @param:Json(name = "name_hy") val nameHy: String,
    @param:Json(name = "sort_order") val sortOrder: Int,
    val questionCount: Int,
    val correctCount: Int,
    val wrongCount: Int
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