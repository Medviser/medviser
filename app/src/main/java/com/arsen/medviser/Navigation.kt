package com.arsen.medviser

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arsen.medviser.data.ResourcesApi
import com.arsen.medviser.data.SectionsApi
import com.arsen.medviser.data.SpecialtiesApi
import com.arsen.medviser.models.view.NetworkModule
import com.arsen.medviser.models.view.AuthViewClient
import com.arsen.medviser.ui.screens.ChangePasswordScreen
import com.arsen.medviser.ui.screens.AboutScreen
import com.arsen.medviser.ui.screens.AuthScreen
import com.arsen.medviser.ui.screens.BookmarksScreen
import com.arsen.medviser.ui.screens.CategoriesScreen
import com.arsen.medviser.ui.screens.ExamResultsScreen
import com.arsen.medviser.ui.screens.QuestionListScreen
import com.arsen.medviser.ui.screens.HomeScreen
import com.arsen.medviser.ui.screens.ProfileScreen
import com.arsen.medviser.ui.screens.QuestionFlow
import com.arsen.medviser.ui.screens.QuestionsScreen
import com.arsen.medviser.ui.screens.ResourceUiItem
import com.arsen.medviser.ui.screens.ResourcesScreen
import com.arsen.medviser.ui.screens.SettingsScreen
import com.arsen.medviser.ui.screens.SpecialtyUiItem
import com.arsen.medviser.ui.screens.StatsScreen
import com.arsen.medviser.ui.screens.SubscriptionScreen
import com.arsen.medviser.ui.screens.WrongAnswersScreen
import androidx.compose.runtime.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.arsen.medviser.data.QuestionsApi
import com.arsen.medviser.data.SpecialtyDto
import kotlinx.coroutines.CancellationException
import com.arsen.medviser.data.AnswersApi
import com.arsen.medviser.ui.screens.WrongAnswerUiItem
import com.arsen.medviser.data.StatsUiData
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import com.arsen.medviser.data.ErrorReportsApi
import com.arsen.medviser.models.view.BookmarksViewClient
import android.os.SystemClock
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.unit.dp
import com.arsen.medviser.data.ExamsApi
import com.arsen.medviser.data.ExamSessionDto
import com.arsen.medviser.data.StartExamRequest
import com.arsen.medviser.data.FinishExamRequest
import com.arsen.medviser.ui.ExamResultContent

@Composable
fun Navigation(authViewClient: AuthViewClient){
    val navController = rememberNavController()
    val questionsApi = remember {
        NetworkModule.retrofit.create(QuestionsApi::class.java)
    }
    val answersApi = remember {
        NetworkModule.retrofit.create(AnswersApi::class.java)
    }
    val errorReportsApi = remember {
        NetworkModule.retrofit.create(
            ErrorReportsApi::class.java
        )
    }
    val bookmarksViewClient = remember {
        BookmarksViewClient(NetworkModule.retrofit)
    }

    LaunchedEffect(authViewClient.cachedJwt) {
        bookmarksViewClient.refresh(
            token = authViewClient.cachedJwt
        )
    }

    val examsApi = remember {
        NetworkModule.retrofit.create(
            ExamsApi::class.java
        )
    }

    val examSpecialtiesApi = remember {
        NetworkModule.retrofit.create(
            SpecialtiesApi::class.java
        )
    }
    NavHost(navController, startDestination = Screen.HomeScreen.route){
        composable(route = Screen.HomeScreen.route) {

            val sectionsApi = remember {
                NetworkModule.retrofit.create(
                    SectionsApi::class.java
                )
            }

            val specialtiesApi = remember {
                NetworkModule.retrofit.create(
                    SpecialtiesApi::class.java
                )
            }

            HomeScreen(
                navController = navController,
                authViewClient = authViewClient,

                loadSections = {
                    sectionsApi.getSections(
                        specialtyId = null,

                        authorization = authViewClient.cachedJwt
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                },

                loadSpecialties = {
                    specialtiesApi.getSpecialties().map { dto ->

                        SpecialtyUiItem(
                            id = dto.id,
                            name = dto.nameHy,
                            slug = dto.slug,
                            questions = dto.questionCount
                        )
                    }
                },

                loadWrongAnswersCount = {

                    val token = requireNotNull(
                        authViewClient.cachedJwt
                    )

                    answersApi.getWrongAnswers(
                        authorization = "Bearer $token"
                    )
                        .distinctBy { it.questionId }
                        .size
                }
            )
        }
        composable(route = Screen.BookmarksScreen.route) {
            BookmarksScreen(
                navController = navController,
                authViewClient = authViewClient,
                bookmarksViewClient = bookmarksViewClient,

                loadQuestion = { questionId ->
                    val token = requireNotNull(
                        authViewClient.cachedJwt
                    )

                    questionsApi.getQuestionById(
                        id = questionId,
                        authorization = "Bearer $token"
                    )
                },

                onOpenQuestion = { questionId ->
                    navController.navigate(
                        Screen.ReviewQuestionScreen.withArgs(
                            Uri.encode(questionId)
                        ) + "?source=bookmarks"
                    )
                }
            )
        }
        composable(
            route = Screen.QuestionScreen.route + "?specialtyId={specialtyId}&sectionId={sectionId}",
            arguments = listOf(
                navArgument("specialtyId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("sectionId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val specialtyId = entry.arguments?.getString("specialtyId")
            val sectionId = entry.arguments?.getString("sectionId")
            QuestionsScreen(
                navController = navController,
                authViewClient = authViewClient,
                flow = QuestionFlow.PRACTICE,
                specialtyId = specialtyId,
                sectionId = sectionId,
                loadQuestions = {
                    val id = requireNotNull(specialtyId) {
                        "Մասնագիտությունը չի ընտրվել"
                    }
                    questionsApi.getQuestions(
                        specialtyId = id,
                        sectionId = sectionId,
                        authorization = authViewClient.cachedJwt
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                },
                submitAnswer = { token, request ->
                    answersApi.submitAnswer(
                        authorization = "Bearer $token",
                        request = request
                    )
                },
                sendReport = { request, token ->
                    errorReportsApi.sendReport(
                        request = request,
                        authorization = token
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                },
                bookmarksViewClient = bookmarksViewClient,
            )
        }
        composable(
            route = Screen.HardestScreen.route
        ) {
            QuestionsScreen(
                navController = navController,
                authViewClient = authViewClient,

                flow = QuestionFlow.HARD_QUESTION,

                bookmarksViewClient = bookmarksViewClient,

                loadQuestions = {

                    val token = requireNotNull(
                        authViewClient.cachedJwt
                    ) {
                        "Մուտք գործեք՝ բարդ հարցերը տեսնելու համար"
                    }

                    val authorization = "Bearer $token"

                    val answers = answersApi.getAnswers(
                        authorization = authorization
                    )

                    val hardestQuestionIds = answers
                        .groupBy { it.questionId }
                        .filter { (_, history) ->
                            history.any { !it.isCorrect }
                        }
                        .toList()
                        .sortedByDescending { (_, history) ->
                            history.count { !it.isCorrect }
                                .toFloat() / history.size
                        }
                        .take(30)
                        .map { it.first }

                    hardestQuestionIds.map { questionId ->
                        questionsApi.getQuestionById(
                            id = questionId,
                            authorization = authorization
                        )
                    }
                },

                submitAnswer = { token, request ->
                    answersApi.submitAnswer(
                        authorization = "Bearer $token",
                        request = request.copy(mode = "review")
                    )
                },

                sendReport = { request, token ->
                    errorReportsApi.sendReport(
                        request = request,

                        authorization = token
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                }
            )
        }
        composable(route = Screen.RandomQuestionScreen.route) {
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.RANDOM_QUESTION,
                authViewClient = authViewClient,
                loadRandomQuestion = {
                    questionsApi.getRandomQuestion(
                        authorization = authViewClient.cachedJwt
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                },
                submitAnswer = { token, request ->
                    answersApi.submitAnswer(
                        authorization = "Bearer $token",
                        request = request
                    )
                },
                sendReport = { request, token ->
                    errorReportsApi.sendReport(
                        request = request,
                        authorization = token
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                },
                bookmarksViewClient = bookmarksViewClient
            )
        }
        composable(
            route = Screen.ExamQuestionScreen.route +
                    "/{specialtyId}?questionCount={questionCount}",

            arguments = listOf(
                navArgument("specialtyId") {
                    type = NavType.StringType
                },

                navArgument("questionCount") {
                    type = NavType.IntType
                    defaultValue = 50
                }
            )
        ) { entry ->

            val specialtyId = requireNotNull(
                entry.arguments?.getString("specialtyId")
            )

            val questionCount = (
                entry.arguments?.getInt("questionCount") ?: 50
                ).let {
                if (it in listOf(20, 50, 100)) {
                    it
                } else {
                    50
                }
            }

            val token = authViewClient.cachedJwt

            var session by remember(specialtyId, token) {
                mutableStateOf<ExamSessionDto?>(null)
            }

            var deadlineMillis by remember(specialtyId, token) {
                mutableLongStateOf(0L)
            }

            var isLoading by remember(specialtyId, token) {
                mutableStateOf(true)
            }

            var errorMessage by remember(specialtyId, token) {
                mutableStateOf<String?>(null)
            }

            var reloadKey by remember {
                mutableIntStateOf(0)
            }

            LaunchedEffect(
                specialtyId,
                token,
                reloadKey
            ) {

                if (token.isNullOrBlank()) {
                    isLoading = false
                    errorMessage =
                        "Մուտք գործեք՝ քննություն սկսելու համար"

                    return@LaunchedEffect
                }

                if (session != null) {
                    isLoading = false
                    return@LaunchedEffect
                }

                isLoading = true
                errorMessage = null

                try {
                    val response = examsApi.startExam(
                        authorization = "Bearer $token",

                        request = StartExamRequest(
                            specialtyId = specialtyId,
                            questionCount = questionCount
                        )
                    )

                    deadlineMillis =
                        SystemClock.elapsedRealtime() +
                                response.durationSeconds.toLong() * 1000L

                    session = response

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {
                    errorMessage = e.message
                        ?: "Չհաջողվեց սկսել քննությունը"

                } finally {
                    isLoading = false
                }
            }

            val currentSession = session

            when {

                token.isNullOrBlank() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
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
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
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

                            Button(
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Text("Վերադառնալ")
                            }
                        }
                    }
                }

                currentSession != null -> {

                    key(currentSession.id) {

                        QuestionsScreen(
                            navController = navController,
                            authViewClient = authViewClient,

                            flow = QuestionFlow.EXAM,

                            specialtyId = specialtyId,

                            backRoute = Screen.ExamScreen.route,

                            loadQuestions = {
                                currentSession.questions
                            },

                            examDeadlineMillis = deadlineMillis,

                            finishExam = { answers ->

                                val currentToken = requireNotNull(
                                    authViewClient.cachedJwt
                                )

                                examsApi.finishExam(
                                    authorization = "Bearer $currentToken",
                                    examId = currentSession.id,

                                    request = FinishExamRequest(
                                        answers = answers
                                    )
                                )
                            },

                            onExamFinished = { result ->
                                navController.navigate(
                                    Screen.ExamResultScreen.withArgs(
                                        Uri.encode(result.id)
                                    )
                                ) {
                                    popUpTo(entry.destination.id) {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        composable(route = Screen.ExamScreen.route) {
            ExamResultsScreen(
                navController = navController,
                authViewClient = authViewClient,

                loadResults = {
                    val token = requireNotNull(
                        authViewClient.cachedJwt
                    )

                    examsApi.getResults(
                        authorization = "Bearer $token"
                    )
                },

                loadSpecialties = {
                    examSpecialtiesApi.getSpecialties()
                        .filter { it.questionCount > 0 }
                        .map { dto ->
                            SpecialtyUiItem(
                                id = dto.id,
                                name = dto.nameHy,
                                slug = dto.slug,
                                questions = dto.questionCount
                            )
                        }
                },
                onStartExam = { specialtyId, questionCount ->
                    navController.navigate(
                        Screen.ExamQuestionScreen.withArgs(
                            Uri.encode(specialtyId)
                        ) + "?questionCount=$questionCount"
                    )
                },
                onOpenExam = { examId ->
                    navController.navigate(
                        Screen.ExamResultScreen.withArgs(
                            Uri.encode(examId)
                        )
                    )
                }
            )
        }
        composable(
            route = Screen.ExamResultScreen.route + "/{examId}",

            arguments = listOf(
                navArgument("examId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val examId = requireNotNull(
                entry.arguments?.getString("examId")
            )

            ExamResultContent(
                navController = navController,
                authViewClient = authViewClient,

                examId = examId,

                loadResult = {
                    val token = requireNotNull(
                        authViewClient.cachedJwt
                    )

                    examsApi.getResult(
                        authorization = "Bearer $token",
                        examId = examId
                    )
                },

                onContinue = {
                    val returnedToHistory =
                        navController.popBackStack(
                            route = Screen.ExamScreen.route,
                            inclusive = false
                        )

                    if (!returnedToHistory) {
                        navController.navigate(
                            Screen.ExamScreen.route
                        ) {
                            popUpTo(entry.destination.id) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                }
            )
        }
        composable(route = Screen.SettingsScreen.route){
            SettingsScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.ResourceScreen.route){
            val resourcesApi = remember {
                NetworkModule.retrofit.create(ResourcesApi::class.java)
            }
            ResourcesScreen(
                navController = navController,
                loadResources = {
                    resourcesApi.getResources().map{dto->
                        ResourceUiItem(
                            id = dto.id,
                            title = dto.title,
                            description = dto.description,
                            url = dto.url
                        )
                    }
                }
            )
        }
        composable(route = Screen.StatsScreen.route) {
            val sectionsApi = remember {
                NetworkModule.retrofit.create(SectionsApi::class.java)
            }
            StatsScreen(
                navController = navController,
                authViewClient = authViewClient,
                loadStats = {
                    val token = requireNotNull(authViewClient.cachedJwt)
                    val authorization = "Bearer $token"
                    coroutineScope {
                        val sectionsDeferred = async {
                            sectionsApi.getSections(
                                specialtyId = null,
                                authorization = authorization
                            )
                        }
                        val answersDeferred = async {
                            answersApi.getAnswers(
                                authorization = authorization
                            )
                        }
                        StatsUiData(
                            sections = sectionsDeferred.await(),
                            answers = answersDeferred.await()
                        )
                    }
                }
            )
        }
        composable(route = Screen.ProfileScreen.route){
            ProfileScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.AboutScreen.route){
            AboutScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.CategoryScreen.route){
            val specialtiesApi = remember {
                NetworkModule.retrofit.create(SpecialtiesApi::class.java)
            }
            CategoriesScreen(
                navController = navController,
                authViewClient = authViewClient,
                loadSpecialties = {
                    specialtiesApi.getSpecialties().map { dto ->
                        SpecialtyUiItem(
                            id = dto.id,
                            name = dto.nameHy,
                            slug = dto.slug,
                            questions = dto.questionCount
                        )
                    }
                }
            )
        }
        composable(
            route = Screen.CategoryScreen.route + "/{category}",
            arguments = listOf(
                navArgument("category") {
                    type = NavType.StringType
                    defaultValue = "Բաժիններ"
                    nullable = true
                }
            )
        ){ entry ->
            val slug = entry.arguments?.getString("category").orEmpty()
            val sectionsApi = remember { NetworkModule.retrofit.create(SectionsApi::class.java) }
            val specialtiesApi = remember { NetworkModule.retrofit.create(SpecialtiesApi::class.java) }
            var specialty by remember(slug) { mutableStateOf<SpecialtyDto?>(null) }
            var isLoading by remember(slug) { mutableStateOf(true) }
            var errorMessage by remember(slug) { mutableStateOf<String?>(null) }

            LaunchedEffect(slug) {
                isLoading = true
                errorMessage = null
                try {
                    specialty = specialtiesApi.getSpecialtyBySlug(slug) ?: throw Exception("Չհաջողվեց բեռնել մասնագիտությունը")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Չհաջողվեց բեռնել մասնագիտությունը"
                } finally {
                    isLoading = false
                }
            }

            val specialtyId = specialty?.id

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                specialty != null && specialtyId != null -> {
                    QuestionListScreen(
                        navController = navController,
                        name = specialty!!.nameHy,
                        specialtyId = specialtyId,
                        authViewClient = authViewClient,
                        loadSections = {
                            sectionsApi.getSections(
                                specialtyId = specialtyId,
                                authorization = authViewClient.cachedJwt
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { "Bearer $it" }
                            )
                        },
                        onOpenQuestions = { specialtyId, sectionId ->
                            val route = Screen.QuestionScreen.route +
                                    "?specialtyId=${Uri.encode(specialtyId)}" +
                                    (sectionId?.let {
                                        "&sectionId=${Uri.encode(it)}"
                                    } ?: "")

                            navController.navigate(route)
                        }
                    )
                }

                else -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Մասնագիտությունը չի գտնվել")
                    }
                }
            }
        }
        composable(route = Screen.WrongAnswersScreen.route) {
            WrongAnswersScreen(
                navController = navController,
                authViewClient = authViewClient,

                loadWrongAnswers = {
                    val token = requireNotNull(authViewClient.cachedJwt)

                    val answers = answersApi.getWrongAnswers(
                        authorization = "Bearer $token"
                    )

                    answers.map { answer ->
                        WrongAnswerUiItem(
                            answer = answer,
                            question = questionsApi.getQuestionById(
                                id = answer.questionId,
                                authorization = "Bearer $token"
                            )
                        )
                    }
                },

                onOpenQuestion = { questionId ->
                    navController.navigate(
                        Screen.ReviewQuestionScreen.withArgs(
                            Uri.encode(questionId)
                        ) + "?source=bookmarks"
                    )
                }
            )
        }
        composable(route = Screen.PassChangeScreen.route){
            ChangePasswordScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.AuthScreen.route){
            AuthScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.SubscriptionScreen.route) {
            SubscriptionScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(
            route = Screen.ReviewQuestionScreen.route +
                    "/{questionId}?source={source}",

            arguments = listOf(
                navArgument("questionId") {
                    type = NavType.StringType
                },

                navArgument("source") {
                    type = NavType.StringType
                    defaultValue = "wrong-answers"
                }
            )
        ) { entry ->

            val questionId = requireNotNull(
                entry.arguments?.getString("questionId")
            )

            val source = entry.arguments?.getString("source")

            QuestionsScreen(
                navController = navController,
                authViewClient = authViewClient,
                flow = QuestionFlow.PRACTICE,

                backRoute = if (source == "bookmarks") {
                    Screen.BookmarksScreen.route
                } else {
                    Screen.WrongAnswersScreen.route
                },

                bookmarksViewClient = bookmarksViewClient,

                loadQuestions = {
                    listOf(
                        questionsApi.getQuestionById(
                            id = questionId,

                            authorization = authViewClient.cachedJwt
                                ?.takeIf { it.isNotBlank() }
                                ?.let { "Bearer $it" }
                        )
                    )
                },

                submitAnswer = { token, request ->
                    answersApi.submitAnswer(
                        authorization = "Bearer $token",

                        request = request.copy(
                            mode = "review"
                        )
                    )
                },

                sendReport = { request, token ->
                    errorReportsApi.sendReport(
                        request = request,

                        authorization = token
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "Bearer $it" }
                    )
                }
            )
        }
    }
}