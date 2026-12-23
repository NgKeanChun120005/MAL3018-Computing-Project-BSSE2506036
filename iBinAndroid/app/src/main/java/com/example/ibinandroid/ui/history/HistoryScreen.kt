package com.example.ibinandroid.ui.history

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ibinandroid.ui.dashboard.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onOpenStats: () -> Unit = {},
    viewModel: DashboardViewModel = viewModel()
) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val totalPaper = logs.filter { it.binId.contains("paper") }.sumOf { it.weightKg }
    val totalMetal = logs.filter { it.binId.contains("metal") }.sumOf { it.weightKg }
    val totalAll = totalPaper + totalMetal

    fun shareReport() {
        val totalPaper = logs.filter { it.binId.contains("paper") }.sumOf { it.weightKg }
        val totalMetal = logs.filter { it.binId.contains("metal") }.sumOf { it.weightKg }
        val totalAll = totalPaper + totalMetal
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        // 1. Build CSV
        val csv = buildString {
            appendLine("Date,Bin ID,Material,Weight (kg),Department,Section,PIC")
            logs.sortedBy { it.timestamp }.forEach { log ->
                val material = if (log.binId.contains("paper")) "Paper" else "Metal"
                appendLine(
                    "${dateFmt.format(Date(log.timestamp))},${log.binId},$material," +
                            "${"%.2f".format(log.weightKg)},${log.departmentSnapshot},${log.sectionSnapshot},${log.pic}"
                )
            }
            appendLine()
            appendLine("Summary")
            appendLine("Total Paper (kg),${"%.2f".format(totalPaper)}")
            appendLine("Total Metal (kg),${"%.2f".format(totalMetal)}")
            appendLine("Total Recycled (kg),${"%.2f".format(totalAll)}")
            appendLine("Total Collections,${logs.size}")
        }

        // 2. Write to cache
        val file = java.io.File(context.cacheDir, "ibin_report_${System.currentTimeMillis()}.csv")
        file.writeText(csv)

        // 3. Get content URI
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        // 4. Build share intent
        val summary = "iBin Recycling Report\nTotal: ${"%.2f".format(totalAll)} kg (Paper ${"%.2f".format(totalPaper)} kg, Metal ${"%.2f".format(totalMetal)} kg)\nCollections: ${logs.size}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "iBin Recycling Report")
            putExtra(Intent.EXTRA_TEXT, summary)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share report"))
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reports & Logs") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selected period totals
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Selected period totals", style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Total Paper: ${"%.1f".format(totalPaper)}kg  |  Total Metal: ${"%.1f".format(totalMetal)}kg",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            // Export / Share buttons
            item {
                OutlinedButton(
                    onClick = { /* Placeholder for PDF export in Sprint 3B */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export as PDF")
                }
            }
            item {
                OutlinedButton(
                    onClick = { shareReport() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share Reports")
                }
            }

            // Statistics entry card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStats() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Statistics", style = MaterialTheme.typography.titleMedium)
                            Text("Facility manager · Weekly overview", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(">")
                    }
                }
            }

            item {
                Text("Recent collection logs", style = MaterialTheme.typography.titleMedium)
            }

            items(logs) { log ->
                val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${log.binId} — ${"%.2f".format(log.weightKg)} kg",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${log.departmentSnapshot} / ${log.sectionSnapshot}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = formatter.format(Date(log.timestamp)),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}