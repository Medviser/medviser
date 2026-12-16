package com.arsen.medviser.data

class HardQuestionsLoader(
    private val answersApi: AnswersApi,
    private val questionsApi: QuestionsApi
) {
    suspend fun load(
        token: String,
        specialtyId: String? = null,
        limit: Int = 30
    ): List<QuestionDto> {
        val authorization = "Bearer $token"

        val answers = answersApi.getAnswers(
            authorization = authorization,
            specialtyId = specialtyId
        )

        val rankedQuestions = answers
            .groupBy { it.questionId }
            .map { (questionId, history) ->
                val wrongAttempts = history.count {
                    !it.isCorrect
                }

                val difficulty =
                    wrongAttempts.toFloat() / history.size

                Triple(
                    questionId,
                    difficulty,
                    wrongAttempts
                )
            }
            .filter { it.third > 0 }
            .sortedWith(
                compareByDescending<Triple<String, Float, Int>> {
                    it.second
                }.thenByDescending {
                    it.third
                }
            )
            .take(limit.coerceIn(1, 100))

        return rankedQuestions.map { (questionId, _, _) ->
            questionsApi.getQuestionById(
                id = questionId,
                authorization = authorization
            )
        }
    }
}