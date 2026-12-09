package com.pradumcodes.moneko.screens.transaction.view

import com.pradumcodes.moneko.data.model.Transaction
import com.pradumcodes.moneko.data.model.TransactionCursor
import com.pradumcodes.moneko.data.model.TransactionTypeFilter

data class TransactionScreenUiState(
    val transactions: List<Transaction> = emptyList(),

    val searchQuery: String = "",

    val selectedType: TransactionTypeFilter =
        TransactionTypeFilter.ALL,

    val selectedCategoryId: String? = null,

    val nextCursor: TransactionCursor? = null,

    val hasMore: Boolean = true,

    val isInitialLoading: Boolean = false,

    val isLoadingMore: Boolean = false,

    val errorMessage: String? = null,

    val selectedTransaction: Transaction? = null,

    val showTransactionDialog: Boolean = false
)