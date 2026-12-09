package com.pradumcodes.moneko.screens.transaction.add

import com.pradumcodes.moneko.screens.transaction.TransactionType

sealed interface AddTransactionEvent {

    data class AmountChanged(
        val amount: String
    ) : AddTransactionEvent

    data class NoteChanged(
        val note: String
    ) : AddTransactionEvent

    data class TypeChanged(
        val type: TransactionType
    ) : AddTransactionEvent

    data class CategorySelected(
        val category: Category
    ) : AddTransactionEvent

    data class DateChanged(
        val date: String
    ) : AddTransactionEvent

    data class TimeChanged(
        val time: String
    ) : AddTransactionEvent

    data class LoanTypeChanged(
        val type: LoanType
    ) : AddTransactionEvent

    data class PersonNameChanged(
        val name: String
    ) : AddTransactionEvent

    data class DueDateChanged(
        val date: String
    ) : AddTransactionEvent

    data object SaveClicked : AddTransactionEvent
}