package com.pradumcodes.moneko.data.model

import com.pradumcodes.moneko.screens.transaction.TransactionType

data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: Long,
    val title: String,
    val note: String?,
    val createdAt: Long,
    val categoryId: String?,
    val categoryIcon: String?,
    val categoryColor: Long?
)