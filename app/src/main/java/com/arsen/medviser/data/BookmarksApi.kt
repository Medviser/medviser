package com.arsen.medviser.data

import androidx.annotation.Keep
import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

@Keep
data class BookmarkDto(
    @param:Json(name = "id")
    val id: String,

    @param:Json(name = "userId")
    val userId: String,

    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "createdAt")
    val createdAt: String
)

@Keep
data class AddBookmarkRequest(
    @param:Json(name = "questionId")
    val questionId: String
)

@Keep
data class BookmarkStatus(
    @param:Json(name = "questionId")
    val questionId: String,

    @param:Json(name = "isBookmarked")
    val isBookmarked: Boolean
)

interface BookmarksApi {

    @GET("bookmarks")
    suspend fun getBookmarks(
        @Header("Authorization") authorization: String
    ): List<BookmarkDto>

    @POST("bookmarks")
    suspend fun addBookmark(
        @Header("Authorization") authorization: String,
        @Body request: AddBookmarkRequest
    ): BookmarkDto

    @DELETE("bookmarks/{questionId}")
    suspend fun removeBookmark(
        @Header("Authorization") authorization: String,
        @Path("questionId") questionId: String
    ): Unit

    @GET("bookmarks/{questionId}")
    suspend fun getBookmarkStatus(
        @Header("Authorization") authorization: String,
        @Path("questionId") questionId: String
    ): BookmarkStatus
}