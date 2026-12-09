package com.pradumcodes.moneko.screens.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradumcodes.moneko.data.model.ReportPeriod
import com.pradumcodes.moneko.data.repository.report.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val selectedCalendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private val _uiState = MutableStateFlow(
        ReportUiState(selectedCalendar = selectedCalendar.clone() as Calendar)
    )

    val uiState: StateFlow<ReportUiState> =
        _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        loadReport(isInitial = true)
    }

    fun previousMonth() {
        selectedCalendar.add(Calendar.MONTH, -1)
        loadReport(isInitial = false)
    }

    fun nextMonth() {
        selectedCalendar.add(Calendar.MONTH, 1)
        loadReport(isInitial = false)
    }

    private fun loadReport(isInitial: Boolean = false) {
        reportJob?.cancel()
        reportJob = viewModelScope.launch {
            if (isInitial || _uiState.value.report == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = true,
                    selectedCalendar = selectedCalendar.clone() as Calendar,
                    error = null
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    selectedCalendar = selectedCalendar.clone() as Calendar,
                    error = null
                )
            }

            try {
                val period = getMonthPeriod(selectedCalendar)
                val report = reportRepository.getReport(period)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    report = report
                )

            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message ?: "Unable to load report"
                )
            }
        }
    }

    private fun getMonthPeriod(calendar: Calendar): ReportPeriod {
        val start = calendar.clone() as Calendar
        val end = start.clone() as Calendar
        end.add(Calendar.MONTH, 1)

        return ReportPeriod(
            startDate = start.timeInMillis,
            endDate = end.timeInMillis
        )
    }
}