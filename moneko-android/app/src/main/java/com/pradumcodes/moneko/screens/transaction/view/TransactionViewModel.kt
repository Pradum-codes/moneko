package com.pradumcodes.moneko.screens.transaction.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradumcodes.moneko.data.model.TransactionQuery
import com.pradumcodes.moneko.data.repository.transaction.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private var reloadJob: Job? = null

    private val _uiState = MutableStateFlow(
        TransactionScreenUiState()
    )

    val uiState: StateFlow<TransactionScreenUiState> =
        _uiState.asStateFlow()

    init {
        loadInitialTransactions()
    }

    fun onEvent(event: TransactionScreenEvent) {
        when (event) {

            is TransactionScreenEvent.SearchQueryChanged -> {
                _uiState.update {
                    it.copy(searchQuery = event.query)
                }
                reloadTransactions()
            }

            is TransactionScreenEvent.TypeFilterChanged -> {
                _uiState.update {
                    it.copy(selectedType = event.type)
                }
                reloadTransactions()
            }

            is TransactionScreenEvent.CategoryFilterChanged -> {
                _uiState.update {
                    it.copy(selectedCategoryId = event.categoryId)
                }
                reloadTransactions()
            }

            TransactionScreenEvent.LoadMoreClicked -> {
                loadMoreTransactions()
            }

            is TransactionScreenEvent.TransactionClicked -> {
                selectTransaction(event.transactionId)
            }

            TransactionScreenEvent.DismissTransactionDialog -> {
                dismissTransactionDialog()
            }

            TransactionScreenEvent.EditTransactionClicked -> {
                // Navigation/edit flow will be added later.
            }

            TransactionScreenEvent.DeleteTransactionClicked -> {
                // Delete flow will be added later.
            }

            TransactionScreenEvent.Retry -> {
                reloadTransactions()
            }
        }
    }

    private fun loadInitialTransactions() {
        reloadTransactions()
    }

    private fun reloadTransactions() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    transactions = emptyList(),
                    nextCursor = null,
                    hasMore = true,
                    isInitialLoading = true,
                    isLoadingMore = false,
                    errorMessage = null
                )
            }

            try {
                val state = _uiState.value

                val page = transactionRepository.getTransactions(
                    TransactionQuery(
                        type = state.selectedType,
                        categoryId = state.selectedCategoryId,
                        searchQuery = state.searchQuery,
                        cursor = null,
                        limit = PAGE_SIZE
                    )
                )

                _uiState.update {
                    it.copy(
                        transactions = page.transactions,
                        nextCursor = page.nextCursor,
                        hasMore = page.hasMore,
                        isInitialLoading = false,
                        errorMessage = null
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isInitialLoading = false,
                        errorMessage = exception.message
                            ?: "Unable to load transactions."
                    )
                }
            }
        }
    }

    private fun loadMoreTransactions() {

        val state = _uiState.value

        if (
            state.isInitialLoading ||
            state.isLoadingMore ||
            !state.hasMore ||
            state.nextCursor == null
        ) {
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoadingMore = true,
                    errorMessage = null
                )
            }

            try {
                val currentState = _uiState.value

                val page = transactionRepository.getTransactions(
                    TransactionQuery(
                        type = currentState.selectedType,
                        categoryId = currentState.selectedCategoryId,
                        searchQuery = currentState.searchQuery,
                        cursor = currentState.nextCursor,
                        limit = PAGE_SIZE
                    )
                )

                _uiState.update {
                    it.copy(
                        transactions =
                            it.transactions + page.transactions,
                        nextCursor = page.nextCursor,
                        hasMore = page.hasMore,
                        isLoadingMore = false,
                        errorMessage = null
                    )
                }

            } catch (exception: Exception) {

                _uiState.update {
                    it.copy(
                        isLoadingMore = false,
                        errorMessage = exception.message
                            ?: "Unable to load more transactions."
                    )
                }
            }
        }
    }

    private fun selectTransaction(transactionId: String) {

        val transaction = _uiState.value.transactions
            .find { it.id == transactionId }
            ?: return

        _uiState.update {
            it.copy(
                selectedTransaction = transaction,
                showTransactionDialog = true
            )
        }
    }

    private fun dismissTransactionDialog() {
        _uiState.update {
            it.copy(
                selectedTransaction = null,
                showTransactionDialog = false
            )
        }
    }

    companion object {
        private const val PAGE_SIZE = 50
    }
}
