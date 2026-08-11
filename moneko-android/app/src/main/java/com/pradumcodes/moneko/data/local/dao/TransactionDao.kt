package com.pradumcodes.moneko.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.pradumcodes.moneko.data.model.TransactionRow

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT
            e.id AS id,
            'EXPENSE' AS type,
            e.amount AS amount,
            c.name AS title,
            e.note AS note,
            e.createdAt AS createdAt,
            e.categoryId AS categoryId,
            c.icon AS categoryIcon,
            c.color AS categoryColor
        FROM expense e
        INNER JOIN category c
            ON c.id = e.categoryId
        WHERE e.isDeleted = 0
            AND (:type = 'ALL' OR :type = 'EXPENSE')
            AND (:categoryId IS NULL OR e.categoryId = :categoryId)
            AND (
                :searchQuery = ''
                OR LOWER(c.name) LIKE '%' || LOWER(:searchQuery) || '%'
                OR LOWER(e.note) LIKE '%' || LOWER(:searchQuery) || '%'
            )
            AND (
                :cursorCreatedAt IS NULL
                OR e.createdAt < :cursorCreatedAt
                OR (
                    e.createdAt = :cursorCreatedAt
                    AND e.id < :cursorId
                )
                OR (
                    e.createdAt = :cursorCreatedAt
                    AND e.id = :cursorId
                    AND 'EXPENSE' < :cursorType
                )
            )

        UNION ALL

        SELECT
            i.id AS id,
            'INCOME' AS type,
            i.amount AS amount,
            c.name AS title,
            i.note AS note,
            i.createdAt AS createdAt,
            i.categoryId AS categoryId,
            c.icon AS categoryIcon,
            c.color AS categoryColor
        FROM income i
        INNER JOIN category c
            ON c.id = i.categoryId
        WHERE i.isDeleted = 0
            AND (:type = 'ALL' OR :type = 'INCOME')
            AND (:categoryId IS NULL OR i.categoryId = :categoryId)
            AND (
                :searchQuery = ''
                OR LOWER(c.name) LIKE '%' || LOWER(:searchQuery) || '%'
                OR LOWER(i.note) LIKE '%' || LOWER(:searchQuery) || '%'
            )
            AND (
                :cursorCreatedAt IS NULL
                OR i.createdAt < :cursorCreatedAt
                OR (
                    i.createdAt = :cursorCreatedAt
                    AND i.id < :cursorId
                )
                OR (
                    i.createdAt = :cursorCreatedAt
                    AND i.id = :cursorId
                    AND 'INCOME' < :cursorType
                )
            )

        ORDER BY createdAt DESC, id DESC, type DESC
        LIMIT :limit
    """
    )
    suspend fun getTransactions(
        type: String,
        categoryId: String?,
        searchQuery: String,
        cursorCreatedAt: Long?,
        cursorId: String?,
        cursorType: String?,
        limit: Int
    ): List<TransactionRow>
}