package com.ecofacts.app.data.model

/**
 * Data class representing a quiz question for the eco-quiz feature.
 * Contains question text, answer options, correct answer index, and explanation.
 * @author Irtiza Aziz
 */
data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)
