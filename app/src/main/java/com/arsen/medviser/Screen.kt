package com.arsen.medviser

sealed class Screen(val route: String) {
    object HomeScreen: Screen("home")
    object ResourceScreen: Screen("resource")
    object QuestionScreen: Screen("questions")
    object AchievementScreen: Screen("achievements")
    object SettingsScreen: Screen("settings")
    object StatsScreen: Screen("stats")
    object HardestScreen: Screen("hardest-questions")
    object RandomQuestionScreen: Screen("random-questions")
    object ProfileScreen: Screen("profile")
    object AboutScreen: Screen("about")
}