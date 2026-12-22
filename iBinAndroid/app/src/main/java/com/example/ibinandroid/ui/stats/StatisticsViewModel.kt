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

data class MonthlySummary(val monthLabel: String, val paperKg: Double, val metalKg: Double)

data class StatsUiState(
    val totalWeightKg: Double = 0.0,
    val totalPaperKg: Double = 0.0,
    val totalMetalKg: Double = 0.0,
    val totalCollections: Int = 0,
    val monthly: List<MonthlySummary> = emptyList()
)

class StatisticsViewModel(
    private val repository: FakeBinRepository = FakeBinRepository()
) : ViewModel() {

    val stats: StateFlow<StatsUiState> = repository.observeLogs()
        .map { logs -> computeStats(logs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    private fun computeStats(logs: List<WeightLog>): StatsUiState {
        val paperTotal = logs.filter { it.binId.contains("paper") }.sumOf { it.weightKg }
        val metalTotal = logs.filter { it.binId.contains("metal") }.sumOf { it.weightKg }

        val monthNames = arrayOf("Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")
        val grouped = logs.groupBy {
            val cal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
        }.map { (key, items) ->
            val parts = key.split("-")
            val monthIdx = parts[1].toInt()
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
            totalCollections = logs.size,
            monthly = grouped
        )
    }
}