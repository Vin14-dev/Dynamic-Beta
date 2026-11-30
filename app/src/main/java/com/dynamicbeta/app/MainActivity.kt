package com.dynamicbeta.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dynamicbeta.app.core.animation.IslandAnimationSpecs
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.DynamicBetaTheme
import com.dynamicbeta.app.core.theme.SurfaceBase
import com.dynamicbeta.app.presentation.MainViewModel
import com.dynamicbeta.app.presentation.about.AboutScreen
import com.dynamicbeta.app.presentation.appearance.AppearanceScreen
import com.dynamicbeta.app.presentation.features.FeaturesScreen
import com.dynamicbeta.app.presentation.home.HomeScreen
import com.dynamicbeta.app.presentation.settings.SettingsScreen
import com.dynamicbeta.app.presentation.splash.OpeningAnimationOverlay
import com.dynamicbeta.app.presentation.splash.SplashViewModel
import com.dynamicbeta.app.presentation.update.UpdateScreen
import com.dynamicbeta.app.presentation.update.UpdateViewModel
import kotlinx.coroutines.launch

private const val ROUTE_UPDATE = "update"
private const val ROUTE_ABOUT = "about"

private enum class DashboardTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home),
    FEATURES("features", "Fitur", Icons.Rounded.Widgets),
    APPEARANCE("appearance", "Tampilan", Icons.Rounded.Palette),
    SETTINGS("settings", "Pengaturan", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val updateViewModel: UpdateViewModel by viewModels()
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DynamicBetaAppRoot(
                viewModel = viewModel,
                updateViewModel = updateViewModel,
                splashViewModel = splashViewModel
            )
        }
    }
}

@Composable
private fun DynamicBetaAppRoot(
    viewModel: MainViewModel,
    updateViewModel: UpdateViewModel,
    splashViewModel: SplashViewModel
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val updateUiState by updateViewModel.uiState.collectAsState()
    val showOpening by splashViewModel.showOpening.collectAsState()

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: DashboardTab.HOME.route
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()

    val showFeedback: (String) -> Unit = { msg ->
        snackbarScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        updateViewModel.checkOnAppStart()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val bluetoothPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { viewModel.refreshSystemState() }

    val activityPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { viewModel.refreshSystemState() }

    val navigateTab: (DashboardTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openUpdateScreen: () -> Unit = {
        navController.navigate(ROUTE_UPDATE) {
            launchSingleTop = true
        }
    }

    val openAboutScreen: () -> Unit = {
        navController.navigate(ROUTE_ABOUT) {
            launchSingleTop = true
        }
    }

    val reducedMotion = IslandAnimationSpecs.isReducedEffects(context, settings)
    val availableVersion = updateUiState.availableRelease?.tagVersion
    val showBottomBar = currentRoute != ROUTE_UPDATE && currentRoute != ROUTE_ABOUT

    DynamicBetaTheme(darkTheme = settings.darkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            containerColor = if (settings.darkTheme) SurfaceBase else MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            DashboardTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentBlue,
                                        selectedTextColor = AccentBlue,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = AccentBlue.copy(alpha = 0.14f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    NavHost(navController = navController, startDestination = DashboardTab.HOME.route) {
                        composable(DashboardTab.HOME.route) {
                            HomeScreen(
                                viewModel = viewModel,
                                availableUpdateVersion = availableVersion,
                                onOpenUpdate = openUpdateScreen,
                                onOpenAbout = openAboutScreen,
                                onNavigateTab = { idx ->
                                    DashboardTab.entries.getOrNull(idx)?.let { navigateTab(it) }
                                }
                            )
                        }
                        composable(DashboardTab.FEATURES.route) {
                            FeaturesScreen(viewModel = viewModel)
                        }
                        composable(DashboardTab.APPEARANCE.route) {
                            AppearanceScreen(viewModel = viewModel, onFeedback = showFeedback)
                        }
                        composable(DashboardTab.SETTINGS.route) {
                            SettingsScreen(
                                viewModel = viewModel,
                                availableUpdateVersion = availableVersion,
                                onOpenUpdate = openUpdateScreen,
                                onOpenAbout = openAboutScreen,
                                onFeedback = showFeedback,
                                onRequestBluetooth = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        bluetoothPermLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                    }
                                },
                                onRequestActivityRecognition = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                    }
                                }
                            )
                        }
                        composable(ROUTE_UPDATE) {
                            UpdateScreen(
                                viewModel = updateViewModel,
                                onBack = { navController.popBackStack() },
                                onFeedback = showFeedback
                            )
                        }
                        composable(ROUTE_ABOUT) {
                            AboutScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }

            OpeningAnimationOverlay(
                visible = showOpening,
                reducedMotion = reducedMotion,
                onAnimationComplete = { splashViewModel.markOpeningFinished() }
            )
        }
    }
}