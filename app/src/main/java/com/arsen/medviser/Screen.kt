package com.arsen.medviser

sealed class Screen(val route: String) {
    object HomeScreen : Screen("home")
    object ResourceScreen : Screen("resource")

    // Հարցերի ռեժիմներ
    object QuestionScreen : Screen("questions")
    object HardestScreen : Screen("questions/hard")
    object RandomQuestionScreen : Screen("questions/random")
    object ExamQuestionScreen : Screen("questions/exam")
    object ReviewQuestionScreen : Screen("review-question")

    // Քննություններ
    object ExamScreen : Screen("exam")
    object ExamResultScreen : Screen("exam-result")

    // Օգտատիրոջ գործառույթներ
    object BookmarksScreen : Screen("bookmarks")
    object WrongAnswersScreen : Screen("wrong-answers")
    object StatsScreen : Screen("stats")
    object ProfileScreen : Screen("profile")
    object PassChangeScreen : Screen("pass-change")
    object AuthScreen : Screen("auth")
    object SubscriptionScreen : Screen("subscription")

    // Մնացած էկրաններ
    object SettingsScreen : Screen("settings")
    object AboutScreen : Screen("about")
    object CategoryScreen : Screen("categories")

    fun withArgs(vararg args: String): String {
        return buildString {
            append(route)
            args.forEach { arg -> append("/$arg") }
        }
    }
}