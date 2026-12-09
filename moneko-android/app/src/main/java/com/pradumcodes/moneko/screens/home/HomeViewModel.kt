package com.pradumcodes.moneko.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradumcodes.moneko.data.repository.category.CategoryRepository
import com.pradumcodes.moneko.data.repository.expense.ExpenseRepository
import com.pradumcodes.moneko.data.repository.income.IncomeRepository
import com.pradumcodes.moneko.screens.category.toUiCategory
import com.pradumcodes.moneko.screens.transaction.TransactionType
import com.pradumcodes.moneko.util.MoneyUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

private data class HomeCalculatedData(
    val balance: Long,
    val monthlyIncome: Long,
    val monthlyExpense: Long,
    val todaySpending: Long,
    val todayTransactionCount: Int,
    val recentTransactions: List<RecentTransactionUi>,
    val spendingCategories: List<SpendingCategorySummary>,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val incomeRepository: IncomeRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    init {
        observeMonthlyTotals()
    }

    private fun observeMonthlyTotals() {
        viewModelScope.launch {
            combine(
                expenseRepository.observeExpenses(),
                incomeRepository.observeIncomes(),
                categoryRepository.observeCategories()
            ) { expenses, incomes, categories ->

                val now = Calendar.getInstance()
                val currentYear = now.get(Calendar.YEAR)
                val currentMonth = now.get(Calendar.MONTH)

                val startOfToday = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val startOfTomorrow = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                }

                val todayStart = startOfToday.timeInMillis
                val tomorrowStart = startOfTomorrow.timeInMillis

                // -------------------------
                // Current month
                // -------------------------

                val currentMonthExpenses = expenses.filter {
                    val date = Calendar.getInstance().apply {
                        timeInMillis = it.createdAt
                    }

                    date.get(Calendar.YEAR) == currentYear &&
                            date.get(Calendar.MONTH) == currentMonth
                }

                val currentMonthIncomes = incomes.filter {
                    val date = Calendar.getInstance().apply {
                        timeInMillis = it.createdAt
                    }

                    date.get(Calendar.YEAR) == currentYear &&
                            date.get(Calendar.MONTH) == currentMonth
                }

                val monthlyExpense =
                    currentMonthExpenses.sumOf { it.amount }

                val monthlyIncome =
                    currentMonthIncomes.sumOf { it.amount }

                // -------------------------
                // Today
                // -------------------------

                val todaySpending = expenses
                    .filter {
                        it.createdAt in todayStart..<tomorrowStart
                    }
                    .sumOf { it.amount }

                val todayTransactionCount =
                    expenses.count {
                        it.createdAt in todayStart..<tomorrowStart
                    } +
                            incomes.count {
                                it.createdAt in todayStart..<tomorrowStart
                            }

                // -------------------------
                // Balance
                // -------------------------

                val totalExpense =
                    expenses.sumOf { it.amount }

                val totalIncome =
                    incomes.sumOf { it.amount }

                val balance =
                    totalIncome - totalExpense

                // -------------------------
                // Recent transactions
                // -------------------------

                val recentExpenses = currentMonthExpenses.map {
                    RecentTransactionUi(
                        id = it.id,
                        title = it.note ?: "Expense",
                        timestamp = it.createdAt,
                        amount = MoneyUtils.paiseToRupees(it.amount),
                        type = TransactionType.EXPENSE
                    )
                }

                val recentIncomes = currentMonthIncomes.map {
                    RecentTransactionUi(
                        id = it.id,
                        title = it.note ?: "Income",
                        timestamp = it.createdAt,
                        amount = MoneyUtils.paiseToRupees(it.amount),
                        type = TransactionType.INCOME
                    )
                }

                val recentTransactions =
                    (recentExpenses + recentIncomes)
                        .sortedByDescending { it.timestamp }
                        .take(5)

                // -------------------------
                // Category spending
                // -------------------------

                val totalMonthlyExpense =
                    currentMonthExpenses.sumOf { it.amount }

                val spendingByCategory =
                    currentMonthExpenses
                        .groupBy { it.categoryId }
                        .mapValues { (_, expensesForCategory) ->
                            expensesForCategory.sumOf { it.amount }
                        }

                val categoriesById =
                    categories.associateBy { it.id }

                val spendingCategories =
                    if (totalMonthlyExpense == 0L) {
                        emptyList()
                    } else {
                        spendingByCategory
                            .mapNotNull { (categoryId, amount) ->

                                val category =
                                    categoriesById[categoryId]
                                        ?: return@mapNotNull null

                                val percentage =
                                    (amount.toDouble() /
                                            totalMonthlyExpense.toDouble()) * 100f

                                SpendingCategorySummary(
                                    icon = category.toUiCategory().icon,
                                    categoryName = category.name,
                                    percentage = percentage
                                )
                            }
                            .sortedByDescending { it.percentage }
                            .take(5)
                    }

                HomeCalculatedData(
                    balance = balance,
                    monthlyIncome = monthlyIncome,
                    monthlyExpense = monthlyExpense,
                    todaySpending = todaySpending,
                    todayTransactionCount = todayTransactionCount,
                    recentTransactions = recentTransactions,
                    spendingCategories = spendingCategories
                )

            }.collect { data ->

                _uiState.update {
                    it.copy(
                        balance = MoneyUtils.paiseToRupees(data.balance),

                        monthlyIncome =
                            MoneyUtils.paiseToRupees(data.monthlyIncome),

                        monthlyExpense =
                            MoneyUtils.paiseToRupees(data.monthlyExpense),

                        todaySpending =
                            MoneyUtils.paiseToRupees(data.todaySpending),

                        todayTransactionCount =
                            data.todayTransactionCount,

                        recentTransactions =
                            data.recentTransactions,

                        spendingCategories =
                            data.spendingCategories
                    )
                }
            }
        }
    }
}