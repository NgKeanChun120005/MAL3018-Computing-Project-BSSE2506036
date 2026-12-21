package com.example.ibinandroid.data.repository

import com.example.ibinandroid.data.model.Bin
import com.example.ibinandroid.data.model.WeightLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeBinRepository : BinRepository {
    override fun getBins(): Flow<List<Bin>> {
        return flowOf(
            listOf(
                Bin(
                    binId = "BIN-001",
                    materialType = "Paper",
                    currentWeightKg = 8.5,
                    capacityKg = 10.0,
                    department = "Production",
                    section = "Line A",
                ),
                Bin(
                    binId = "BIN-002",
                    materialType = "Paper",
                    currentWeightKg = 4.2,
                    capacityKg = 10.0,
                    department = "Office",
                    section = "Floor 2",
                ),
                Bin(
                    binId = "BIN-003",
                    materialType = "Metal",
                    currentWeightKg = 9.8,
                    capacityKg = 10.0,
                    department = "Maintenance",
                    section = "Workshop",
                ),
            )
        )
    }

    override fun observeLogs(): Flow<List<WeightLog>> {
        return flowOf(
            listOf(
                WeightLog(
                    logId = "LOG-001",
                    binId = "BIN-001",
                    weightKg = 8.5,
                    timestamp = System.currentTimeMillis() - 3600000,
                    departmentSnapshot = "Production",
                    sectionSnapshot = "Line A",
                ),
                WeightLog(
                    logId = "LOG-002",
                    binId = "BIN-003",
                    weightKg = 9.8,
                    timestamp = System.currentTimeMillis() - 7200000,
                    departmentSnapshot = "Maintenance",
                    sectionSnapshot = "Workshop",
                ),
            )
        )
    }
}
