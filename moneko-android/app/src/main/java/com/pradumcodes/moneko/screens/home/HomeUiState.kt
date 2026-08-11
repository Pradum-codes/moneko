package com.pradumcodes.moneko.screens.home

import com.pradumcodes.moneko.screens.transaction.TransactionType

data class LoanSummary(
    val toReceive: Double = 0.0,
    val toPay: Double = 0.0,
)

data class SpendingCategorySummary(
    val icon: Int?,
    val categoryName: String,
    val percentage: Double,
)


data class RecentTransactionUi(
    val id: String,
    val title: String,
    val timestamp: Long,
    val amount: Double,
    val type: TransactionType,
)
data class HomeUiState(

    // Hero Card
    val balance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,

    // Summary Cards
    val todaySpending: Double = 0.0,
    val todayTransactionCount: Int = 0,

    val loanSummary: LoanSummary = LoanSummary(),

    // Recent Activity
    val recentTransactions: List<RecentTransactionUi> = emptyList(),

    // Spending Categories
    val spendingCategories: List<SpendingCategorySummary> = emptyList(),

    // Screen State
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
