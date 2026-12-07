package com.arsen.medviser.data

import com.squareup.moshi.Json
import retrofit2.http.GET

data class ResourcesDto(
    val id: String,
    val title: String,
    val url: String,
    val description: String?,
    @param:Json(name = "is_published") val isPublished: Boolean = true,
)

interface ResourcesApi {
    @GET("resources")
    suspend fun getResources(): List<ResourcesDto>
}