package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NexusViewModel
import com.example.data.VentureMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CapitalModelerScreen(
    projectId: Long,
    viewModel: NexusViewModel,
    onBack: () -> Unit,
    onNavigateToStudio: () -> Unit
) {
    val project by viewModel.currentProject.collectAsState()
    val metrics by viewModel.currentMetrics.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CAPITAL MODELER: ${project?.name ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToStudio) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Studio", tint = MaterialTheme.colorScheme.secondary)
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
                Text(
                    "FINANCIAL TELEMETRY",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MetricCard(
                        title = "ARR",
                        value = "$${String.format("%,.0f", metrics?.arr ?: 0.0)}",
                        label = "Projected",
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "LTV/CAC",
                        value = "${String.format("%.1f", metrics?.ltv ?: 0.0)}x",
                        label = "Efficiency",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "GROWTH PROJECTION (6MO)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.height(16.dp))
                        
                        // Simple custom line chart
                        val primaryColor = MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                            val path = Path()
                            val points = listOf(0.2f, 0.3f, 0.45f, 0.6f, 0.8f, 1.0f)
                            val width = size.width
                            val height = size.height
                            
                            points.forEachIndexed { index, value ->
                                val x = index * (width / (points.size - 1))
                                val y = height - (value * height)
                                if (index == 0) path.moveTo(x, y)
                                else path.lineTo(x, y)
                            }
                            
                            drawPath(
                                path = path,
                                color = primaryColor,
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                Text(
                    "UNIT ECONOMICS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                EconomicsRow("Gross Margin", "${metrics?.grossMargin ?: 0.0}%")
                EconomicsRow("Churn Rate", "2.4%")
                EconomicsRow("Payback Period", "4.5 Mo")
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun EconomicsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}
