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
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

@OptIn(FlowPreview::class)
@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private var reloadJob: Job? = null
    private var loadMoreJob: Job? = null
    private val searchQueryFlow = MutableStateFlow("")

    private val _uiState = MutableStateFlow(
        TransactionScreenUiState()
    )

    val uiState: StateFlow<TransactionScreenUiState> =
        _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300)
                .collectLatest {
                    reloadTransactions()
                }
        }
        loadInitialTransactions()
    }

    fun onEvent(event: TransactionScreenEvent) {
        when (event) {

            is TransactionScreenEvent.SearchQueryChanged -> {
                _uiState.update {
                    it.copy(searchQuery = event.query)
                }
                searchQueryFlow.value = event.query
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
        loadMoreJob?.cancel()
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
                if (exception is CancellationException) throw exception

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

        loadMoreJob?.cancel()
        loadMoreJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoadingMore = true,
                    errorMessage = null
                )
            }

            try {
                val startState = _uiState.value
                val cursor = startState.nextCursor ?: return@launch

                val page = transactionRepository.getTransactions(
                    TransactionQuery(
                        type = startState.selectedType,
                        categoryId = startState.selectedCategoryId,
                        searchQuery = startState.searchQuery,
                        cursor = cursor,
                        limit = PAGE_SIZE
                    )
                )

                val currentState = _uiState.value
                if (currentState.selectedType == startState.selectedType &&
                    currentState.selectedCategoryId == startState.selectedCategoryId &&
                    currentState.searchQuery == startState.searchQuery
                ) {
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
                } else {
                    _uiState.update {
                        it.copy(isLoadingMore = false)
                    }
                }

            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception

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
