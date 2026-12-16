package com.arsen.medviser.models.view

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arsen.medviser.data.AddBookmarkRequest
import com.arsen.medviser.data.BookmarkDto
import com.arsen.medviser.data.BookmarksApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Retrofit

class BookmarksViewClient(
    retrofit: Retrofit
) {
    private val api: BookmarksApi =
        retrofit.create(BookmarksApi::class.java)

    private val mutex = Mutex()

    var bookmarks by mutableStateOf<List<BookmarkDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var pendingQuestionIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var activeToken: String? = null

    val bookmarkedQuestionIds: Set<String>
        get() = bookmarks.map { it.questionId }.toSet()

    fun isBookmarked(questionId: String): Boolean {
        return bookmarks.any {
            it.questionId == questionId
        }
    }

    fun isPending(questionId: String): Boolean {
        return questionId in pendingQuestionIds
    }

    fun clear() {
        activeToken = null
        bookmarks = emptyList()
        pendingQuestionIds = emptySet()
        isLoading = false
        errorMessage = null
    }

    suspend fun refresh(token: String?) {
        if (token.isNullOrBlank()) {
            clear()
            return
        }

        if (activeToken != token) {
            clear()
            activeToken = token
        }

        mutex.withLock {
            if (activeToken != token) return@withLock

            isLoading = true
            errorMessage = null

            try {
                val result = api.getBookmarks(
                    authorization = "Bearer $token"
                )

                if (activeToken == token) {
                    bookmarks = result
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                if (activeToken == token) {
                    errorMessage = e.message
                        ?: "Չհաջողվեց բեռնել էջանիշները"
                }

            } finally {
                if (activeToken == token) {
                    isLoading = false
                }
            }
        }
    }

    suspend fun toggleBookmark(
        token: String,
        questionId: String
    ): Boolean? {

        if (
            token.isBlank() ||
            activeToken != token ||
            isPending(questionId) ||
            isLoading
        ) return null

        pendingQuestionIds =
            pendingQuestionIds + questionId

        errorMessage = null

        return try {
            mutex.withLock {
                if (activeToken != token) {
                    return@withLock null
                }

                if (isBookmarked(questionId)) {
                    api.removeBookmark(
                        authorization = "Bearer $token",
                        questionId = questionId
                    )

                    if (activeToken != token) {
                        return@withLock null
                    }

                    bookmarks = bookmarks.filterNot {
                        it.questionId == questionId
                    }

                    false
                } else {
                    val bookmark = api.addBookmark(
                        authorization = "Bearer $token",
                        request = AddBookmarkRequest(
                            questionId = questionId
                        )
                    )

                    if (activeToken != token) {
                        return@withLock null
                    }

                    bookmarks = listOf(bookmark) +
                            bookmarks.filterNot {
                                it.questionId == questionId
                            }

                    true
                }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            if (activeToken == token) {
                errorMessage = e.message
                    ?: "Չհաջողվեց թարմացնել էջանիշը"
            }

            null

        } finally {
            if (activeToken == token) {
                pendingQuestionIds =
                    pendingQuestionIds - questionId
            }
        }
    }
}