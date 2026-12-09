package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Path

@Keep
data class SpecialtyDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "name_hy")
    val nameHy: String,

    @param:Json(name = "slug")
    val slug: String,

    @param:Json(name = "sort_order")
    val sortOrder: Int = 0,

    @param:Json(name = "is_published")
    val isPublished: Boolean = true,

    @param:Json(name = "sponsor_id")
    val sponsorId: String? = null,

    @param:Json(name = "sponsor_until")
    val sponsorUntil: String? = null,

    @param:Json(name = "question_count")
    val questionCount: Int = 0
)

interface SpecialtiesApi {
    @GET("specialties")
    suspend fun getSpecialties(): List<SpecialtyDto>

    @GET("specialties/slug/{slug}")
    suspend fun getSpecialtyBySlug(
        @Path("slug") slug: String?
    ): SpecialtyDto?
}