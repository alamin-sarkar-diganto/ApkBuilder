package com.dev.alamin.tgdrive.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dev.alamin.tgdrive.app.data.telegram.AuthState
import com.dev.alamin.tgdrive.app.ui.TgDriveViewModel
import com.dev.alamin.tgdrive.app.ui.screens.FileDetailScreen
import com.dev.alamin.tgdrive.app.ui.screens.FilesScreen
import com.dev.alamin.tgdrive.app.ui.screens.HomeScreen
import com.dev.alamin.tgdrive.app.ui.screens.LoginScreen
import com.dev.alamin.tgdrive.app.ui.screens.SettingsScreen
import com.dev.alamin.tgdrive.app.ui.screens.TrashScreen
import com.dev.alamin.tgdrive.app.ui.screens.UploadScreen
import com.dev.alamin.tgdrive.app.ui.theme.TgDriveTheme

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val TABS = listOf(
    BottomTab("home", "Home", Icons.Filled.Home),
    BottomTab("files", "Files", Icons.Filled.Folder),
    BottomTab("upload", "Upload", Icons.Filled.CloudUpload),
    BottomTab("trash", "Trash", Icons.Filled.Delete),
    BottomTab("settings", "Settings", Icons.Filled.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TgDriveTheme {
                TgDriveApp()
            }
        }
    }
}

@Composable
fun TgDriveApp() {
    val viewModel: TgDriveViewModel = viewModel()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val authState by viewModel.authState.collectAsState()
    val message by viewModel.message.collectAsState()
    val hasKeys by viewModel.apiId.collectAsState()
    val apiHash by viewModel.apiHash.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startTelegram()
    }

    // When login completes, create the category channels once.
    LaunchedEffect(authState) {
        if (authState == AuthState.Ready) viewModel.setupChannelsIfNeeded()
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null && !text.startsWith("LINK::")) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    val loggedIn = authState == AuthState.Ready
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (loggedIn) {
                NavigationBar {
                    for (tab in TABS) {
                        NavigationBarItem(
                            selected = currentRoute == tab.route ||
                                (tab.route == "files" &&
                                    currentRoute?.startsWith("files") == true) ||
                                (tab.route == "files" &&
                                    currentRoute?.startsWith("detail") == true),
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (!loggedIn) {
            val loginState = if (hasKeys.isEmpty() || apiHash.isEmpty()) {
                AuthState.NeedApiKeys
            } else {
                authState
            }
            LoginScreen(
                viewModel = viewModel,
                authState = loginState
            )
            return@Scaffold
        }

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenCategory = { category ->
                        navController.navigate("files/$category")
                    },
                    onOpenFile = { id -> navController.navigate("detail/$id") },
                    onUpload = { navController.navigate("upload") }
                )
            }
            composable(
                route = "files/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { entry ->
                FilesScreen(
                    viewModel = viewModel,
                    initialCategory = entry.arguments?.getString("category") ?: "All",
                    onOpenFile = { id -> navController.navigate("detail/$id") }
                )
            }
            composable("files") {
                FilesScreen(
                    viewModel = viewModel,
                    initialCategory = "All",
                    onOpenFile = { id -> navController.navigate("detail/$id") }
                )
            }
            composable("upload") {
                UploadScreen(viewModel = viewModel)
            }
            composable("trash") {
                TrashScreen(viewModel = viewModel)
            }
            composable("settings") {
                SettingsScreen(viewModel = viewModel)
            }
            composable(
                route = "detail/{fileId}",
                arguments = listOf(navArgument("fileId") { type = NavType.LongType })
            ) { entry ->
                FileDetailScreen(
                    viewModel = viewModel,
                    fileId = entry.arguments?.getLong("fileId") ?: -1L,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
