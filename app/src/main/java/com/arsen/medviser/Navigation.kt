package com.arsen.medviser

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arsen.medviser.ui.screens.AboutScreen
import com.arsen.medviser.ui.screens.AchievementsScreen
import com.arsen.medviser.ui.screens.HardQuestionsScreen
import com.arsen.medviser.ui.screens.HomeScreen
import com.arsen.medviser.ui.screens.ProfileScreen
import com.arsen.medviser.ui.screens.QuestionsScreen
import com.arsen.medviser.ui.screens.RandomQuestionScreen
import com.arsen.medviser.ui.screens.ResourcesScreen
import com.arsen.medviser.ui.screens.SettingsScreen
import com.arsen.medviser.ui.screens.StatsScreen

@Composable
fun Navigation(){
    val navController = rememberNavController()
    NavHost(navController, startDestination = Screen.HomeScreen.route){
        composable(route = Screen.HomeScreen.route){
            HomeScreen(navController = navController)
        }
        composable(route = Screen.AchievementScreen.route){
            AchievementsScreen(navController = navController)
        }
        composable(route = Screen.QuestionScreen.route){
            QuestionsScreen(navController = navController)
        }
        composable(route = Screen.SettingsScreen.route){
            SettingsScreen(navController = navController)
        }
        composable(route = Screen.ResourceScreen.route){
            ResourcesScreen(navController = navController)
        }
        composable(route = Screen.StatsScreen.route) {
            StatsScreen(navController = navController)
        }
        composable(route = Screen.ProfileScreen.route){
            ProfileScreen(navController = navController)
        }
        composable(route = Screen.HardestScreen.route) {
            HardQuestionsScreen(navController = navController)
        }
        composable(route = Screen.RandomQuestionScreen.route){
            RandomQuestionScreen(navController = navController)
        }
        composable(route = Screen.AboutScreen.route){
            AboutScreen(navController = navController)
        }
    }
}