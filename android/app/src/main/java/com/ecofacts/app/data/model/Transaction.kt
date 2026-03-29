package com.ecofacts.app.data.model

/**
 * Data class representing a transaction in the eco-points system.
 * Used for displaying transaction history in the wallet/points screen.
 * @author Irtiza Aziz
 */
data class Transaction(
    val id: String = "",
    val icon: String = "",
    val color: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val date: String = "",
    val amount: String = "",
    val isNegative: Boolean = false
)
