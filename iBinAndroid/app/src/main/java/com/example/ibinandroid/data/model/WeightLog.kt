package com.example.ibinandroid.data.model

data class WeightLog(
    val logId: String,
    val binId: String,
    val weightKg: Double,
    val timestamp: Long,
    val eventType: String = "reading",
    val departmentSnapshot: String = "",
    val sectionSnapshot: String = "",
    val pic: String = ""
)