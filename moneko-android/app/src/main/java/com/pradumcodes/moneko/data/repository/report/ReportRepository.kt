package com.pradumcodes.moneko.data.repository.report

import com.pradumcodes.moneko.data.local.dao.ReportDao
import com.pradumcodes.moneko.data.model.CategoryChange
import com.pradumcodes.moneko.data.model.CategoryExpenseAggregate
import com.pradumcodes.moneko.data.model.CategorySpending
import com.pradumcodes.moneko.data.model.DailyExpenseAggregate
import com.pradumcodes.moneko.data.model.MetricComparison
import com.pradumcodes.moneko.data.model.PeriodComparison
import com.pradumcodes.moneko.data.model.ReportData
import com.pradumcodes.moneko.data.model.ReportPeriod
import com.pradumcodes.moneko.data.model.ReportSummary
import com.pradumcodes.moneko.data.model.SpendingTrendPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

class ReportRepository @Inject constructor(
    private val reportDao: ReportDao
) {

    suspend fun getReport(
        period: ReportPeriod
    ): ReportData {

        val previousPeriod = ReportPeriod(
            startDate = period.startDate.minusMonths(1),
            endDate = period.startDate
        )

        // Current period
        val totalIncome = reportDao.getTotalIncome(
            from = period.startDate,
            to = period.endDate
        )

        val totalExpense = reportDao.getTotalExpense(
            from = period.startDate,
            to = period.endDate
        )

        val dailyExpenses = reportDao.getDailyExpenses(
            from = period.startDate,
            to = period.endDate
        )

        val currentCategories = reportDao.getExpensesByCategory(
            from = period.startDate,
            to = period.endDate
        )

        // Previous period
        val previousIncome = reportDao.getTotalIncome(
            from = previousPeriod.startDate,
            to = previousPeriod.endDate
        )

        val previousExpense = reportDao.getTotalExpense(
            from = previousPeriod.startDate,
            to = previousPeriod.endDate
        )

        val previousCategories = reportDao.getExpensesByCategory(
            from = previousPeriod.startDate,
            to = previousPeriod.endDate
        )

        // Summary
        val netCashFlow = totalIncome - totalExpense

        val savingsRate = if (totalIncome == 0L) {
            null
        } else {
            netCashFlow.toDouble() / totalIncome * 100
        }

        val summary = ReportSummary(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netCashFlow = netCashFlow,
            savingsRate = savingsRate
        )

        // Category breakdown
        val categoryBreakdown = currentCategories.map { category ->
            CategorySpending(
                categoryId = category.categoryId,
                categoryName = category.categoryName,
                amount = category.amount,
                percentage = if (totalExpense == 0L) {
                    0.0
                } else {
                    category.amount.toDouble() / totalExpense * 100
                }
            )
        }

        // Period comparison
        val previousNetCashFlow = previousIncome - previousExpense

        val periodComparison = PeriodComparison(
            income = compare(
                current = totalIncome,
                previous = previousIncome
            ),
            expense = compare(
                current = totalExpense,
                previous = previousExpense
            ),
            netCashFlow = compare(
                current = netCashFlow,
                previous = previousNetCashFlow
            )
        )

        // Category changes
        val categoryChanges = buildCategoryChanges(
            currentCategories = currentCategories,
            previousCategories = previousCategories
        )

        // Spending trend
        val spendingTrend = buildSpendingTrend(
            period = period,
            dailyExpenses = dailyExpenses
        )

        return ReportData(
            period = period,
            summary = summary,
            spendingTrend = spendingTrend,
            categoryBreakdown = categoryBreakdown,
            periodComparison = periodComparison,
            categoryChanges = categoryChanges
        )
    }

    private fun compare(
        current: Long,
        previous: Long
    ): MetricComparison {

        val absoluteChange = current - previous

        val percentageChange = if (previous == 0L) {
            null
        } else {
            absoluteChange.toDouble() / previous * 100
        }

        return MetricComparison(
            current = current,
            previous = previous,
            absoluteChange = absoluteChange,
            percentageChange = percentageChange
        )
    }

    private fun buildCategoryChanges(
        currentCategories: List<CategoryExpenseAggregate>,
        previousCategories: List<CategoryExpenseAggregate>
    ): List<CategoryChange> {

        val currentByCategory =
            currentCategories.associateBy { it.categoryId }

        val previousByCategory =
            previousCategories.associateBy { it.categoryId }

        val categoryIds =
            currentByCategory.keys + previousByCategory.keys

        return categoryIds
            .map { categoryId ->

                val current = currentByCategory[categoryId]
                val previous = previousByCategory[categoryId]

                val currentAmount = current?.amount ?: 0L
                val previousAmount = previous?.amount ?: 0L

                val absoluteChange =
                    currentAmount - previousAmount

                val percentageChange = if (previousAmount == 0L) {
                    null
                } else {
                    absoluteChange.toDouble() / previousAmount * 100
                }

                CategoryChange(
                    categoryId = categoryId,
                    categoryName =
                        current?.categoryName
                            ?: previous?.categoryName
                            ?: "Unknown",
                    currentAmount = currentAmount,
                    previousAmount = previousAmount,
                    absoluteChange = absoluteChange,
                    percentageChange = percentageChange
                )
            }
            .sortedByDescending {
                kotlin.math.abs(it.absoluteChange)
            }
    }

    private fun buildSpendingTrend(
        period: ReportPeriod,
        dailyExpenses: List<DailyExpenseAggregate>
    ): List<SpendingTrendPoint> {

        val sdf = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        val expensesByDate = dailyExpenses.associate { expense ->
            val timestamp = try {
                sdf.parse(expense.date)?.time ?: 0L
            } catch (_: Exception) {
                0L
            }

            timestamp.toStartOfDay() to expense.amount
        }

        val result = mutableListOf<SpendingTrendPoint>()

        var currentDate = period.startDate
        val endDate = period.endDate

        while (currentDate < endDate) {

            result += SpendingTrendPoint(
                date = currentDate,
                amount = expensesByDate[currentDate] ?: 0L
            )

            currentDate = currentDate.plusDays(1)
        }

        return result
    }

    private fun Long.toStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = this

        calendar.set(
            Calendar.HOUR_OF_DAY,
            0
        )
        calendar.set(
            Calendar.MINUTE,
            0
        )
        calendar.set(
            Calendar.SECOND,
            0
        )
        calendar.set(
            Calendar.MILLISECOND,
            0
        )

        return calendar.timeInMillis
    }

    private fun Long.minusMonths(months: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = this
        calendar.add(Calendar.MONTH, -months)

        return calendar.timeInMillis
    }

    private fun Long.plusDays(days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = this
        calendar.add(Calendar.DAY_OF_YEAR, days)

        return calendar.timeInMillis
    }
}