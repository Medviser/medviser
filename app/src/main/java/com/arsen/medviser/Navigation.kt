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
    NavHost(navController, startDestination = Screen.HomeScreen.route){
        composable(route = Screen.HomeScreen.route){
            HomeScreen(
                navController = navController,
                authViewClient = authViewClient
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
                        Screen.ReviewQuestionScreen.withArgs(Uri.encode(questionId))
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
        composable(route = Screen.HardestScreen.route){
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.HARD_QUESTION,
                authViewClient = authViewClient,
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
                },
                bookmarksViewClient = bookmarksViewClient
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
        composable(route = Screen.ExamQuestionScreen.route){
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.EXAM,
                authViewClient = authViewClient,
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
        composable(route = Screen.ExamScreen.route){
            ExamResultsScreen(
                navController = navController,
                authViewClient = authViewClient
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
                        Screen.ReviewQuestionScreen.withArgs(Uri.encode(questionId))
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
            route = Screen.ReviewQuestionScreen.route + "/{questionId}",
            arguments = listOf(
                navArgument("questionId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val questionId = requireNotNull(
                entry.arguments?.getString("questionId")
            )

            QuestionsScreen(
                navController = navController,
                authViewClient = authViewClient,
                flow = QuestionFlow.PRACTICE,
                backRoute = Screen.WrongAnswersScreen.route,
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
                },
                bookmarksViewClient = bookmarksViewClient
            )
        }
    }
}