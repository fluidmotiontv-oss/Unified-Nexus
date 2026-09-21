package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NexusViewModel
import com.example.data.SecurityLog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AegisMonitorScreen(
    viewModel: NexusViewModel,
    onBack: () -> Unit
) {
    val logs by viewModel.securityLogs.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AEGIS DEFENSE MONITOR") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            item {
                DefenseHeader()
                Spacer(Modifier.height(24.dp))
            }

            item {
                Text(
                    "REAL-TIME SECURITY TELEMETRY",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            if (logs.isEmpty()) {
                item {
                    Text("No security events recorded. Shield integrity at 100%.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(logs) { log ->
                    LogItem(log = log)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.1f))
                }
            }
        }
    }
}

@Composable
fun DefenseHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(16.dp))
            Column {
                Text("AEGIS PROTOCOL: ACTIVE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                Text("Zero-Latency Prompt Filtering & Session Sandbox verified.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun LogItem(log: SecurityLog) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val color = when (log.severity) {
            "Critical" -> MaterialTheme.colorScheme.error
            "High" -> Color(0xFFFFA000)
            "Medium" -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.primary
        }
        
        Box(modifier = Modifier.size(8.dp).background(color, MaterialTheme.shapes.small))
        Spacer(Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(log.eventType, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(java.text.SimpleDateFormat("HH:mm:ss").format(java.util.Date(log.timestamp)), style = MaterialTheme.typography.labelSmall)
            }
            Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        }
    }
}
