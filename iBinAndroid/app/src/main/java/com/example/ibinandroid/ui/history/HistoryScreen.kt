package com.example.ibinandroid.ui.history

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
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
import java.io.File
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

    val paperLogs = logs.filter { it.binId.contains("paper") }
    val totalPaper = paperLogs.sumOf { it.weightKg }
    val totalMetal = logs.filter { it.binId.contains("metal") }.sumOf { it.weightKg }
    val totalA4 = totalPaper / 6.9

    fun exportPdf() {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply { textSize = 20f }
        val bodyPaint = Paint().apply { textSize = 13f }

        var y = 40f
        canvas.drawText("iBin Recycling Report", 40f, y, titlePaint); y += 30f
        canvas.drawText(
            "Generated: ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())}",
            40f, y, bodyPaint
        ); y += 24f
        canvas.drawText(
            "Total Paper/Carton: ${"%.2f".format(totalPaper)} kg (${"%.2f".format(totalA4)} A4 reams)",
            40f, y, bodyPaint
        ); y += 20f
        canvas.drawText("Total Metal: ${"%.2f".format(totalMetal)} kg", 40f, y, bodyPaint); y += 20f
        canvas.drawText("Total Collections: ${logs.size}", 40f, y, bodyPaint); y += 30f
        canvas.drawText("Department | Weight (kg) | Qty A4 (ream)", 40f, y, bodyPaint); y += 20f

        paperLogs.groupBy { it.departmentSnapshot }.forEach { (dept, items) ->
            val w = items.sumOf { it.weightKg }
            val reams = w / 6.9
            canvas.drawText(
                "$dept | ${"%.2f".format(w)} kg | ${"%.2f".format(reams)} reams",
                40f, y, bodyPaint
            )
            y += 18f
        }

        pdf.finishPage(page)
        val reportDir = context.getExternalFilesDir(null) ?: context.filesDir
        val file = File(reportDir, "ibin_report_${System.currentTimeMillis()}.pdf")
        file.outputStream().use { pdf.writeTo(it) }
        pdf.close()

        Toast.makeText(context, "PDF saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }

    fun onShareClicked() {
        // Delayed until clear confirmations to Facebook / HQ workflow
        Toast.makeText(context, "Share Report", Toast.LENGTH_SHORT).show()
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

            item {
                OutlinedButton(
                    onClick = { exportPdf() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Export as PDF")
                }
            }

            item {
                OutlinedButton(
                    onClick = { onShareClicked() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Share Reports")
                }
            }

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