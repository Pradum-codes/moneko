package com.pradumcodes.moneko.data.model

data class TransactionQuery(
    val type: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val categoryId: String? = null,
    val searchQuery: String = "",
    val cursor: TransactionCursor? = null,
    val limit: Int
)

data class TransactionPage(
    val transactions: List<Transaction>,
    val nextCursor: TransactionCursor?,
    val hasMore: Boolean
)

data class TransactionCursor(
    val createdAt: Long,
    val id: String,
    val type: String
)

enum class TransactionTypeFilter {
    ALL,
    EXPENSE,
    INCOME
}