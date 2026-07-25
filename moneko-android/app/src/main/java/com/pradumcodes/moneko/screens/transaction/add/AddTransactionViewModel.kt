package com.pradumcodes.moneko.screens.transaction.add

import androidx.lifecycle.ViewModel
import com.pradumcodes.moneko.data.repository.category.CategoryRepository
import com.pradumcodes.moneko.data.repository.expense.ExpenseRepository
import com.pradumcodes.moneko.data.repository.income.IncomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val incomeRepository: IncomeRepository,
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AddTransactionScreenUiState())
    val uiState = _uiState.asStateFlow()


    private val _effect =
        MutableSharedFlow<AddTransactionEffect>()

    val effect =
        _effect.asSharedFlow()

    fun onEvent(
        event: AddTransactionEvent
    ) {
        when(event) {
            is AddTransactionEvent.AmountChanged -> {
                _uiState.update {
                    it.copy(amount = event.amount)
                }
            }
            is AddTransactionEvent.CategorySelected -> {
                _uiState.update {
                    it.copy(category = event.category)
                }
            }
            is AddTransactionEvent.DateChanged -> {
                _uiState.update {
                    it.copy(date = event.date)
                }
            }
            is AddTransactionEvent.NoteChanged -> {
                _uiState.update {
                    it.copy(note = event.note)
                }
            }
            is AddTransactionEvent.TimeChanged -> {
                _uiState.update {
                    it.copy(time = event.time)
                }
            }
            is AddTransactionEvent.TypeChanged -> {
                _uiState.update {
                    it.copy(type = event.type)
                }
            }
            is AddTransactionEvent.DueDateChanged -> {
                _uiState.update {
                    it.copy(
                        loanDetails = it.loanDetails.copy(
                            dueDate = event.date
                        )
                    )
                }
            }
            is AddTransactionEvent.LoanTypeChanged -> {
                _uiState.update {
                    it.copy(
                        loanDetails = it.loanDetails.copy(
                            loanType = event.type
                        )
                    )
                }
            }
            is AddTransactionEvent.PersonNameChanged -> {
                _uiState.update {
                    it.copy(
                        loanDetails = it.loanDetails.copy(
                            personName = event.name
                        )
                    )
                }
            }
            AddTransactionEvent.SaveClicked -> saveTransaction()
        }
    }

    fun saveTransaction() {

    }

    fun validation() : Boolean {
        return _uiState.value.amount.isNotEmpty() &&
                _uiState.value.category.isNotEmpty() &&
                _uiState.value.date.isNotEmpty() &&
                _uiState.value.time.isNotEmpty()
    }
}