package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.GET

@Keep
data class ResourcesDto(
    @param:Json(name = "id") val id: String,
    @param:Json(name = "title") val title: String,
    @param:Json(name = "url") val url: String,
    @param:Json(name = "description") val description: String?,
    @param:Json(name = "is_published") val isPublished: Boolean = true
)

interface ResourcesApi {
    @GET("resources")
    suspend fun getResources(): List<ResourcesDto>
}