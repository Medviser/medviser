package com.arsen.medviser

sealed class Screen(val route: String) {
    object HomeScreen: Screen("home")
    object ResourceScreen: Screen("resource")
    object QuestionScreen: Screen("questions")
    object HardestScreen: Screen("questions/hard")
    object RandomQuestionScreen: Screen("questions/random")
    object ExamQuestionScreen: Screen("questions/exam")
    object AchievementScreen: Screen("achievements")
    object SettingsScreen: Screen("settings")
    object StatsScreen: Screen("stats")
    object ExamScreen: Screen("exam")
    object ProfileScreen: Screen("profile")
    object AboutScreen: Screen("about")
    object CategoryScreen: Screen("categories")
    object WrongAnswersScreen: Screen("wrong-answers")
    object AuthRegister: Screen("register")
    object PassChangeScreen: Screen("pass-change")
    object AuthLogin: Screen("login")

    fun withArgs(vararg args: String): String {
        return buildString{
            append(route)
            args.forEach { arg -> append("/$arg") }
        }
    }
}