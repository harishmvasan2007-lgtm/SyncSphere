package com.syncsphere.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.syncsphere.app.ui.screens.addrecord.AddRecordScreen
import com.syncsphere.app.ui.screens.conflict.ConflictResolutionScreen
import com.syncsphere.app.ui.screens.home.HomeScreen
import com.syncsphere.app.ui.screens.recorddetail.RecordDetailScreen
import com.syncsphere.app.ui.screens.records.MyRecordsScreen
import com.syncsphere.app.ui.screens.settings.SettingsScreen
import com.syncsphere.app.ui.screens.sync.SyncActivityScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRecords = { navController.navigate(Screen.Records.route) },
                onNavigateToAddRecord = { navController.navigate(Screen.AddRecord.route) },
                onNavigateToSync = { navController.navigate(Screen.SyncActivity.route) },
                onNavigateToRecordDetail = { recordId ->
                    navController.navigate(Screen.RecordDetail.createRoute(recordId))
                }
            )
        }

        composable(Screen.Records.route) {
            MyRecordsScreen(
                onNavigateToAddRecord = { navController.navigate(Screen.AddRecord.route) },
                onNavigateToRecordDetail = { recordId ->
                    navController.navigate(Screen.RecordDetail.createRoute(recordId))
                }
            )
        }

        composable(Screen.AddRecord.route) {
            AddRecordScreen(
                onNavigateBack = { navController.popBackStack() },
                onRecordSaved = { recordId ->
                    navController.popBackStack()
                    navController.navigate(Screen.RecordDetail.createRoute(recordId))
                }
            )
        }

        composable(
            route = Screen.RecordDetail.route,
            arguments = listOf(navArgument("recordId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
            RecordDetailScreen(
                recordId = recordId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToConflictResolution = { id ->
                    navController.navigate(Screen.ConflictResolution.createRoute(id))
                }
            )
        }

        composable(
            route = Screen.ConflictResolution.route,
            arguments = listOf(navArgument("recordId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
            ConflictResolutionScreen(
                recordId = recordId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SyncActivity.route) {
            SyncActivityScreen(
                onNavigateToConflictResolution = { recordId ->
                    navController.navigate(Screen.ConflictResolution.createRoute(recordId))
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
