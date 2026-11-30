package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.screens.InteractiveDesktopScreen
import com.example.ui.screens.WallpaperDetailDialog
import com.example.ui.screens.WallpaperGalleryScreen
import com.example.ui.screens.WindowsExportScreen
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.FrostCyan
import com.example.ui.theme.MidnightObsidian
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                JonliFonApp()
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(AppTab.GALLERY, "Fonlar (300)", Icons.Rounded.Wallpaper, Icons.Outlined.Wallpaper),
    NavItem(AppTab.DESKTOP, "Jonli Ekran", Icons.Rounded.DesktopWindows, Icons.Outlined.DesktopWindows),
    NavItem(AppTab.WINDOWS_EXE, "Win7 .EXE", Icons.Rounded.Computer, Icons.Outlined.Computer)
)

@Composable
fun JonliFonApp(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (state.currentTab != AppTab.GALLERY && state.previewWallpaper == null) {
        BackHandler {
            viewModel.selectTab(AppTab.GALLERY)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MidnightObsidian,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = DeepSapphire,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = state.currentTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = FrostCyan,
                                        selectedTextColor = FrostCyan,
                                        indicatorColor = FrostCyan.copy(alpha = 0.16f),
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8)
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = DeepSapphire) {
                            navItems.forEach { item ->
                                val selected = state.currentTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = FrostCyan,
                                        selectedTextColor = FrostCyan,
                                        indicatorColor = FrostCyan.copy(alpha = 0.16f),
                                        unselectedIconColor = Color(0xFF94A3B8),
                                        unselectedTextColor = Color(0xFF94A3B8)
                                    ),
                                    modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (state.currentTab) {
                            AppTab.GALLERY -> WallpaperGalleryScreen(
                                state = state,
                                onSelectFilter = viewModel::selectFilter,
                                onSearchChange = viewModel::updateSearchQuery,
                                onWallpaperClick = viewModel::openPreview,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenActiveDesktop = { viewModel.selectTab(AppTab.DESKTOP) }
                            )
                            AppTab.DESKTOP -> InteractiveDesktopScreen(
                                state = state,
                                onSelectClickEffect = viewModel::setClickEffect,
                                onChangeSnowIntensity = viewModel::setSnowIntensity,
                                onChangeSnowSpeed = viewModel::setSnowSpeed,
                                onApplyStatic = viewModel::applyAsStaticWallpaper,
                                onApplyLive = viewModel::applyAsLiveWallpaper,
                                onRestoreDefaults = viewModel::restoreAllToDefault,
                                onUninstallApp = viewModel::uninstallAppCompletely
                            )
                            AppTab.WINDOWS_EXE -> WindowsExportScreen()
                        }
                    }
                }
            }
        }

        state.previewWallpaper?.let { previewItem ->
            WallpaperDetailDialog(
                item = previewItem,
                clickEffect = state.settings.clickEffect,
                snowIntensity = state.settings.snowIntensity,
                snowSpeed = state.settings.snowSpeed,
                isFavorite = previewItem.id in state.settings.favoriteIds,
                isApplying = state.isApplyingWallpaper,
                onDismiss = viewModel::closePreview,
                onToggleFavorite = { viewModel.toggleFavorite(previewItem.id) },
                onOpenInSimulator = { viewModel.activateInDesktopSimulator(previewItem) },
                onApplyStatic = { viewModel.applyAsStaticWallpaper(previewItem) },
                onApplyLive = { viewModel.applyAsLiveWallpaper(previewItem) }
            )
        }
    }
}
