package com.arsen.medviser.data

data class StatsUiData(
    val sections: List<SectionDto> = emptyList(),
    val answers: List<AnswerDto> = emptyList()
) {
    val totalQuestions: Int
        get() = sections.sumOf { it.questionCount }

    val correctCount: Int
        get() = sections.sumOf { it.correctCount }

    val wrongCount: Int
        get() = sections.sumOf { it.wrongCount }

    val answeredCount: Int
        get() = correctCount + wrongCount

    val unansweredCount: Int
        get() = (totalQuestions - answeredCount)
            .coerceAtLeast(0)

    val accuracy: Float
        get() = if (answeredCount > 0) {
            correctCount.toFloat() / answeredCount
        } else {
            0f
        }

    val completion: Float
        get() = if (totalQuestions > 0) {
            answeredCount.toFloat() / totalQuestions
        } else {
            0f
        }

    val totalAttempts: Int
        get() = answers.size

    val correctAttempts: Int
        get() = answers.count { it.isCorrect }

    val wrongAttempts: Int
        get() = answers.count { !it.isCorrect }

    val attemptAccuracy: Float
        get() = if (totalAttempts > 0) {
            correctAttempts.toFloat() / totalAttempts
        } else {
            0f
        }
}