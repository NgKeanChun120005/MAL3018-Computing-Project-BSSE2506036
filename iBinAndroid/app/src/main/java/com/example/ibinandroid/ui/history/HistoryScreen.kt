package com.example.ibinandroid.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
            // Statistics entry card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStats() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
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