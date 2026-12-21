package com.example.ibinandroid.data.model

data class Bin(
    val binId: String,
    val materialType: String,
    val currentWeightKg: Double,
    val capacityKg: Double = 10.0,
    val status: String = "ok",
    val department: String = "",
    val section: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val percentFull: Int
        get() = ((currentWeightKg / capacityKg) * 100).toInt().coerceIn(0, 100)

    val isFull: Boolean
        get() = currentWeightKg >= capacityKg * 0.9
}