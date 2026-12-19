package com.syncsphere.app.navigation

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "SyncSphere Home")
    object Records : Screen("records", "My Records")
    object AddRecord : Screen("add_record", "Add Inspection Record")
    object RecordDetail : Screen("record_detail/{recordId}", "Record Details") {
        fun createRoute(recordId: String) = "record_detail/$recordId"
    }
    object ConflictResolution : Screen("conflict_resolution/{recordId}", "Conflict Resolution") {
        fun createRoute(recordId: String) = "conflict_resolution/$recordId"
    }
    object SyncActivity : Screen("sync_activity", "Sync Activity")
    object Settings : Screen("settings", "App Settings")
}
