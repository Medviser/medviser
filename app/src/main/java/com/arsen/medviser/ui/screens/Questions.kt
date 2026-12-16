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
import com.arsen.medviser.data.SubmitAnswerRequest
import com.arsen.medviser.data.SubmitAnswerResponse
import com.arsen.medviser.models.view.AuthViewClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.arsen.medviser.components.ErrorReportDialog
import com.arsen.medviser.components.QuestionBookmarkButton
import com.arsen.medviser.data.SendReportRequest
import com.arsen.medviser.data.ErrorReportDto
import com.arsen.medviser.data.ErrorReportType
import com.arsen.medviser.models.view.BookmarksViewClient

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
    bookmarksViewClient: BookmarksViewClient? = null,
    submitAnswer: (suspend (
        String,
        SubmitAnswerRequest
    ) -> SubmitAnswerResponse)? = null,
    sendReport: (suspend (
        SendReportRequest,
        String?
    ) -> ErrorReportDto)? = null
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

    val scope = rememberCoroutineScope()

    var isSubmittingAnswer by remember {
        mutableStateOf(false)
    }

    var submitError by remember {
        mutableStateOf<String?>(null)
    }

    var reportQuestionId by remember {
        mutableStateOf<String?>(null)
    }

    var isSubmittingReport by remember {
        mutableStateOf(false)
    }

    var reportError by remember {
        mutableStateOf<String?>(null)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val isRandom = flow == QuestionFlow.RANDOM_QUESTION
    val isExam = flow == QuestionFlow.EXAM

    val name = when (flow) {
        QuestionFlow.PRACTICE -> "Պարապման ռեժիմ"
        QuestionFlow.EXAM -> "Քննության ռեժիմ"
        QuestionFlow.HARD_QUESTION -> "Ամենաբարդ հարցերը"
        QuestionFlow.RANDOM_QUESTION -> "Պատահական հարցեր"
    }

    fun handleAnswer(question: QuestionDto, optionId: String) {
        if (isSubmittingAnswer) return

        // Քննության ռեժիմում առայժմ պահպանում ենք տեղային։
        if (isExam) {
            selectedAnswers[question.id] = optionId
            return
        }

        // Կրկնակի պատասխանի կանխում։
        if (selectedAnswers.containsKey(question.id)) return

        submitError = null

        val token = authViewClient.cachedJwt
            ?.takeIf { it.isNotBlank() }

        val isGuest = authViewClient.currentUser == null &&
                token == null

        // Հյուրի ռեժիմ
        if (isGuest) {
            val correctOptionId = question.correctOptionId

            if (correctOptionId == null) {
                submitError = "Ճիշտ պատասխանը հասանելի չէ"
                return
            }

            selectedAnswers[question.id] = optionId
            isAnswerCorrect = optionId == correctOptionId
            showBottomSheet = true

            return
        }

        // Գրանցված օգտատիրոջ ռեժիմ
        if (token == null) {
            submitError = "Նույնականացման տվյալները հասանելի չեն"
            return
        }

        val sender = submitAnswer

        if (sender == null) {
            submitError = "Պատասխանների պահպանման API-ն միացված չէ"
            return
        }

        isSubmittingAnswer = true

        scope.launch {
            try {
                val response = sender(
                    token,
                    SubmitAnswerRequest(
                        questionId = question.id,
                        questionVersion = question.version,
                        selectedOptionId = optionId,
                        mode = when (flow) {
                            QuestionFlow.PRACTICE -> "practice"
                            QuestionFlow.RANDOM_QUESTION -> "practice"
                            QuestionFlow.HARD_QUESTION -> "review"
                            QuestionFlow.EXAM -> "exam"
                        }
                    )
                )

                // Օգտագործում ենք Backend-ի վերադարձած
                // ճիշտ պատասխանը և բացատրությունը։
                questions = questions.map { item ->
                    if (item.id == question.id) {
                        item.copy(
                            correctOptionId = response.correctOptionId,
                            explanation = response.explanation
                        )
                    } else {
                        item
                    }
                }

                selectedAnswers[question.id] = optionId

                isAnswerCorrect = response.isCorrect
                showBottomSheet = true

            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                submitError = when (e.code()) {
                    400 -> "Հարցը կամ պատասխանի տարբերակը վավեր չէ"
                    401 -> "Խնդրում ենք կրկին մուտք գործել"
                    403 -> "Հարցին հասանելիություն չունեք"
                    else -> "Չհաջողվեց պահպանել պատասխանը (${e.code()})"
                }
            } catch (e: Exception) {
                submitError = e.message
                    ?: "Չհաջողվեց պահպանել պատասխանը"
            } finally {
                isSubmittingAnswer = false
            }
        }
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
        if (isSubmittingAnswer) return

        showBottomSheet = false
        submitError = null

        if (isRandom) {
            reloadKey++
        } else if (currentIndex < questions.lastIndex) {
            currentIndex++
        }
    }

    fun handleSendReport(
        questionId: String,
        type: ErrorReportType,
        text: String
    ) {
        if (isSubmittingReport) return

        val sender = sendReport

        if (sender == null) {
            reportError = "Զեկույցների API-ն միացված չէ"
            return
        }

        isSubmittingReport = true
        reportError = null

        val token = authViewClient.cachedJwt
            ?.takeIf { it.isNotBlank() }

        scope.launch {
            try {
                sender(
                    SendReportRequest(
                        questionId = questionId,
                        type = type.value,
                        text = text.trim()
                    ),
                    token
                )

                reportQuestionId = null

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                reportError = when (e.code()) {
                    400 -> "Խնդրում ենք ստուգել լրացված տվյալները"
                    401 -> "Խնդրում ենք կրկին մուտք գործել"
                    403 -> "Զեկույց ուղարկելու թույլտվություն չկա"
                    404 -> "Հարցը չի գտնվել"
                    429 -> "Խնդրում ենք ավելի ուշ կրկին փորձել"
                    else -> "Չհաջողվեց ուղարկել զեկույցը (${e.code()})"
                }

            } catch (e: Exception) {
                reportError = e.message
                    ?: "Չհաջողվեց ուղարկել զեկույցը"

            } finally {
                isSubmittingReport = false
            }

            if (reportQuestionId == null) {
                snackbarHostState.showSnackbar(
                    "Շնորհակալություն։ Զեկույցն ուղարկված է։"
                )
            }
        }
    }

    val isBookmarked = currentQuestion?.id?.let {
        bookmarksViewClient?.isBookmarked(it)
    } ?: false

    val isBookmarkPending = currentQuestion?.id?.let {
        bookmarksViewClient?.isPending(it)
    } ?: false

    fun handleBookmark(questionId: String) {
        val token = authViewClient.cachedJwt

        if (token.isNullOrBlank()) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Մուտք գործեք՝ էջանիշներ ավելացնելու համար"
                )
            }
            return
        }

        val client = bookmarksViewClient ?: return

        if (
            client.isPending(questionId) ||
            client.isLoading
        ) return

        scope.launch {
            val result = client.toggleBookmark(
                token = token,
                questionId = questionId
            )

            snackbarHostState.showSnackbar(
                when (result) {
                    true -> "Հարցն ավելացվեց էջանիշներում"
                    false -> "Հարցը հեռացվեց էջանիշներից"
                    null -> client.errorMessage
                        ?: "Չհաջողվեց թարմացնել էջանիշը"
                }
            )
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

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
                !isSubmittingAnswer &&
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

                        if (!isExam && bookmarksViewClient != null) {
                            QuestionBookmarkButton(
                                isBookmarked = isBookmarked,
                                enabled = !isBookmarkPending && !bookmarksViewClient.isLoading,
                                onClick = {
                                    handleBookmark(currentQuestion.id)
                                }
                            )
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
                                enabled = !isSubmittingAnswer && (isExam || selectedOption == null),
                                isExam = isExam,
                                onClick = {
                                    handleAnswer(
                                        question = currentQuestion,
                                        optionId = option.id
                                    )
                                }
                            )
                        }

                        if (isSubmittingAnswer) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Պատասխանը պահպանվում է…",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        submitError?.let { message ->
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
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
                    onReportError = {
                        reportError = null
                        reportQuestionId = currentQuestion.id
                        showBottomSheet = false
                    }
                )
            }
        }
    }
    reportQuestionId?.let { questionId ->
        key(questionId) {
            ErrorReportDialog(
                isSubmitting = isSubmittingReport,
                errorMessage = reportError,

                onDismiss = {
                    reportQuestionId = null
                    reportError = null
                },

                onSubmit = { type, text ->
                    handleSendReport(
                        questionId = questionId,
                        type = type,
                        text = text
                    )
                }
            )
        }
    }
}