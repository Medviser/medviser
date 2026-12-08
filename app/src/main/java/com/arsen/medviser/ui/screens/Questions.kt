package com.arsen.medviser.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.arsen.medviser.R
import com.arsen.medviser.Screen
import com.arsen.medviser.components.AnswerCard
import com.arsen.medviser.components.AnswerSheet
import com.arsen.medviser.components.AnswerStatus
import com.arsen.medviser.components.ScreenHeader
import com.arsen.medviser.data.QuestionDto
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException

enum class QuestionFlow {
    PRACTICE,
    EXAM,
    HARD_QUESTION,
    RANDOM_QUESTION
}

@Composable
fun QuestionsScreen(
    navController: NavController,
    flow: QuestionFlow = QuestionFlow.PRACTICE,
    authViewClient: AuthViewClient,
    specialtyId: String? = null,
    sectionId: String? = null,
    loadQuestions: (suspend () -> List<QuestionDto>)? = null,
    loadRandomQuestion: (suspend () -> QuestionDto)? = null,
    backRoute: String? = null,
    onBookmark: ((String) -> Unit)? = null
) {
    var questions by remember(flow, specialtyId, sectionId) {
        mutableStateOf<List<QuestionDto>>(emptyList())
    }

    var currentIndex by remember(flow, specialtyId, sectionId) {
        mutableIntStateOf(0)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var showBottomSheet by remember {
        mutableStateOf(false)
    }

    var isAnswerCorrect by remember {
        mutableStateOf(false)
    }

    var reloadKey by remember {
        mutableIntStateOf(0)
    }

    val selectedAnswers = remember(flow, specialtyId, sectionId) {
        mutableStateMapOf<String, String>()
    }

    val isRandom = flow == QuestionFlow.RANDOM_QUESTION
    val isExam = flow == QuestionFlow.EXAM

    val name = when (flow) {
        QuestionFlow.PRACTICE -> "Պարապման ռեժիմ"
        QuestionFlow.EXAM -> "Քննության ռեժիմ"
        QuestionFlow.HARD_QUESTION -> "Ամենաբարդ հարցերը"
        QuestionFlow.RANDOM_QUESTION -> "Պատահական հարցեր"
    }

    // Հարցերի բեռնում
    LaunchedEffect(flow, specialtyId, sectionId, reloadKey) {
        isLoading = true
        errorMessage = null
        showBottomSheet = false

        try {
            val loadedQuestions = if (isRandom) {
                val loader = loadRandomQuestion
                    ?: error("Պատահական հարցերի բեռնումը միացված չէ")

                listOf(loader())
            } else {
                val loader = loadQuestions
                    ?: error("Այս ռեժիմի հարցերի բեռնումը միացված չէ")

                loader()
            }

            questions = loadedQuestions.map { question ->
                question.copy(
                    options = if (question.shuffle) {
                        question.options.shuffled()
                    } else {
                        question.options
                    }
                )
            }

            currentIndex = 0
            selectedAnswers.clear()

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            questions = emptyList()
            errorMessage = e.message
                ?: "Չհաջողվեց բեռնել հարցերը"
        } finally {
            isLoading = false
        }
    }

    val currentQuestion = questions.getOrNull(currentIndex)

    val selectedOption = currentQuestion?.let {
        selectedAnswers[it.id]
    }

    val progress = if (questions.isNotEmpty()) {
        selectedAnswers.size.toFloat() / questions.size
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec =
            ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "QuestionProgress"
    )

    val scrollState = rememberScrollState()

    // Նոր հարցին անցնելիս վերադառնալ էկրանի սկիզբ
    LaunchedEffect(currentQuestion?.id, reloadKey) {
        scrollState.scrollTo(0)
    }

    val armenianLetters = listOf(
        "Ա", "Բ", "Գ", "Դ",
        "Ե", "Զ", "Է", "Ը",
        "Թ", "Ժ"
    )

    fun nextQuestion() {
        showBottomSheet = false

        if (isRandom) {
            reloadKey++
        } else if (currentIndex < questions.lastIndex) {
            currentIndex++
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = name,
                navController = navController,
                backRoute = backRoute ?: if (
                    flow == QuestionFlow.PRACTICE
                ) {
                    Screen.CategoryScreen.route
                } else {
                    Screen.HomeScreen.route
                },
                authViewClient = authViewClient
            )
        },

        floatingActionButtonPosition = if (isRandom) {
            FabPosition.End
        } else {
            FabPosition.Center
        },

        floatingActionButton = {
            if (
                !isLoading &&
                errorMessage == null &&
                currentQuestion != null
            ) {
                if (isRandom) {
                    SmallFloatingActionButton(
                        onClick = {
                            nextQuestion()
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                R.drawable.ic_dice
                            ),
                            contentDescription = "Նոր հարց"
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        SmallFloatingActionButton(
                            onClick = {
                                if (currentIndex > 0) {
                                    currentIndex--
                                    showBottomSheet = false
                                }
                            },
                            containerColor = if (currentIndex > 0) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.ic_prev
                                ),
                                contentDescription = "Նախորդը"
                            )
                        }

                        if (!isExam && onBookmark != null) {
                            SmallFloatingActionButton(
                                onClick = {
                                    onBookmark(currentQuestion.id)
                                }
                            ) {
                                Icon(
                                    painter = painterResource(
                                        R.drawable.ic_bookmark_add
                                    ),
                                    contentDescription =
                                        "Նշել որպես կարևոր"
                                )
                            }
                        }

                        SmallFloatingActionButton(
                            onClick = {
                                nextQuestion()
                            },
                            containerColor = if (
                                currentIndex < questions.lastIndex
                            ) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.ic_next
                                ),
                                contentDescription = "Հաջորդը"
                            )
                        }
                    }
                }
            }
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

                currentQuestion == null -> {
                    Text(
                        text = "Հարցեր չեն գտնվել",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Spacer(modifier = Modifier.height(4.dp))

                        // Հարցերի առաջընթացը
                        if (!isRandom) {
                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    fontSize = 14.sp,
                                    color = MaterialTheme
                                        .colorScheme.onSurfaceVariant
                                )

                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    text = "${selectedAnswers.size} / ${questions.size}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme
                                        .colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = "Հարց ${currentIndex + 1} / ${questions.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme
                                    .colorScheme.onSurfaceVariant
                            )
                        }

                        // Հարցի բովանդակությունը
                        Text(
                            text = "${currentQuestion.number}. ${currentQuestion.stem}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Պատասխանների տարբերակները
                        currentQuestion.options.forEachIndexed {
                                index, option ->

                            val letter = armenianLetters
                                .getOrElse(index) {
                                    (index + 1).toString()
                                }

                            val cardStatus = when {
                                isExam ->
                                    AnswerStatus.NO_ANSWER

                                selectedOption == null ->
                                    AnswerStatus.NO_ANSWER

                                currentQuestion.correctOptionId == null ->
                                    AnswerStatus.NO_ANSWER

                                option.id == currentQuestion.correctOptionId ->
                                    AnswerStatus.CORRECT

                                selectedOption == option.id ->
                                    AnswerStatus.WRONG

                                else ->
                                    AnswerStatus.NO_ANSWER
                            }

                            AnswerCard(
                                optionLetter = letter,
                                text = option.text,
                                isSelected = selectedOption == option.id,
                                status = cardStatus,
                                enabled = isExam || selectedOption == null,
                                isExam = isExam,
                                onClick = {
                                    if (isExam || selectedOption == null) {
                                        selectedAnswers[currentQuestion.id] =
                                            option.id

                                        if (
                                            !isExam &&
                                            currentQuestion.correctOptionId != null
                                        ) {
                                            isAnswerCorrect =
                                                option.id == currentQuestion.correctOptionId

                                            showBottomSheet = true
                                        }
                                    }
                                }
                            )
                        }

                        // Պատասխանի բացատրությունը
                        if (
                            !isExam &&
                            selectedOption != null &&
                            !currentQuestion.explanation.isNullOrBlank()
                        ) {
                            HorizontalDivider()

                            Text(
                                text = "Բացատրություն",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )

                            Text(
                                text = currentQuestion.explanation.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }

            if (
                showBottomSheet &&
                !isExam &&
                currentQuestion != null
            ) {
                AnswerSheet(
                    question = currentQuestion,
                    isCorrect = isAnswerCorrect,
                    onDismissRequest = {
                        showBottomSheet = false
                    },
                    onClickContinue = {
                        nextQuestion()
                    },
                    onReportError = { questionId ->
                        // TODO: Բացել սխալի հաղորդման պատուհանը
                    }
                )
            }
        }
    }
}