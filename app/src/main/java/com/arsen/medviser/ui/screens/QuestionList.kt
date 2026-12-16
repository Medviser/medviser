package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.CategoryCard
import com.arsen.medviser.components.QuestionStats
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.SectionDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun QuestionListScreen(
    navController: NavController,
    name: String,
    specialtyId: String,
    authViewClient: AuthViewClient,
    loadSections: suspend () -> List<SectionDto>,
    onOpenQuestions: (String, String?) -> Unit
) {
    var sections by remember(specialtyId) {
        mutableStateOf<List<SectionDto>>(emptyList())
    }

    var isLoading by remember(specialtyId) {
        mutableStateOf(true)
    }

    var errorMessage by remember(specialtyId) {
        mutableStateOf<String?>(null)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentLoadSections by rememberUpdatedState(loadSections)

    LaunchedEffect(
        lifecycleOwner,
        specialtyId,
        authViewClient.currentUser?.id,
        authViewClient.cachedJwt
    ) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            isLoading = true
            errorMessage = null

            try {
                sections = currentLoadSections()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Չհաջողվեց բեռնել բաժինները"
            } finally {
                isLoading = false
            }
        }
    }

    val totalQuestions = sections.sumOf { it.questionCount }
    val totalCorrect = sections.sumOf { it.correctCount }
    val totalWrong = sections.sumOf { it.wrongCount }

    val totalAnswered = totalCorrect + totalWrong

    val totalAccuracy = if (totalAnswered == 0) {
        0
    } else {
        totalCorrect * 100 / totalAnswered
    }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 1
            )
        },
        topBar = {
            ScreenHeader(
                title = if(name=="") "Բաժիններ" else name,
                navController = navController,
                backRoute = Screen.CategoryScreen.route,
                authViewClient = authViewClient
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 12.dp,
                    end = 12.dp
                )
                .consumeWindowInsets(innerPadding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage != null -> {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                sections.isEmpty() -> {
                    Text(
                        text = "Բաժիններ չեն գտնվել",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        QuestionStats(
                            correct = totalCorrect,
                            wrong = totalWrong,
                            total = totalQuestions
                        )

                        CategoryCard(
                            title = "Բոլոր հարցերը",
                            description = "Պատասխանված է $totalAnswered / $totalQuestions, ճիշտ է $totalAccuracy%",
                            onClick = {
                                onOpenQuestions(specialtyId, null)
                            }
                        )

                        sections.forEach { section ->
                            CategoryCard(
                                title = section.nameHy,
                                description = section.description,
                                onClick = {
                                    onOpenQuestions(
                                        specialtyId,
                                        section.id
                                    )
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}