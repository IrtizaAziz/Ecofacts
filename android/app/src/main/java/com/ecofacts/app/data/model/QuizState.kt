package com.ecofacts.app.data.model

/**
 * Sealed class representing the state of the daily quiz
 * @author Irtiza Aziz
 */
sealed class QuizState {
    /**
     * No quiz is currently active
     */
    object Idle : QuizState()
    
    /**
     * Quiz question is being fetched from the CuratorAgent
     */
    object Loading : QuizState()
    
    /**
     * Quiz is active and ready for user input
     */
    data class Active(val question: QuizQuestion) : QuizState()
    
    /**
     * Quiz has been completed
     * @param isCorrect Whether the user answered correctly
     * @param reward Points awarded (500 if correct, 0 if incorrect)
     */
    data class Completed(
        val question: QuizQuestion,
        val selectedOptionIndex: Int,
        val success: Boolean,
        val reward: Int
    ) : QuizState()

    /**
     * Error occurred while fetching quiz
     */
    data class Error(val message: String) : QuizState()
}
