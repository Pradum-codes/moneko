package com.pradumcodes.moneko.screens.transaction.add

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

data class AddTransactionScreenUiState (
    val currentBalance: Double = 0.0,
    val amount: String = "",
    val category: String = "Shopping",
    val date: String = "Today",
    val time: String = "08:15 PM",
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val loanDetails: LoanDetails = LoanDetails(),
)
