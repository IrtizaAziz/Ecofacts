package com.ecofacts.app.agents

/**
 * Sealed class for agent operation results.
 * @author Irtiza Aziz
 */
sealed class AgentResult<out T> {
    data class Success<out T>(val data: T) : AgentResult<T>()
    data class Error(val message: String) : AgentResult<Nothing>()
}
