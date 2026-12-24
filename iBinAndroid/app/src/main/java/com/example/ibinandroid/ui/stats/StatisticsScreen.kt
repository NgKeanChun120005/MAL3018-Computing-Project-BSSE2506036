package com.example.ibinandroid.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onBack: () -> Unit = {},
    viewModel: StatisticsViewModel = viewModel()
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statistics") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Row 1: Total Recycled + Collections
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "Total Recycled",
                    value = "${"%.2f".format(stats.totalWeightKg)} kg",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Collections",
                    value = stats.totalCollections.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Paper + Metal + Qty A4
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "Paper",
                    value = "${"%.2f".format(stats.totalPaperKg)} kg",
                    accent = Color(0xFF388E3C),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Metal",
                    value = "${"%.2f".format(stats.totalMetalKg)} kg",
                    accent = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "Qty A4 (ream)",
                    value = "${"%.2f".format(stats.totalA4Reams)}",
                    accent = Color(0xFF1976D2),
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Paper/Carton",
                    value = "${"%.2f".format(stats.totalPaperKg / 6.9)} reams",
                    modifier = Modifier.weight(1f)
                )
            }

            // Total Weight by Department Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Weight by Department (Paper/Carton)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    if (stats.byDepartment.isEmpty()) {
                        Text("No paper/carton data yet")
                    } else {
                        stats.byDepartment.forEach { d ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(d.department, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${"%.1f".format(d.weightKg)} kg · ${"%.2f".format(d.a4Reams)} reams",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            // Monthly trend card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Paper vs Metal collected", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    if (stats.monthly.isEmpty()) {
                        Text("No data yet")
                    } else {
                        val maxKg = stats.monthly.maxOf { it.paperKg + it.metalKg }.coerceAtLeast(1.0)
                        stats.monthly.forEach { m ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(m.monthLabel, modifier = Modifier.width(40.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth((m.paperKg / maxKg).toFloat().coerceIn(0.05f, 1f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF388E3C))
                                    ) {}
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth((m.metalKg / maxKg).toFloat().coerceIn(0.05f, 1f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF1976D2))
                                    ) {}
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${"%.1f".format(m.paperKg + m.metalKg)}kg",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        LegendDot(Color(0xFF388E3C), "Paper")
                        Spacer(Modifier.width(16.dp))
                        LegendDot(Color(0xFF1976D2), "Metal")
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}