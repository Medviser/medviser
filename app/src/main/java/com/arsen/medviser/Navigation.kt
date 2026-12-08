package com.arsen.medviser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arsen.medviser.data.ResourcesApi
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

@Composable
fun Navigation(authViewClient: AuthViewClient){
    val navController = rememberNavController()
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
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.QuestionScreen.route){
            QuestionsScreen(
                navController = navController,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.HardestScreen.route){
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.HARD_QUESTION,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.RandomQuestionScreen.route){
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.RANDOM_QUESTION,
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.ExamQuestionScreen.route){
            QuestionsScreen(
                navController = navController,
                flow = QuestionFlow.EXAM,
                authViewClient = authViewClient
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
        composable(route = Screen.StatsScreen.route){
            StatsScreen(
                navController = navController,
                authViewClient = authViewClient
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
                            slug = dto.slug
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
            QuestionListScreen(
                navController = navController,
                name = entry.arguments?.getString("category"),
                authViewClient = authViewClient
            )
        }
        composable(route = Screen.WrongAnswersScreen.route){
            WrongAnswersScreen(
                navController = navController,
                authViewClient = authViewClient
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
    }
}