package com.example.ibinandroid.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ibinandroid.data.model.WeightLog
import com.example.ibinandroid.data.repository.FakeBinRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class DepartmentSummary(
    val department: String,
    val weightKg: Double,
    val a4Reams: Double
)

data class MonthlySummary(
    val monthLabel: String,
    val paperKg: Double,
    val metalKg: Double
)

data class StatsUiState(
    val totalWeightKg: Double = 0.0,
    val totalPaperKg: Double = 0.0,
    val totalMetalKg: Double = 0.0,
    val totalA4Reams: Double = 0.0,
    val totalCollections: Int = 0,
    val byDepartment: List<DepartmentSummary> = emptyList(),
    val monthly: List<MonthlySummary> = emptyList()
)

class StatisticsViewModel(
    private val repository: FakeBinRepository = FakeBinRepository()
) : ViewModel() {

    private val A4_KG_PER_REAM = 6.9

    val stats: StateFlow<StatsUiState> = repository.observeLogs()
        .map { logs -> computeStats(logs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    private fun computeStats(logs: List<WeightLog>): StatsUiState {
        val paperLogs = logs.filter { it.binId.contains("paper") }
        val metalLogs = logs.filter { it.binId.contains("metal") }

        val paperTotal = paperLogs.sumOf { it.weightKg }
        val metalTotal = metalLogs.sumOf { it.weightKg }

        val byDept = paperLogs.groupBy { it.departmentSnapshot }
            .map { (dept, items) ->
                val w = items.sumOf { it.weightKg }
                DepartmentSummary(
                    department = dept,
                    weightKg = w,
                    a4Reams = w / A4_KG_PER_REAM
                )
            }.sortedByDescending { it.weightKg }

        val monthNames = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
        val monthly = logs.groupBy {
            val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
        }.map { (key, items) ->
            val monthIdx = key.split("-")[1].toInt()
            MonthlySummary(
                monthLabel = monthNames[monthIdx],
                paperKg = items.filter { it.binId.contains("paper") }.sumOf { it.weightKg },
                metalKg = items.filter { it.binId.contains("metal") }.sumOf { it.weightKg }
            )
        }.sortedBy { it.monthLabel }

        return StatsUiState(
            totalWeightKg = paperTotal + metalTotal,
            totalPaperKg = paperTotal,
            totalMetalKg = metalTotal,
            totalA4Reams = paperTotal / A4_KG_PER_REAM,
            totalCollections = logs.size,
            byDepartment = byDept,
            monthly = monthly
        )
    }
}