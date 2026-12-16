package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.CategoryCard
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.AnswerDto
import com.arsen.medviser.data.QuestionDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException

data class WrongAnswerUiItem(
    val answer: AnswerDto,
    val question: QuestionDto
)

@Composable
fun WrongAnswersScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    loadWrongAnswers: suspend () -> List<WrongAnswerUiItem>,
    onOpenQuestion: (String) -> Unit
) {
    val token = authViewClient.cachedJwt
    val isAuthenticated = !token.isNullOrBlank()

    var wrongAnswers by remember(token) {
        mutableStateOf<List<WrongAnswerUiItem>>(emptyList())
    }

    var isLoading by remember(token) {
        mutableStateOf(isAuthenticated)
    }

    var errorMessage by remember(token) {
        mutableStateOf<String?>(null)
    }

    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentLoader by rememberUpdatedState(loadWrongAnswers)

    LaunchedEffect(lifecycleOwner, token, reloadKey) {
        if (!isAuthenticated) return@LaunchedEffect

        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            isLoading = true
            errorMessage = null

            try {
                wrongAnswers = currentLoader()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Չհաջողվեց բեռնել սխալ պատասխանները"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Սխալ պատասխաններ",
                navController = navController,
                authViewClient = authViewClient
            )
        },
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 1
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
                    Text(
                        text = "Մուտք գործեք՝ սխալ պատասխանները տեսնելու համար",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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

                wrongAnswers.isEmpty() -> {
                    Text(
                        text = "Սխալ պատասխաններ չկան",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        item {
                            Text(
                                text = "Սխալ պատասխանված հարցեր՝ ${wrongAnswers.size}",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        items(
                            items = wrongAnswers,
                            key = { it.question.id }
                        ) { item ->
                            val selectedOption = item.question.options.find {
                                it.id == item.answer.selectedOptionId
                            }

                            CategoryCard(
                                title = item.question.stem,
                                description = "Ձեր պատասխանը՝ ${
                                    selectedOption?.text ?: "Անհայտ"
                                }",
                                onClick = {
                                    onOpenQuestion(item.question.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}