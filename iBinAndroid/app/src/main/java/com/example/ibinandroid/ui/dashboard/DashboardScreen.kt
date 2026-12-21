package com.example.ibinandroid.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ibinandroid.data.model.Bin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    val bins by viewModel.bins.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("iBin Dashboard") }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(bins) { bin ->
                BinCard(bin)
            }
        }
    }
}

@Composable
fun BinCard(bin: Bin) {
    val statusColor = when {
        bin.percentFull >= 90 -> Color(0xFFD32F2F) // red
        bin.percentFull >= 70 -> Color(0xFFFBC02D) // yellow
        else -> Color(0xFF388E3C)                  // green
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.12f)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${bin.materialType.replaceFirstChar { it.uppercase() }} Bin",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(4.dp))
            Text("${bin.department} / ${bin.section}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${"%.2f".format(bin.currentWeightKg)} kg / ${bin.capacityKg} kg",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (bin.currentWeightKg / bin.capacityKg).toFloat() },
                modifier = Modifier.fillMaxWidth(),
                color = statusColor,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (bin.isFull) "Needs emptying (${bin.percentFull}%)" else "${bin.percentFull}% full",
                color = statusColor,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}