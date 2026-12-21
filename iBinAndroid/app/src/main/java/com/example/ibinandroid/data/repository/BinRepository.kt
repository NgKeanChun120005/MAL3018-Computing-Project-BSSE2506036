package com.example.ibinandroid.data.repository

import com.example.ibinandroid.data.model.Bin
import com.example.ibinandroid.data.model.WeightLog
import kotlinx.coroutines.flow.Flow

interface BinRepository {
    fun getBins(): Flow<List<Bin>>
    fun observeLogs(): Flow<List<WeightLog>>
}
