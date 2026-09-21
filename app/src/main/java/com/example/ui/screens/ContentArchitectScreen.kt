package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContentAsset
import com.example.data.NexusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentArchitectScreen(
    projectId: Long,
    viewModel: NexusViewModel,
    onBack: () -> Unit,
    onNavigateToCapital: () -> Unit
) {
    val project by viewModel.currentProject.collectAsState()
    val assets by viewModel.currentAssets.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()
    val lastResponse by viewModel.aiResponse.collectAsState()

    var showPromptDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CONTENT ARCHITECT: ${project?.name ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToCapital) {
                        Icon(Icons.Default.TrendingUp, contentDescription = "Capital", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPromptDialog = true },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                text = { Text("ARCHITECT CONTENT") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White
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
                    "SOVEREIGN ASSETS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            if (assets.isEmpty()) {
                item {
                    EmptyAssetState()
                }
            } else {
                items(assets) { asset ->
                    AssetCard(asset = asset)
                    Spacer(Modifier.height(16.dp))
                }
            }
            
            item { Spacer(Modifier.height(80.dp)) }
        }

        if (showPromptDialog) {
            ArchitectDialog(
                isLoading = isLoading,
                onDismiss = { showPromptDialog = false },
                onGenerate = { type, prompt ->
                    val fullPrompt = "You are a Digital Content Producer and Copywriter. " +
                            "Generate $type for a project named '${project?.name}' described as: '${project?.description}'. " +
                            "Additional context: $prompt. " +
                            "Style: Authoritative, innovative, and engaging. Use Markdown."
                    viewModel.generateAsset(projectId, type, fullPrompt)
                    showPromptDialog = false
                }
            )
        }
    }
}

@Composable
fun EmptyAssetState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(16.dp))
            Text("No assets deployed yet. Invoke the Content Architect to generate scripts, copy, or packaging.")
        }
    }
}

@Composable
fun AssetCard(asset: ContentAsset) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(asset.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Text(java.text.SimpleDateFormat("MMM dd, HH:mm").format(java.util.Date(asset.createdAt)), style = MaterialTheme.typography.labelSmall)
            }
            Text(asset.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(asset.content, style = MaterialTheme.typography.bodyMedium, maxLines = 10)
        }
    }
}

@Composable
fun ArchitectDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onGenerate: (String, String) -> Unit
) {
    var type by remember { mutableStateOf("Storefront Copy") }
    var prompt by remember { mutableStateOf("") }
    val types = listOf("Storefront Copy", "Media Script", "E-Book Packaging")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invoke Content Architect") },
        text = {
            Column {
                Text("Select Deliverable Type", style = MaterialTheme.typography.labelMedium)
                types.forEach { t ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { type = t }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = type == t, onClick = { type = t })
                        Text(t, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Additional Context/Brief") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(type, prompt) },
                enabled = !isLoading && prompt.isNotBlank()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                else Text("Generate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
