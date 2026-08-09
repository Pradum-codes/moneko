package com.pradumcodes.moneko.screens.transaction.add

import com.pradumcodes.moneko.R

enum class TransactionType {
    EXPENSE,
    INCOME,
    LOAN
}

enum class LoanType {
    LENT,
    BORROWED,
}

data class LoanDetails(
    val loanType: LoanType = LoanType.LENT,
    val personName: String = "",
    val dueDate: String = ""
)

data class Category(
    val id: String,
    val name: String,
    val icon: Int,
)

data class AddTransactionScreenUiState (
    val currentBalance: Double = 0.0,
    val amount: String = "",
    val category: Category = Category(id = "", name = "", icon = R.drawable.moenko_logo),
    val listOfCategories: List<Category> = emptyList(),
    val date: String = "Today",
    val time: String = "08:15 PM",
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val loanDetails: LoanDetails = LoanDetails(),
)
