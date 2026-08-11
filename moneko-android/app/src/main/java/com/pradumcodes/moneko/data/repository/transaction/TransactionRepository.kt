package com.pradumcodes.moneko.data.repository.transaction

import com.pradumcodes.moneko.data.local.dao.TransactionDao
import com.pradumcodes.moneko.data.model.Transaction
import com.pradumcodes.moneko.data.model.TransactionCursor
import com.pradumcodes.moneko.data.model.TransactionPage
import com.pradumcodes.moneko.data.model.TransactionQuery
import com.pradumcodes.moneko.data.model.TransactionRow
import com.pradumcodes.moneko.data.repository.expense.ExpenseRepository
import com.pradumcodes.moneko.data.repository.income.IncomeRepository
import com.pradumcodes.moneko.screens.transaction.TransactionType
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val expenseRepository: ExpenseRepository,
    private val incomeRepository: IncomeRepository,
) {

    suspend fun getTransactions(
        query: TransactionQuery
    ): TransactionPage {

        val rows = transactionDao.getTransactions(
            type = query.type.name,
            categoryId = query.categoryId,
            searchQuery = query.searchQuery,
            cursorCreatedAt = query.cursor?.createdAt,
            cursorId = query.cursor?.id,
            cursorType = query.cursor?.type,
            limit = query.limit + 1
        )

        val hasMore = rows.size > query.limit

        val transactions = rows
            .take(query.limit)
            .map { it.toTransaction() }

        val nextCursor =
            if (hasMore) {
                rows[query.limit - 1].toCursor()
            } else {
                null
            }

        return TransactionPage(
            transactions = transactions,
            nextCursor = nextCursor,
            hasMore = hasMore
        )
    }

    suspend fun updateTransaction(
        transactionId: String,
        type: TransactionType,
        amount: Long,
        categoryId: String,
        note: String?
    ) {
        when (type) {

            TransactionType.EXPENSE -> {
                expenseRepository.updateExpense(
                    expenseId = transactionId,
                    amount = amount,
                    categoryId = categoryId,
                    note = note
                )
            }

            TransactionType.INCOME -> {
                incomeRepository.updateIncome(
                    incomeId = transactionId,
                    amount = amount,
                    categoryId = categoryId,
                    note = note
                )
            }

            TransactionType.LOAN -> {
                throw IllegalArgumentException(
                    "Loan transactions are not supported by Transaction History."
                )
            }
        }
    }

    suspend fun deleteTransaction(
        transactionId: String,
        type: TransactionType
    ) {
        when (type) {

            TransactionType.EXPENSE -> {
                expenseRepository.deleteExpense(transactionId)
            }

            TransactionType.INCOME -> {
                incomeRepository.deleteIncome(transactionId)
            }

            TransactionType.LOAN -> {
                throw IllegalArgumentException(
                    "Loan transactions are not supported by Transaction History."
                )
            }
        }
    }

    private fun TransactionRow.toTransaction(): Transaction {
        return Transaction(
            id = id,
            type = when (type) {
                "EXPENSE" -> TransactionType.EXPENSE
                "INCOME" -> TransactionType.INCOME
                else -> error("Unknown transaction type: $type")
            },
            amount = amount,
            title = title,
            note = note,
            createdAt = createdAt,
            categoryId = categoryId,
            categoryIcon = categoryIcon,
            categoryColor = categoryColor
        )
    }

    private fun TransactionRow.toCursor(): TransactionCursor {
        return TransactionCursor(
            createdAt = createdAt,
            id = id,
            type = type
        )
    }
}