package com.arsen.medviser.data

import com.squareup.moshi.Json
import retrofit2.http.GET

data class SpecialtyDto(
    val id: String,
    @param:Json(name = "name_hy") val nameHy: String,
    val slug: String,
    @param:Json(name = "sort_order") val sortOrder: Int = 0,
    @param:Json(name = "is_published") val isPublished: Boolean = true,
    @param:Json(name = "sponsor_id") val sponsorId: String? = null,
    @param:Json(name = "sponsor_until") val sponsorUntil: String? = null
)

interface SpecialtiesApi {
    @GET("specialties")
    suspend fun getSpecialties(): List<SpecialtyDto>
}