package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth.signOutFromGoogle
import com.example.data.model.IcCategory
import com.example.ui.navigation.NavRoutes
import com.example.ui.screens.AnalysisHistoryScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompatibilityScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DatasheetLibraryScreen
import com.example.ui.screens.IcDatabaseScreen
import com.example.ui.screens.PreloaderAnalyzerScreen
import com.example.ui.screens.UpgradeFinderScreen
import com.example.ui.theme.MobileIcMasterTheme
import com.example.ui.viewmodel.MobileIcMasterViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparentDark = SystemBarStyle.dark(Color.Transparent.toArgb())
        enableEdgeToEdge(
            statusBarStyle = transparentDark,
            navigationBarStyle = transparentDark
        )
        setContent {
            MobileIcMasterTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as MobileIcMasterApp
    val isOnline by app.networkMonitor.isOnline.collectAsStateWithLifecycle()

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isOnline = isOnline,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        // Key composition and ViewModel by authenticated UID to isolate accounts cleanly.
        key(user.uid) {
            AuthenticatedAppHost(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedAppHost(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MobileIcMasterViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as MobileIcMasterApp
                MobileIcMasterViewModel(
                    hardwareRepository = app.hardwareRepository,
                    cloudSyncRepository = app.cloudSyncRepository,
                    networkMonitor = app.networkMonitor,
                    metadataInspector = app.metadataInspector,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { hostPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = hostPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = NavRoutes.ROUTE_DASHBOARD
            ) {
                composable(NavRoutes.ROUTE_DASHBOARD) {
                    DashboardScreen(
                        viewModel = viewModel,
                        userEmail = userEmail,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        },
                        onSignOut = {
                            signOutFromGoogle(
                                credentialManager = credentialManager,
                                scope = scope
                            )
                        }
                    )
                }

                composable(NavRoutes.ROUTE_PRELOADER) {
                    PreloaderAnalyzerScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToHistory = {
                            navController.navigate(NavRoutes.ROUTE_HISTORY) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(NavRoutes.ROUTE_EMMC) {
                    CompatibilityScreen(
                        category = IcCategory.EMMC,
                        title = "eMMC Compatibility",
                        subtitle = "BGA221 / BGA153 · EVIDENCE MATRIX",
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_UFS) {
                    CompatibilityScreen(
                        category = IcCategory.UFS,
                        title = "UFS Compatibility",
                        subtitle = "UFS 2.1 – 4.0 · RAILS & LUN MATRIX",
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_RAM) {
                    CompatibilityScreen(
                        category = IcCategory.RAM,
                        title = "RAM Compatibility",
                        subtitle = "LPDDR4X / LPDDR5 · VDDQ & RANK",
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_UPGRADE) {
                    UpgradeFinderScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_DATABASE) {
                    IcDatabaseScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_DATASHEETS) {
                    DatasheetLibraryScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(NavRoutes.ROUTE_HISTORY) {
                    AnalysisHistoryScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenAnalyzer = {
                            navController.navigate(NavRoutes.ROUTE_PRELOADER) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}
