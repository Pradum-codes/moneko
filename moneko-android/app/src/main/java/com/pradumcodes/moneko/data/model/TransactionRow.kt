package com.pradumcodes.moneko.data.model

data class TransactionRow(
    val id: String,
    val type: String,
    val amount: Long,
    val title: String,
    val note: String?,
    val createdAt: Long,
    val categoryId: String?,
    val categoryIcon: String?,
    val categoryColor: Long?
)