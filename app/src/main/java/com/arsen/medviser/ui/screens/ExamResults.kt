package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.Screen
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.ExamSetupDialog
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.ExamResultDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException

@Composable
fun ExamResultsScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    loadResults: suspend () -> List<ExamResultDto>,
    loadSpecialties: suspend () -> List<SpecialtyUiItem>,
    onStartExam: (String, Int) -> Unit,
    onOpenExam: (String) -> Unit
) {
    val token = authViewClient.cachedJwt

    val isAuthenticated = !token.isNullOrBlank()

    var results by remember(token) {
        mutableStateOf<List<ExamResultDto>>(emptyList())
    }

    var specialties by remember(token) {
        mutableStateOf<List<SpecialtyUiItem>>(emptyList())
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

    var showSpecialtiesDialog by remember(token) {
        mutableStateOf(false)
    }

    val currentResultsLoader by rememberUpdatedState(
        loadResults
    )

    val currentSpecialtiesLoader by rememberUpdatedState(
        loadSpecialties
    )

    LaunchedEffect(token, reloadKey) {

        if (!isAuthenticated) {
            return@LaunchedEffect
        }

        isLoading = true
        errorMessage = null

        try {
            results = currentResultsLoader()
            specialties = currentSpecialtiesLoader()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            errorMessage = e.message
                ?: "Չհաջողվեց բեռնել քննությունները"

        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Քննություններ",
                navController = navController,
                authViewClient = authViewClient
            )
        },

        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 3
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
                            "Մուտք գործեք՝ քննություններին մասնակցելու համար"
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

                isLoading -> {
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
                            color =
                                MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = { reloadKey++ }
                        ) {
                            Text("Կրկին փորձել")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding =
                            PaddingValues(vertical = 8.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        item {
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = specialties.isNotEmpty(),

                                onClick = {
                                    showSpecialtiesDialog = true
                                }
                            ) {
                                Text("Սկսել նոր քննություն")
                            }
                        }

                        item {
                            Text(
                                text = "Քննությունների արդյունքներ",

                                style =
                                    MaterialTheme.typography.titleLarge
                            )
                        }

                        if (results.isEmpty()) {
                            item {
                                Text(
                                    text =
                                        "Ավարտված քննություններ դեռ չկան",

                                    color =
                                        MaterialTheme.colorScheme
                                            .onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = results,
                            key = { it.id }
                        ) { result ->

                            val specialtyName = specialties
                                .find {
                                    it.id == result.specialtyId
                                }
                                ?.name
                                ?: "Քննություն"

                            ExamHistoryCard(
                                result = result,
                                specialtyName = specialtyName,

                                onClick = {
                                    onOpenExam(result.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSpecialtiesDialog && isAuthenticated) {
        ExamSetupDialog(
            specialties = specialties,
            isLoading = isLoading,
            errorMessage = errorMessage,

            onRetry = {
                reloadKey++
            },

            onDismiss = {
                showSpecialtiesDialog = false
            },

            onStartExam = { specialtyId, questionCount ->
                showSpecialtiesDialog = false

                onStartExam(
                    specialtyId,
                    questionCount
                )
            }
        )
    }
}

@Composable
private fun ExamHistoryCard(
    result: ExamResultDto,
    specialtyName: String,
    onClick: () -> Unit
) {
    val statusColor = if (result.passed) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = specialtyName,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (result.passed) {
                            "Հանձնված է"
                        } else {
                            "Չի հանձնվել"
                        },
                        color = statusColor
                    )

                    Text(
                        text =
                            "${result.correctCount} / ${result.totalQuestions} ճիշտ",

                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "${result.score.toInt()}%",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            LinearProgressIndicator(
                progress = {
                    (result.score / 100f)
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor
            )

            Text(
                text = result.finishedAt,
                fontSize = 12.sp,

                color =
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}