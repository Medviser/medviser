package com.arsen.medviser.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.ExamResultDto
import com.arsen.medviser.data.ExamQuestionResultDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException

@Composable
fun ExamResultContent(
    navController: NavController,
    authViewClient: AuthViewClient,
    examId: String,
    loadResult: suspend () -> ExamResultDto,
    onContinue: () -> Unit
) {
    val token = authViewClient.cachedJwt

    var result by remember(examId, token) {
        mutableStateOf<ExamResultDto?>(null)
    }

    var isLoading by remember(examId, token) {
        mutableStateOf(true)
    }

    var errorMessage by remember(examId, token) {
        mutableStateOf<String?>(null)
    }

    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    var selectedQuestion by remember(examId, token) {
        mutableStateOf<ExamQuestionResultDto?>(null)
    }

    val currentLoader by rememberUpdatedState(loadResult)

    LaunchedEffect(examId, token, reloadKey) {

        if (token.isNullOrBlank()) {
            result = null
            isLoading = false
            errorMessage = "Մուտք գործեք՝ արդյունքը տեսնելու համար"
            return@LaunchedEffect
        }

        isLoading = true
        errorMessage = null

        try {
            result = currentLoader()

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            errorMessage = e.message
                ?: "Չհաջողվեց բեռնել քննության արդյունքը"

        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Քննության արդյունքը",
                navController = navController,
                authViewClient = authViewClient,
                backRoute = Screen.ExamScreen.route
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
            val currentResult = result

            when {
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

                currentResult != null -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding =
                            PaddingValues(vertical = 8.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        item {
                            ExamScoreCard(currentResult)
                        }

                        item {
                            Text(
                                text = "Հարցերի պատասխաններ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        if (currentResult.questions.isEmpty()) {
                            item {
                                Text(
                                    "Հարցերի մանրամասները հասանելի չեն"
                                )
                            }
                        }

                        items(
                            items = currentResult.questions,
                            key = { it.questionId }
                        ) { question ->

                            ExamQuestionResultCard(
                                question = question,

                                onClick = {
                                    selectedQuestion = question
                                }
                            )
                        }

                        item {
                            Button(
                                onClick = onContinue,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Շարունակել")
                            }
                        }
                    }
                }
            }
        }
    }

    selectedQuestion?.let { question ->

        AlertDialog(
            onDismissRequest = {
                selectedQuestion = null
            },

            title = {
                Text("Հարց #${question.number}")
            },

            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 450.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = question.stem,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    item {
                        Text(
                            text = when (question.isCorrect) {
                                true -> "Ճիշտ պատասխան"

                                false -> "Սխալ պատասխան"

                                null -> "Չպատասխանված"
                            }
                        )
                    }

                    item {
                        Text(
                            text = "Ձեր պատասխանը",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            question.selectedOptionText
                                ?: question.selectedOptionId
                                ?: "Չպատասխանված"
                        )
                    }

                    question.correctOptionText?.let { correct ->
                        item {
                            Text(
                                text = "Ճիշտ պատասխանը",
                                fontWeight = FontWeight.SemiBold,

                                color =
                                    MaterialTheme.colorScheme.primary
                            )

                            Text(correct)
                        }
                    }

                    question.explanation?.let { explanation ->
                        item {
                            HorizontalDivider()

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Բացատրություն",
                                fontWeight = FontWeight.Bold
                            )

                            Text(explanation)
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        selectedQuestion = null
                    }
                ) {
                    Text("Փակել")
                }
            }
        )
    }
}

@Composable
private fun ExamScoreCard(
    result: ExamResultDto
) {
    val statusColor = if (result.passed) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = if (result.passed) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
                    .copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = if (result.passed) {
                    "Հանձնված է"
                } else {
                    "Չի հանձնվել"
                },

                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = statusColor
            )

            Text(
                text = "${result.score.toInt()}%",
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp
            )

            LinearProgressIndicator(
                progress = {
                    (result.score / 100f)
                        .coerceIn(0f, 1f)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),

                color = statusColor,

                trackColor =
                    MaterialTheme.colorScheme.outlineVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    text =
                        "Ճիշտ՝ ${result.correctCount}/${result.totalQuestions}",

                    fontSize = 13.sp
                )

                Text(
                    text = "Շեմ՝ 70%",
                    fontSize = 13.sp
                )
            }

            HorizontalDivider()

            Text(
                "Սխալ պատասխաններ՝ ${result.wrongCount}"
            )

            Text(
                "Չպատասխանված՝ ${result.unansweredCount}"
            )
        }
    }
}

@Composable
private fun ExamQuestionResultCard(
    question: ExamQuestionResultDto,
    onClick: () -> Unit
) {
    val statusColor = when (question.isCorrect) {
        true ->
            MaterialTheme.colorScheme.primary

        false ->
            MaterialTheme.colorScheme.error

        null ->
            MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
                    .copy(alpha = 0.4f)
        ),

        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Հարց #${question.number}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = question.stem,
                    maxLines = 2,
                    fontSize = 12.sp,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (question.isCorrect == null) {
                Text(
                    text = "—",
                    color = statusColor
                )
            } else {
                Icon(
                    painter = painterResource(
                        if (question.isCorrect) {
                            R.drawable.ic_check
                        } else {
                            R.drawable.ic_wrong
                        }
                    ),

                    contentDescription = if (
                        question.isCorrect
                    ) {
                        "Ճիշտ պատասխան"
                    } else {
                        "Սխալ պատասխան"
                    },

                    tint = statusColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}