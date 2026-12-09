package com.pradumcodes.moneko.screens.transaction.view

import com.pradumcodes.moneko.data.model.TransactionTypeFilter

sealed interface TransactionScreenEvent {

    data class SearchQueryChanged(
        val query: String
    ) : TransactionScreenEvent

    data class TypeFilterChanged(
        val type: TransactionTypeFilter
    ) : TransactionScreenEvent

    data class CategoryFilterChanged(
        val categoryId: String?
    ) : TransactionScreenEvent

    data object LoadMoreClicked : TransactionScreenEvent

    data class TransactionClicked(
        val transactionId: String
    ) : TransactionScreenEvent

    data object DismissTransactionDialog : TransactionScreenEvent

    data object EditTransactionClicked : TransactionScreenEvent

    data object DeleteTransactionClicked : TransactionScreenEvent

    data object Retry : TransactionScreenEvent
}