package com.pradumcodes.moneko.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.pradumcodes.moneko.data.model.CategoryExpenseAggregate
import com.pradumcodes.moneko.data.model.DailyExpenseAggregate

@Dao
interface ReportDao {

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0)
        FROM income
        WHERE isDeleted = 0
          AND createdAt >= :from
          AND createdAt < :to
        """
    )
    suspend fun getTotalIncome(
        from: Long,
        to: Long
    ): Long

    @Query(
        """
        SELECT COALESCE(SUM(amount), 0)
        FROM expense
        WHERE isDeleted = 0
          AND createdAt >= :from
          AND createdAt < :to
        """
    )
    suspend fun getTotalExpense(
        from: Long,
        to: Long
    ): Long

    @Query(
        """
        SELECT
            date(createdAt / 1000, 'unixepoch', 'localtime') AS date,
            SUM(amount) AS amount
        FROM expense
        WHERE isDeleted = 0
          AND createdAt >= :from
          AND createdAt < :to
        GROUP BY date
        ORDER BY date ASC
        """
    )
    suspend fun getDailyExpenses(
        from: Long,
        to: Long
    ): List<DailyExpenseAggregate>

    @Query(
        """
        SELECT
            e.categoryId AS categoryId,
            COALESCE(c.name, 'Unknown') AS categoryName,
            SUM(e.amount) AS amount
        FROM expense e
        LEFT JOIN category c
            ON c.id = e.categoryId
        WHERE e.isDeleted = 0
          AND e.createdAt >= :from
          AND e.createdAt < :to
        GROUP BY e.categoryId, c.name
        ORDER BY amount DESC
        """
    )
    suspend fun getExpensesByCategory(
        from: Long,
        to: Long
    ): List<CategoryExpenseAggregate>
}