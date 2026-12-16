package com.arsen.medviser.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.DashboardCardSmall
import com.arsen.medviser.components.QuestionStats
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.components.stats.ActivityCalendarCard
import com.arsen.medviser.components.stats.TopicStatCard
import com.arsen.medviser.data.AnswerDto
import com.arsen.medviser.data.StatsUiData
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

fun readinessIndex(
    answeredQuestionCount: Int,
    totalQuestionCount: Int,
    answersNewestFirst: List<Boolean>
): Float {
    if (
        totalQuestionCount <= 0 ||
        answersNewestFirst.isEmpty()
    ) return 0f

    val recentAnswers = answersNewestFirst.take(100)

    val recentAccuracy =
        recentAnswers.count { it }.toFloat() / recentAnswers.size

    val coverage =
        answeredQuestionCount.toFloat() / totalQuestionCount

    return (coverage * recentAccuracy).coerceIn(0f, 1f)
}

data class TopicStatUiItem(
    val name: String,
    val accuracy: Float
)

@Composable
fun StatsScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    loadStats: suspend () -> StatsUiData,
    strongestTopic: TopicStatUiItem? = null,
    weakestTopic: TopicStatUiItem? = null
) {
    val token = authViewClient.cachedJwt
    val isAuthenticated = !token.isNullOrBlank()

    val scrollState = rememberScrollState()

    var stats by remember(token) {
        mutableStateOf(StatsUiData())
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
    val currentLoader by rememberUpdatedState(loadStats)

    LaunchedEffect(lifecycleOwner, token, reloadKey) {
        if (!isAuthenticated) return@LaunchedEffect

        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            isLoading = true
            errorMessage = null

            try {
                stats = currentLoader()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Չհաջողվեց բեռնել վիճակագրությունը"
            } finally {
                isLoading = false
            }
        }
    }

    // Պատրաստվածության ինդեքս
    val readiness = remember(stats) {
        readinessIndex(
            answeredQuestionCount = stats.answeredCount,
            totalQuestionCount = stats.totalQuestions,
            answersNewestFirst = stats.answers.map {
                it.isCorrect
            }
        )
    }

    val readinessText = when {
        stats.answeredCount == 0 ->
            "Սկսեք պարապել"

        readiness >= 0.9f ->
            "Պատրաստվածության բարձր մակարդակ"

        readiness >= 0.75f ->
            "Գրեթե պատրաստ եք"

        readiness >= 0.5f ->
            "Լավ առաջընթաց"

        readiness >= 0.25f ->
            "Շարունակեք ամրապնդել գիտելիքները"

        else ->
            "Ուսուցման սկզբնական փուլ"
    }

    val activityLevels = remember(stats) {
        calculateActivityLevels(stats.answers)
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Վիճակագրություն",
                navController = navController,
                authViewClient = authViewClient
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
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Մուտք գործեք՝ վիճակագրությունը տեսնելու համար"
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

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // ==========================
                        // ԸՆԴՀԱՆՈՒՐ ԱՌԱՋԸՆԹԱՑ
                        // ==========================

                        Text(
                            text = "Ընդհանուր առաջընթաց",
                            style = MaterialTheme.typography.titleLarge
                        )

                        QuestionStats(
                            correct = stats.correctCount,
                            wrong = stats.wrongCount,
                            total = stats.totalQuestions,
                            additionalText = readinessText,
                            readiness = readiness
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                title = "Պատասխանված",
                                value = stats.answeredCount.toString(),
                                modifier = Modifier.weight(1f)
                            )

                            StatCard(
                                title = "Չպատասխանված",
                                value = stats.unansweredCount.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                title = "Ճշտություն",
                                value = if (stats.answeredCount > 0) {
                                    "${(stats.accuracy * 100).roundToInt()}%"
                                } else {
                                    "—"
                                },
                                modifier = Modifier.weight(1f)
                            )

                            StatCard(
                                title = "Ավարտվածություն",
                                value = "${(stats.completion * 100).roundToInt()}%",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // ==========================
                        // ԹԵՄԱՏԻԿ ՎԻՃԱԿԱԳՐՈՒԹՅՈՒՆ
                        // ==========================

                        if (
                            strongestTopic != null ||
                            weakestTopic != null
                        ) {
                            HorizontalDivider()

                            Text(
                                text = "Թեմատիկ վիճակագրություն",
                                style = MaterialTheme.typography.titleLarge
                            )

                            strongestTopic?.let { topic ->
                                TopicStatCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Ամենաուժեղ թեմա",
                                    topicName = topic.name,
                                    accuracy = "${(topic.accuracy * 100).roundToInt()}% ճշտություն",
                                    isStrong = true
                                )
                            }

                            weakestTopic?.let { topic ->
                                TopicStatCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Ամենաթույլ թեմա",
                                    topicName = topic.name,
                                    accuracy = "${(topic.accuracy * 100).roundToInt()}% ճշտություն",
                                    isStrong = false
                                )
                            }
                        }

                        // ==========================
                        // ԱԿՏԻՎՈՒԹՅԱՆ ՕՐԱՑՈՒՅՑ
                        // ==========================

                        HorizontalDivider()

                        Text(
                            text = "Ուսուցման ակտիվություն",
                            style = MaterialTheme.typography.titleLarge
                        )

                        ActivityCalendarCard(
                            activityLevels = activityLevels
                        )

                        // ==========================
                        // ՍԽԱԼ ՊԱՏԱՍԽԱՆՆԵՐ
                        // ==========================

                        DashboardCardSmall(
                            title = "Սխալ պատասխանները (${stats.wrongCount})",
                            icon = painterResource(R.drawable.ic_x_circle),
                            onClick = {
                                navController.navigate(
                                    Screen.WrongAnswersScreen.route
                                )
                            }
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme
                                    .primaryContainer.copy(alpha = 0.6f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Էֆեկտիվ կրկնություն",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme
                                        .onPrimaryContainer
                                )

                                Text(
                                    text = if (stats.wrongCount > 0) {
                                        "Դուք ունեք ${stats.wrongCount} սխալ պատասխանած հարց։ " +
                                                "Կրկնեք դրանք՝ գիտելիքները ամրապնդելու համար։"
                                    } else if (stats.answeredCount == 0) {
                                        "Դեռևս պատասխանված հարցեր չունեք։"
                                    } else {
                                        "Ներկայումս սխալ պատասխանած հարցեր չունեք։"
                                    },
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme
                                        .onPrimaryContainer.copy(alpha = 0.8f)
                                )

                                Button(
                                    onClick = {
                                        navController.navigate(
                                            Screen.WrongAnswersScreen.route
                                        )
                                    },
                                    enabled = stats.wrongCount > 0,
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Սկսել կրկնությունը")
                                }
                            }
                        }

                        // ==========================
                        // ՊԱՏԱՍԽԱՆՆԵՐԻ ՊԱՏՄՈՒԹՅՈՒՆ
                        // ==========================

                        HorizontalDivider()

                        Text(
                            text = "Պատասխանների պատմություն",
                            style = MaterialTheme.typography.titleLarge
                        )

                        StatCard(
                            title = "Ընդհանուր փորձեր",
                            value = stats.totalAttempts.toString(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                title = "Ճիշտ փորձեր",
                                value = stats.correctAttempts.toString(),
                                modifier = Modifier.weight(1f),
                                valueColor = MaterialTheme.colorScheme.primary
                            )

                            StatCard(
                                title = "Սխալ փորձեր",
                                value = stats.wrongAttempts.toString(),
                                modifier = Modifier.weight(1f),
                                valueColor = MaterialTheme.colorScheme.error
                            )
                        }

                        StatCard(
                            title = "Բոլոր փորձերի ճշտություն",
                            value = if (stats.totalAttempts > 0) {
                                "${(stats.attemptAccuracy * 100).roundToInt()}%"
                            } else {
                                "—"
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // ==========================
                        // ԱՌԱՋԸՆԹԱՑ ԸՍՏ ԲԱԺԻՆՆԵՐԻ
                        // ==========================

                        HorizontalDivider()

                        Text(
                            text = "Առաջընթաց ըստ բաժինների",
                            style = MaterialTheme.typography.titleLarge
                        )

                        if (stats.sections.isEmpty()) {
                            Text(
                                text = "Բաժիններ չեն գտնվել",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        stats.sections.forEach { section ->
                            QuestionStats(
                                total = section.questionCount,
                                correct = section.correctCount,
                                wrong = section.wrongCount,
                                additionalText = section.nameHy
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color =
        MaterialTheme.colorScheme.primary
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme
                .surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

private fun calculateActivityLevels(
    answers: List<AnswerDto>,
    days: Int = 28
): List<Int> {
    val dateFormat = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    )

    val timestampFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        Locale.US
    ).apply {
        isLenient = false
    }

    // Պատասխանների քանակն ըստ տեղային ամսաթվի
    val dailyCounts = answers.mapNotNull { answer ->
        try {
            val normalizedTimestamp = answer.answeredAt.replace(
                Regex("\\.\\d+(?=Z|[+-]\\d{2}:\\d{2}$)"),
                ""
            )

            timestampFormat.parse(normalizedTimestamp)?.let {
                dateFormat.format(it)
            }
        } catch (_: Exception) {
            null
        }
    }.groupingBy { it }.eachCount()

    val calendar = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -(days - 1))
    }

    return List(days) {
        val date = dateFormat.format(calendar.time)
        val count = dailyCounts[date] ?: 0

        calendar.add(Calendar.DAY_OF_YEAR, 1)

        when {
            count == 0 -> 0
            count <= 2 -> 1
            count <= 5 -> 2
            count <= 9 -> 3
            else -> 4
        }
    }
}