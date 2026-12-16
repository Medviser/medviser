package com.arsen.medviser.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.arsen.medviser.components.AuthButton
import com.arsen.medviser.components.BottomNavbar
import com.arsen.medviser.components.DashboardCard
import com.arsen.medviser.components.DashboardCardSmall
import com.arsen.medviser.components.ExamSetupDialog
import com.arsen.medviser.components.Logomark
import com.arsen.medviser.components.QuestionStats
import com.arsen.medviser.data.SectionDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException

@Composable
fun HomeScreen(
    navController: NavController,
    authViewClient: AuthViewClient,
    loadSections: suspend () -> List<SectionDto>,
    loadSpecialties: suspend () -> List<SpecialtyUiItem>,
    loadWrongAnswersCount: suspend () -> Int
) {
    val scrollState = rememberScrollState()

    val token = authViewClient.cachedJwt
    val isAuthenticated = !token.isNullOrBlank()

    var sections by remember(token) {
        mutableStateOf<List<SectionDto>>(emptyList())
    }

    var specialties by remember(token) {
        mutableStateOf<List<SpecialtyUiItem>>(emptyList())
    }

    var wrongAnswersCount by remember(token) {
        mutableStateOf(0)
    }

    var isLoading by remember(token) {
        mutableStateOf(true)
    }

    var errorMessage by remember(token) {
        mutableStateOf<String?>(null)
    }

    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    var showExamDialog by remember(token) {
        mutableStateOf(false)
    }

    val lifecycleOwner = LocalLifecycleOwner.current

    val currentSectionsLoader by rememberUpdatedState(
        loadSections
    )

    val currentSpecialtiesLoader by rememberUpdatedState(
        loadSpecialties
    )

    val currentWrongAnswersLoader by rememberUpdatedState(
        loadWrongAnswersCount
    )

    // Իրական տվյալների բեռնում
    LaunchedEffect(lifecycleOwner, token, reloadKey) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.RESUMED
        ) {
            isLoading = true
            errorMessage = null

            try {
                sections = currentSectionsLoader()
                specialties = currentSpecialtiesLoader()

                wrongAnswersCount = if (isAuthenticated) {
                    currentWrongAnswersLoader()
                } else {
                    0
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                errorMessage = e.message
                    ?: "Չհաջողվեց բեռնել տվյալները"

            } finally {
                isLoading = false
            }
        }
    }

    // Իրական վիճակագրություն
    val totalCount = sections.sumOf {
        it.questionCount
    }

    val correctCount = if (isAuthenticated) {
        sections.sumOf { it.correctCount }
    } else {
        0
    }

    val wrongCount = if (isAuthenticated) {
        sections.sumOf { it.wrongCount }
    } else {
        0
    }

    // Նույնականացում պահանջող էկրանների բացում
    fun openAuthenticatedScreen(route: String) {
        navController.navigate(
            if (isAuthenticated) {
                route
            } else {
                Screen.AuthScreen.route
            }
        )
    }

    Scaffold(
        bottomBar = {
            BottomNavbar(
                navController = navController,
                selectedItemIndex = 0
            )
        },

        topBar = {
            TopAppBar(
                title = {
                    Logomark()
                },

                actions = {
                    AuthButton(
                        navController,
                        authViewClient
                    )
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                    start = 12.dp,
                    end = 12.dp
                )
                .consumeWindowInsets(innerPadding),

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Վիճակագրություն
            when {
                isLoading -> {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                errorMessage != null -> {
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color =
                                    MaterialTheme.colorScheme.error
                            )

                            FilledTonalButton(
                                onClick = { reloadKey++ }
                            ) {
                                Text("Կրկին փորձել")
                            }
                        }
                    }
                }

                else -> {
                    QuestionStats(
                        correct = correctCount,
                        wrong = wrongCount,
                        total = totalCount
                    )
                }
            }

            // Կրկնության ենթակա հարցեր
            if (isAuthenticated &&
                !isLoading &&
                errorMessage == null
            ) {
                DashboardCardSmall(
                    title = if (wrongAnswersCount > 0) {
                        "Կրկնության ենթակա՝ $wrongAnswersCount հարց"
                    } else {
                        "Կրկնության ենթակա հարցեր չկան"
                    },

                    icon = painterResource(
                        R.drawable.ic_history_edu
                    ),

                    onClick = {
                        navController.navigate(
                            Screen.WrongAnswersScreen.route
                        )
                    }
                )
            }

            // Հիմնական գործողություններ
            Column(
                modifier = Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    DashboardCard(
                        title = "Ռեսուրսներ",
                        iconRes = R.drawable.ic_books,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            navController.navigate(
                                Screen.ResourceScreen.route
                            )
                        }
                    )

                    DashboardCard(
                        title = "Վիճակագրություն",
                        iconRes = R.drawable.ic_chart,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            openAuthenticatedScreen(
                                Screen.StatsScreen.route
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    DashboardCard(
                        title = "Ամենաբարդ հարցերը",
                        iconRes = R.drawable.ic_flame,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            openAuthenticatedScreen(
                                Screen.HardestScreen.route
                            )
                        }
                    )

                    DashboardCard(
                        title = "Քննության ռեժիմ",
                        iconRes = R.drawable.ic_question_answer,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            if (!isAuthenticated) {
                                navController.navigate(
                                    Screen.AuthScreen.route
                                )
                            } else {
                                showExamDialog = true
                            }
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    DashboardCard(
                        title = "Էջանիշներ",
                        iconRes = R.drawable.ic_bookmarks,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            openAuthenticatedScreen(
                                Screen.BookmarksScreen.route
                            )
                        }
                    )

                    DashboardCard(
                        title = "Քննությունների պատմություն",
                        iconRes = R.drawable.ic_history,
                        modifier = Modifier.weight(1f),

                        onClick = {
                            openAuthenticatedScreen(
                                Screen.ExamScreen.route
                            )
                        }
                    )
                }
            }

            // Պատահական հարցեր
            DashboardCardSmall(
                title = "Պատահական հարցեր",

                icon = painterResource(
                    R.drawable.ic_dice
                ),

                onClick = {
                    navController.navigate(
                        Screen.RandomQuestionScreen.route
                    )
                }
            )

            // Մասնագիտություններ
            DashboardCardSmall(
                title = "Մասնագիտություններ",

                icon = painterResource(
                    R.drawable.ic_text_snippet_filled
                ),

                onClick = {
                    navController.navigate(
                        Screen.CategoryScreen.route
                    )
                }
            )

            Spacer(Modifier.height(4.dp))
        }
    }

    // Քննության կարգավորման պատուհան
    if (showExamDialog && isAuthenticated) {
        ExamSetupDialog(
            specialties = specialties,
            isLoading = isLoading,
            errorMessage = errorMessage,

            onRetry = {
                reloadKey++
            },

            onDismiss = {
                showExamDialog = false
            },

            onStartExam = { specialtyId, questionCount ->

                showExamDialog = false

                navController.navigate(
                    Screen.ExamQuestionScreen.withArgs(
                        Uri.encode(specialtyId)
                    ) + "?questionCount=$questionCount"
                )
            }
        )
    }
}