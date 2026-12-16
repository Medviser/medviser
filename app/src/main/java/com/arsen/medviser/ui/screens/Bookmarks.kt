package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.BookmarkDto
import com.arsen.medviser.data.QuestionDto
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.models.view.BookmarksViewClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class BookmarkUiItem(
    val bookmark: BookmarkDto,
    val question: QuestionDto
)

@Composable
fun BookmarksScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    bookmarksViewClient: BookmarksViewClient,
    loadQuestion: suspend (String) -> QuestionDto,
    onOpenQuestion: (String) -> Unit
) {
    val token = authViewClient.cachedJwt
    val isAuthenticated = !token.isNullOrBlank()

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var bookmarkItems by remember(token) {
        mutableStateOf<List<BookmarkUiItem>>(emptyList())
    }

    var isLoadingQuestions by remember(token) {
        mutableStateOf(isAuthenticated)
    }

    var errorMessage by remember(token) {
        mutableStateOf<String?>(null)
    }

    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentLoader by rememberUpdatedState(loadQuestion)

    LaunchedEffect(
        lifecycleOwner,
        token,
        reloadKey
    ) {
        if (token.isNullOrBlank()) {
            return@LaunchedEffect
        }

        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            isLoadingQuestions = true
            errorMessage = null

            try {
                bookmarksViewClient.refresh(token)

                bookmarksViewClient.errorMessage?.let {
                    error(it)
                }

                bookmarkItems = bookmarksViewClient.bookmarks
                    .map { bookmark ->
                        BookmarkUiItem(
                            bookmark = bookmark,
                            question = currentLoader(
                                bookmark.questionId
                            )
                        )
                    }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Չհաջողվեց բեռնել էջանիշները"

            } finally {
                isLoadingQuestions = false
            }
        }
    }

    // Հեռացված էջանիշներն անմիջապես անհետանում են։
    val visibleItems = bookmarkItems.filter {
        bookmarksViewClient.isBookmarked(
            it.question.id
        )
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Էջանիշներ",
                navController = navController,
                authViewClient = authViewClient
            )
        },

        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp)
                .consumeWindowInsets(innerPadding)
        ) {
            when {
                !isAuthenticated -> {
                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Մուտք գործեք՝ էջանիշներից օգտվելու համար"
                        )

                        Button(
                            onClick = {
                                navController.navigate(
                                    Screen.AuthScreen.route
                                )
                            }
                        ) {
                            Text("Մուտք գործել")
                        }
                    }
                }

                isLoadingQuestions -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(
                            Alignment.Center
                        )
                    )
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )

                        FilledTonalButton(
                            onClick = { reloadKey++ }
                        ) {
                            Text("Կրկին փորձել")
                        }
                    }
                }

                visibleItems.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_bookmark
                            ),
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )

                        Text(
                            text = "Էջանիշներ դեռ չկան",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Պահպանեք հարցերը՝ հետագայում կրկնելու համար։",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            vertical = 8.dp
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "Պահպանված հարցեր՝ ${visibleItems.size}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        items(
                            items = visibleItems,
                            key = { it.bookmark.id }
                        ) { item ->
                            BookmarkCard(
                                question = item.question,

                                isPending = bookmarksViewClient
                                    .isPending(item.question.id),

                                onOpen = {
                                    onOpenQuestion(
                                        item.question.id
                                    )
                                },

                                onRemove = {
                                    val jwt = token
                                        ?: return@BookmarkCard

                                    scope.launch {
                                        val result =
                                            bookmarksViewClient.toggleBookmark(
                                                token = jwt,
                                                questionId = item.question.id
                                            )

                                        snackbarHostState.showSnackbar(
                                            if (result == false) {
                                                "Էջանիշը հեռացվեց"
                                            } else {
                                                bookmarksViewClient
                                                    .errorMessage
                                                    ?: "Գործողությունը չկատարվեց"
                                            }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookmarkCard(
    question: QuestionDto,
    isPending: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Հարց ${question.number}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = question.stem,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            IconButton(
                enabled = !isPending,
                onClick = onRemove
            ) {
                if (isPending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(
                            R.drawable.ic_bookmark_filled
                        ),
                        contentDescription = "Հեռացնել էջանիշը",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}