package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.Y2KBackgroundLayer
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.PhotoEditorScreen
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.MutedJade
import com.example.ui.theme.NeoCamTheme
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.viewmodel.NeoCamViewModel

private const val ROUTE_CAMERA = "camera"
private const val ROUTE_GALLERY = "gallery"
private const val ROUTE_CUSTOMIZE = "customize"
private const val ROUTE_EDITOR = "editor/{photoId}"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeoCamTheme {
                NeoCamApp()
            }
        }
    }
}

@Composable
fun NeoCamApp(
    viewModel: NeoCamViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val cameraState by viewModel.cameraState.collectAsStateWithLifecycle()
    val galleryPhotos by viewModel.galleryPhotos.collectAsStateWithLifecycle()
    val importedStickers by viewModel.importedStickers.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(cameraState.statusMessage) {
        val msg = cameraState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val navTabs = remember {
        listOf(
            NavTab(
                route = ROUTE_CAMERA,
                labelRes = R.string.nav_camera,
                selectedIcon = Icons.Rounded.CameraAlt,
                unselectedIcon = Icons.Outlined.CameraAlt,
                testTag = "nav_tab_camera"
            ),
            NavTab(
                route = ROUTE_GALLERY,
                labelRes = R.string.nav_gallery,
                selectedIcon = Icons.Rounded.Collections,
                unselectedIcon = Icons.Outlined.Collections,
                testTag = "nav_tab_gallery"
            ),
            NavTab(
                route = ROUTE_CUSTOMIZE,
                labelRes = R.string.nav_customize,
                selectedIcon = Icons.Rounded.Palette,
                unselectedIcon = Icons.Outlined.Palette,
                testTag = "nav_tab_customize"
            )
        )
    }

    val showBottomBar = currentRoute in setOf(ROUTE_CAMERA, ROUTE_GALLERY, ROUTE_CUSTOMIZE)

    Box(modifier = Modifier.fillMaxSize()) {
        // Customizable Y2K Neon City Background behind the entire app
        Y2KBackgroundLayer(preferences = preferences)

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Color(0xEE0A2213),
                        contentColor = NeonCityGreen,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(1.dp, NeonCityGreen, RoundedCornerShape(12.dp))
                    )
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = Color(0xE6050F09),
                        contentColor = ChromeSilver,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != tab.route) {
                                        navController.navigate(tab.route) {
                                            popUpTo(ROUTE_CAMERA) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        fontFamily = ShareTechMonoFontFamily,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = DeepCityNight,
                                    selectedTextColor = NeonCityGreen,
                                    indicatorColor = NeonCityGreen,
                                    unselectedIconColor = MutedJade,
                                    unselectedTextColor = MutedJade
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_CAMERA,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(ROUTE_CAMERA) {
                    CameraScreen(
                        viewModel = viewModel,
                        uiState = cameraState,
                        preferences = preferences,
                        importedStickers = importedStickers,
                        onOpenCustomize = {
                            navController.navigate(ROUTE_CUSTOMIZE) {
                                popUpTo(ROUTE_CAMERA) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenGallery = {
                            navController.navigate(ROUTE_GALLERY) {
                                popUpTo(ROUTE_CAMERA) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onEditPhoto = { photo ->
                            navController.navigate("editor/${photo.id}")
                        }
                    )
                }

                composable(ROUTE_GALLERY) {
                    GalleryScreen(
                        viewModel = viewModel,
                        photos = galleryPhotos,
                        preferences = preferences,
                        onOpenCamera = {
                            navController.navigate(ROUTE_CAMERA) {
                                popUpTo(ROUTE_CAMERA) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenCustomize = {
                            navController.navigate(ROUTE_CUSTOMIZE) {
                                popUpTo(ROUTE_CAMERA) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onPhotoClick = { photo ->
                            navController.navigate("editor/${photo.id}")
                        }
                    )
                }

                composable(ROUTE_CUSTOMIZE) {
                    CustomizeScreen(
                        viewModel = viewModel,
                        preferences = preferences,
                        importedStickers = importedStickers
                    )
                }

                composable(
                    route = ROUTE_EDITOR,
                    arguments = listOf(navArgument("photoId") { type = NavType.StringType })
                ) { entry ->
                    val photoId = entry.arguments?.getString("photoId")
                    val targetPhoto = galleryPhotos.firstOrNull { it.id == photoId }
                        ?: cameraState.lastCapturedPhoto?.takeIf { it.id == photoId }

                    if (targetPhoto != null) {
                        PhotoEditorScreen(
                            viewModel = viewModel,
                            photo = targetPhoto,
                            preferences = preferences,
                            importedStickers = importedStickers,
                            isExporting = cameraState.isExporting,
                            onBack = { navController.popBackStack() }
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
