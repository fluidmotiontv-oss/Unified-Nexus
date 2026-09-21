package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.NexusRepository
import com.example.data.NexusViewModel
import com.example.ui.navigation.NexusNavHost
import com.example.ui.theme.UnifiedNexusTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy { NexusRepository(this) }
    private val viewModel: NexusViewModel by viewModels { NexusViewModel.Factory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnifiedNexusTheme {
                NexusNavHost(viewModel = viewModel)
            }
        }
    }
}
