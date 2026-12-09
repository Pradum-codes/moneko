package com.pradumcodes.moneko.screens.report

import com.pradumcodes.moneko.data.model.ReportData
import java.util.Calendar

data class ReportUiState(
    val isLoading: Boolean = false,
    val report: ReportData? = null,
    val error: String? = null,
    val selectedCalendar: Calendar = Calendar.getInstance()
)