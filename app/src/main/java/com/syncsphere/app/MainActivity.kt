package com.syncsphere.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.syncsphere.app.data.repository.SampleDataRepository
import com.syncsphere.app.navigation.NavGraph
import com.syncsphere.app.navigation.Screen
import com.syncsphere.app.navigation.SyncSphereBottomBar
import com.syncsphere.app.ui.theme.SyncSphereTheme
import com.syncsphere.app.worker.SyncManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SampleDataRepository.initialize(applicationContext)
        SyncManager.getInstance(applicationContext).initialize()
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by SampleDataRepository.isDarkTheme.collectAsState()
            val navController = rememberNavController()

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            // Show bottom bar on primary screens only
            val showBottomBar = currentRoute in listOf(
                Screen.Home.route,
                Screen.Records.route,
                Screen.SyncActivity.route,
                Screen.Settings.route
            )

            SyncSphereTheme(darkTheme = isDarkTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            SyncSphereBottomBar(navController = navController)
                        }
                    }
                ) { innerPadding ->
                    NavGraph(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
