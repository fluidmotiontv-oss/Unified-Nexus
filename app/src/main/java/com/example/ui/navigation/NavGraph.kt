package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.NexusViewModel
import com.example.ui.screens.AegisMonitorScreen
import com.example.ui.screens.CapitalModelerScreen
import com.example.ui.screens.ContentArchitectScreen
import com.example.ui.screens.DashboardScreen
import kotlinx.serialization.Serializable

@Serializable
sealed class Screen {
    @Serializable
    object Dashboard : Screen()
    
    @Serializable
    data class CapitalModeler(val projectId: Long) : Screen()
    
    @Serializable
    data class ContentArchitect(val projectId: Long) : Screen()
    
    @Serializable
    object AegisMonitor : Screen()
}

@Composable
fun NexusNavHost(viewModel: NexusViewModel) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = Screen.Dashboard) {
        composable<Screen.Dashboard> {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToProject = { id ->
                    viewModel.selectProject(id)
                    navController.navigate(Screen.CapitalModeler(id))
                },
                onNavigateToAegis = {
                    navController.navigate(Screen.AegisMonitor)
                }
            )
        }
        
        composable<Screen.CapitalModeler> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.CapitalModeler>()
            CapitalModelerScreen(
                projectId = args.projectId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToStudio = {
                    navController.navigate(Screen.ContentArchitect(args.projectId))
                }
            )
        }
        
        composable<Screen.ContentArchitect> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.ContentArchitect>()
            ContentArchitectScreen(
                projectId = args.projectId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToCapital = {
                    navController.navigate(Screen.CapitalModeler(args.projectId))
                }
            )
        }
        
        composable<Screen.AegisMonitor> {
            AegisMonitorScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
