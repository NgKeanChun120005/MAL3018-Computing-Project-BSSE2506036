package com.example.ibinandroid.data.repository

import com.example.ibinandroid.data.model.Bin
import com.example.ibinandroid.data.model.WeightLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeBinRepository : BinRepository {

    private val _bins = MutableStateFlow(
        listOf(
            Bin(
                binId = "paper_bin_01",
                materialType = "paper",
                currentWeightKg = 8.5,
                capacityKg = 10.0,
                department = "Cold Room",
                section = "OAH"
            ),
            Bin(
                binId = "metal_bin_01",
                materialType = "metal",
                currentWeightKg = 9.8,
                capacityKg = 10.0,
                department = "VAT",
                section = "OAH"
            )
        )
    )
    override fun getBins(): Flow<List<Bin>> = _bins.asStateFlow()

    private val _logs = MutableStateFlow(
        listOf(
            WeightLog("log_1", "paper_bin_01", 8.60, 1767225600000L, "reading", "Cold Room", "OAH", "Sian Ching"),
            WeightLog("log_2", "metal_bin_01", 4.20, 1767225600000L, "reading", "VAT", "OAH", "Fatin"),
            WeightLog("log_3", "paper_bin_01", 9.10, 1769817600000L, "reading", "Cold Room", "OAH", "Sian Ching"),
            WeightLog("log_4", "metal_bin_01", 6.50, 1769817600000L, "reading", "VAT", "OAH", "Fatin"),
            WeightLog("log_5", "paper_bin_01", 7.80, 1772409600000L, "reading", "Cold Room", "OAH", "Sian Ching"),
            WeightLog("log_6", "metal_bin_01", 8.90, 1772409600000L, "reading", "VAT", "OAH", "Fatin"),
            WeightLog("log_7", "paper_bin_01", 8.50, 1775001600000L, "reading", "Cold Room", "OAH", "Sian Ching"),
            WeightLog("log_8", "metal_bin_01", 9.80, 1775001600000L, "reading", "VAT", "OAH", "Fatin")
        )
    )
    override fun observeLogs(): Flow<List<WeightLog>> = _logs.asStateFlow()
}