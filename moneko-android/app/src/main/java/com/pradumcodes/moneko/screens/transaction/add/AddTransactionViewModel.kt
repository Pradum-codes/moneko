package com.pradumcodes.moneko.screens.transaction.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradumcodes.moneko.R
import com.pradumcodes.moneko.data.local.entity.CategoryEntity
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
import kotlinx.coroutines.launch

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val incomeRepository: IncomeRepository,
) : ViewModel() {

    init {
        getBalance()
        observeCategories()
    }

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
        viewModelScope.launch {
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
    }

    suspend fun saveTransaction() {
        val error = validation()

        if(error != null) {
            _effect.emit(AddTransactionEffect.ShowSnackbar(error))
            return
        }

        val amountValue = _uiState.value.amount.toDoubleOrNull()?.toLong() ?: 0L

        try {
            when(_uiState.value.type) {
                TransactionType.EXPENSE -> {
                    expenseRepository.createExpense(
                        amount = amountValue,
                        categoryId = _uiState.value.category.id,
                        note = _uiState.value.note,
                    )
                }
                TransactionType.INCOME -> {
                    incomeRepository.createIncome(
                        amount = amountValue,
                        categoryId = _uiState.value.category.id,
                        note = _uiState.value.note,
                    )
                }
                TransactionType.LOAN -> {
                    // Handle loan creation logic here
                }
            }
            _effect.emit(AddTransactionEffect.NavigateBack)
        } catch (e: Exception) {
            _effect.emit(AddTransactionEffect.ShowSnackbar(e.message ?: "Failed to save transaction"))
        }
    }

    private fun validation() : String? {
        if(_uiState.value.amount.isBlank()) {
            return "Amount is required"
        }
        if(_uiState.value.category.id.isBlank()) {
            return "Category is required"
        }
        if(_uiState.value.date.isBlank()) {
            return "Date is required"
        }
        if(_uiState.value.time.isBlank()) {
            return "Time is required"
        }

        return null
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories().collect { categories ->

                _uiState.update { state ->
                    state.copy(
                        listOfCategories = categories.map { it.toUiCategory() }
                    )
                }

            }
        }
    }

    private fun CategoryEntity.toUiCategory(): Category {
        return Category(
            id = id,
            name = name,
            icon = mapIcon(icon)
        )
    }

    private fun mapIcon(iconName: String?): Int {
        return when (iconName) {
            "cat_food" -> R.drawable.cat_food
            "cat_transport" -> R.drawable.cat_transport
            "cat_groceries" -> R.drawable.cat_groceries
            "cat_rent" -> R.drawable.cat_rent
            "cat_utilities" -> R.drawable.cat_utilities
            "cat_entertainment" -> R.drawable.cat_entertainment
            "cat_health" -> R.drawable.cat_health
            "cat_salary" -> R.drawable.cat_salary
            "cat_pocket_money" -> R.drawable.cat_pocket_money
            "cat_business" -> R.drawable.cat_business
            "cat_interest" -> R.drawable.cat_interest

            else -> R.drawable.moenko_logo
        }
    }

    private fun getBalance() {
        viewModelScope.launch {
            val totalIncome = incomeRepository.getTotalIncome()
            val totalExpense = expenseRepository.getTotalExpense()

            _uiState.update {
                it.copy(
                    currentBalance = (totalIncome - totalExpense).toDouble()
                )
            }
        }
    }
}