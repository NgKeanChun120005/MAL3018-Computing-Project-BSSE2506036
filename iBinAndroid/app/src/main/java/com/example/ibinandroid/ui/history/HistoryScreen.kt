package com.example.ibinandroid.ui.history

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
fun HistoryScreen(viewModel: DashboardViewModel = viewModel()) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Collection History") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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