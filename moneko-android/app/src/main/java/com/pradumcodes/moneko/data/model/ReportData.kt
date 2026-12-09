package com.pradumcodes.moneko.data.model

data class CategoryChange(
    val categoryId: String,
    val categoryName: String,
    val currentAmount: Long,
    val previousAmount: Long,
    val absoluteChange: Long,
    val percentageChange: Double?
)

data class PeriodComparison(
    val income: MetricComparison,
    val expense: MetricComparison,
    val netCashFlow: MetricComparison
)

data class MetricComparison(
    val current: Long,
    val previous: Long,
    val absoluteChange: Long,
    val percentageChange: Double?
)

data class CategorySpending(
    val categoryId: String,
    val categoryName: String,
    val amount: Long,
    val percentage: Double
)

data class SpendingTrendPoint(
    val date: Long,
    val amount: Long
)
data class ReportSummary(
    val totalIncome: Long,
    val totalExpense: Long,
    val netCashFlow: Long,
    val savingsRate: Double?
)

/**
 * Represents a reporting period using [startDate, endDate).
 *
 * startDate is inclusive.
 * endDate is exclusive.
 */
data class ReportPeriod(
    val startDate: Long,
    val endDate: Long
)

data class DailyExpenseAggregate(
    val date: String,
    val amount: Long
)

data class CategoryExpenseAggregate(
    val categoryId: String,
    val categoryName: String,
    val amount: Long
)

data class ReportData(
    val period: ReportPeriod,
    val summary: ReportSummary,
    val spendingTrend: List<SpendingTrendPoint>,
    val categoryBreakdown: List<CategorySpending>,
    val periodComparison: PeriodComparison,
    val categoryChanges: List<CategoryChange>
)