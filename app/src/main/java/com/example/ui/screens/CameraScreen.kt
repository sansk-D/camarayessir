package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TagFaces
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppPreferences
import com.example.model.BuiltInSticker
import com.example.model.CameraFormat
import com.example.model.CapturedPhoto
import com.example.model.ExportRatio
import com.example.model.ImportedSticker
import com.example.model.NeonFrame
import com.example.model.RetroFilter
import com.example.model.RingLightPreset
import com.example.model.TimestampColorPreset
import com.example.ui.components.BuiltInStickerArt
import com.example.ui.components.InteractiveStickersLayer
import com.example.ui.components.NeonFrameLiveOverlay
import com.example.ui.components.RetroFilterLiveOverlay
import com.example.ui.components.RingLightOverlay
import com.example.ui.components.TimestampLiveOverlay
import com.example.ui.components.Y2KWelcomeBanner
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.MutedJade
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.util.RetroImageProcessor
import com.example.util.SocialShareHelper
import com.example.viewmodel.CameraToolTab
import com.example.viewmodel.CameraUiState
import com.example.viewmodel.NeoCamViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    viewModel: NeoCamViewModel,
    uiState: CameraUiState,
    preferences: AppPreferences,
    importedStickers: List<ImportedSticker>,
    onOpenCustomize: () -> Unit,
    onOpenGallery: () -> Unit,
    onEditPhoto: (CapturedPhoto) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val stickerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importSticker(it, addToCameraImmediately = true) }
    }

    // Boost screen brightness when Front Camera + Ring Light are active
    DisposableEffect(uiState.isFrontCamera, preferences.ringLightEnabled, preferences.ringLightIntensity) {
        val window = (context as? Activity)?.window
        val previousBrightness = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        if (uiState.isFrontCamera && preferences.ringLightEnabled && window != null) {
            val lp = window.attributes
            lp.screenBrightness = (0.4f + preferences.ringLightIntensity * 0.6f).coerceIn(0.4f, 1.0f)
            window.attributes = lp
        }
        onDispose {
            if (window != null) {
                val lp = window.attributes
                lp.screenBrightness = previousBrightness
                window.attributes = lp
            }
        }
    }

    var liveTimestamp by remember { mutableStateOf(RetroImageProcessor.formatY2KTimestamp()) }
    LaunchedEffect(Unit) {
        while (true) {
            liveTimestamp = RetroImageProcessor.formatY2KTimestamp()
            delay(15_000L)
        }
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraBindError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(hasCameraPermission, uiState.isFrontCamera, previewView) {
        val currentPreview = previewView ?: return@LaunchedEffect
        if (!hasCameraPermission) return@LaunchedEffect

        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            try {
                val cameraProvider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = currentPreview.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val selector = if (uiState.isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                val fallbackSelector = when {
                    cameraProvider.hasCamera(selector) -> selector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> null
                }

                if (fallbackSelector != null) {
                    cameraProvider.unbindAll()
                    val cam = cameraProvider.bindToLifecycle(lifecycleOwner, fallbackSelector, preview, capture)
                    boundCamera = cam
                    imageCapture = capture
                    cameraBindError = null
                } else {
                    cameraBindError = "No se encontró cámara."
                }
            } catch (_: Exception) {
                cameraBindError = "No se pudo abrir la cámara."
            }
        }, ContextCompat.getMainExecutor(context))
    }

    // Apply subtle TikTok flattering focal-length zoom (reduces wide-angle selfie distortion)
    LaunchedEffect(boundCamera, uiState.tiktokBeautyZoom, uiState.isFrontCamera) {
        val cam = boundCamera ?: return@LaunchedEffect
        try {
            val zoomState = cam.cameraInfo.zoomState.value
            val minZ = zoomState?.minZoomRatio ?: 1f
            val maxZ = zoomState?.maxZoomRatio ?: 1f
            val targetZoom = if (uiState.tiktokBeautyZoom && uiState.isFrontCamera) {
                1.25f.coerceIn(minZ, maxZ)
            } else {
                1.0f.coerceIn(minZ, maxZ)
            }
            cam.cameraControl.setZoomRatio(targetZoom)
        } catch (_: Exception) {
        }
    }

    val animatedRatio by animateFloatAsState(
        targetValue = uiState.cameraFormat.aspectRatio,
        animationSpec = tween(220),
        label = "cameraFormatRatio"
    )

    // Outer Box allows the Edge-Only Ring Light to glow along the entire screen border
    Box(modifier = modifier.fillMaxSize()) {
        // Screen-edge functional Ring Light when front camera is active
        if (uiState.isFrontCamera) {
            RingLightOverlay(
                enabled = preferences.ringLightEnabled,
                color = Color(preferences.ringLightColorArgb),
                intensity = preferences.ringLightIntensity,
                flashBurstActive = uiState.flashBurstActive,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 1. Compact Header ("Bienvenido pdaniel")
            Y2KWelcomeBanner(
                welcomeName = preferences.welcomeName,
                onCustomizeClick = onOpenCustomize
            )

            // 2. Camera Viewport (supports 4:13 TikTok, 9:16, 3:4)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(animatedRatio, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF061009))
                        .border(
                            width = 1.4.dp,
                            color = if (preferences.ringLightEnabled) {
                                Color(preferences.ringLightColorArgb).copy(alpha = 0.85f)
                            } else {
                                NeonCityGreen.copy(alpha = 0.7f)
                            },
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    if (hasCameraPermission && cameraBindError == null) {
                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    previewView = this
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CameraPermissionPlaceholder(
                            errorMessage = cameraBindError,
                            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                        )
                    }

                    // Retro / TikTok Glow overlay
                    RetroFilterLiveOverlay(filter = uiState.selectedFilter)

                    // Edge-only Ring Light along viewfinder border too (especially visible in 4:13 mode)
                    RingLightOverlay(
                        enabled = preferences.ringLightEnabled,
                        color = Color(preferences.ringLightColorArgb),
                        intensity = preferences.ringLightIntensity,
                        flashBurstActive = uiState.flashBurstActive
                    )

                    // Neon Frame overlay
                    NeonFrameLiveOverlay(frame = uiState.selectedFrame)

                    // Timestamp overlay
                    TimestampLiveOverlay(
                        enabled = preferences.timestampEnabled,
                        colorArgb = preferences.timestampColorArgb,
                        timestampText = liveTimestamp
                    )

                    // Draggable Stickers
                    InteractiveStickersLayer(
                        stickers = uiState.placedStickers,
                        selectedStickerId = uiState.selectedStickerId,
                        onSelect = { viewModel.selectPlacedSticker(it) },
                        onMove = { id, x, y -> viewModel.movePlacedSticker(id, x, y) },
                        onRemove = { viewModel.removePlacedSticker(it) }
                    )

                    // Selected Sticker Quick Adjust
                    if (uiState.selectedStickerId != null) {
                        val selected = uiState.placedStickers.firstOrNull { it.instanceId == uiState.selectedStickerId }
                        if (selected != null) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xCC06140B))
                                    .border(1.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.scaleSelectedSticker(selected.scale - 0.15f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.ZoomOut, contentDescription = "Reducir", tint = ChromeSilver, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.scaleSelectedSticker(selected.scale + 0.15f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Agrandar", tint = NeonCityGreen, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.rotateSelectedSticker(18f) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Rounded.RotateRight, contentDescription = "Rotar", tint = CyberEmerald, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (uiState.isCapturing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x55020804)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonCityGreen)
                        }
                    }
                }

                // Floating Left-Side Format & TikTok Look Controls (never block center face)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Format cycle pill (4:13 -> 9:16 -> 3:4)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xCC07170D))
                            .border(1.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                            .clickable { viewModel.cycleCameraFormat() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("camera_format_button")
                    ) {
                        Text(
                            text = uiState.cameraFormat.label,
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = NeonCityGreen
                        )
                    }

                    // TikTok Flattering Glow / Zoom toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (uiState.tiktokBeautyZoom) Color(0xD910321E) else Color(0xB307150C)
                            )
                            .border(
                                1.dp,
                                if (uiState.tiktokBeautyZoom) CyberEmerald else MutedJade.copy(alpha = 0.5f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.toggleTiktokBeautyZoom() }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("tiktok_glow_toggle")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Modo TikTok",
                                tint = if (uiState.tiktokBeautyZoom) NeonCityGreen else MutedJade,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "TikTok",
                                fontFamily = ShareTechMonoFontFamily,
                                fontSize = 11.sp,
                                color = if (uiState.tiktokBeautyZoom) ChromeSilver else MutedJade
                            )
                        }
                    }
                }

                // Floating Right-Side Quick Ring Light Toggle
                IconButton(
                    onClick = { viewModel.setRingLightEnabled(!preferences.ringLightEnabled) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (preferences.ringLightEnabled) {
                                Color(preferences.ringLightColorArgb).copy(alpha = 0.25f)
                            } else {
                                Color(0xB307150C)
                            }
                        )
                        .border(
                            1.2.dp,
                            if (preferences.ringLightEnabled) Color(preferences.ringLightColorArgb) else MutedJade.copy(alpha = 0.6f),
                            CircleShape
                        )
                        .testTag("ring_light_quick_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LightMode,
                        contentDescription = stringResource(R.string.cd_ring_toggle),
                        tint = if (preferences.ringLightEnabled) Color(preferences.ringLightColorArgb) else MutedJade,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 3. Compact Quick Share Bar (only shown right after a photo is taken)
            AnimatedVisibility(
                visible = uiState.lastCapturedPhoto != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                uiState.lastCapturedPhoto?.let { latest ->
                    QuickCapturedExportBar(
                        photo = latest,
                        onEditClick = { onEditPhoto(latest) },
                        onInstagramClick = {
                            val ratio = if (uiState.cameraFormat == CameraFormat.TIKTOK_4_13) {
                                ExportRatio.STORY_9_16
                            } else ExportRatio.ORIGINAL
                            viewModel.prepareExportUri(latest.filePath, ratio) { uri ->
                                SocialShareHelper.shareToInstagram(context, uri)
                            }
                        },
                        onTikTokClick = {
                            viewModel.prepareExportUri(latest.filePath, ExportRatio.ORIGINAL) { uri ->
                                SocialShareHelper.shareToTikTok(context, uri)
                            }
                        },
                        onShareClick = {
                            viewModel.prepareExportUri(latest.filePath, ExportRatio.ORIGINAL) { uri ->
                                SocialShareHelper.shareGeneral(context, uri)
                            }
                        }
                    )
                }
            }

            // 4. Retractable Compact Tool Drawer (collapsed by default!)
            AnimatedVisibility(
                visible = uiState.activeToolTab != null,
                enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
                exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xE608180E))
                        .border(1.dp, NeonCityGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.activeToolTab?.label?.uppercase() ?: "",
                                fontFamily = ShareTechMonoFontFamily,
                                fontSize = 11.sp,
                                color = NeonCityGreen
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF132A1C))
                                    .clickable { viewModel.closeToolDrawer() }
                                    .testTag("collapse_tool_drawer_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Ocultar menú",
                                    tint = ChromeSilver,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        when (uiState.activeToolTab) {
                            CameraToolTab.RING_LIGHT -> CompactRingLightPanel(
                                enabled = preferences.ringLightEnabled,
                                colorArgb = preferences.ringLightColorArgb,
                                intensity = preferences.ringLightIntensity,
                                onToggle = { viewModel.setRingLightEnabled(it) },
                                onSelectColor = { viewModel.setRingLightColor(it) },
                                onIntensityChange = { viewModel.setRingLightIntensity(it) }
                            )

                            CameraToolTab.RETRO_FX -> CompactRetroFilterPanel(
                                selectedFilter = uiState.selectedFilter,
                                onSelectFilter = { viewModel.selectFilter(it) }
                            )

                            CameraToolTab.FRAMES -> CompactFrameAndTimePanel(
                                selectedFrame = uiState.selectedFrame,
                                timestampEnabled = preferences.timestampEnabled,
                                timestampColorArgb = preferences.timestampColorArgb,
                                onSelectFrame = { viewModel.selectFrame(it) },
                                onToggleTimestamp = { viewModel.setTimestampEnabled(it) },
                                onSelectTimestampColor = { viewModel.setTimestampColor(it) }
                            )

                            CameraToolTab.STICKERS -> CompactStickersPanel(
                                importedStickers = importedStickers,
                                hasPlacedStickers = uiState.placedStickers.isNotEmpty(),
                                onAddBuiltIn = { viewModel.addBuiltInStickerToCamera(it) },
                                onAddImported = { viewModel.addImportedStickerToCamera(it) },
                                onImportClick = {
                                    stickerPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onClearAll = { viewModel.clearCameraStickers() }
                            )

                            null -> Unit
                        }
                    }
                }
            }

            // 5. Compact Retractable Pill Strip + Practical Shutter Row
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Single compact icon bar to expand/retract each tool
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xCC07160D))
                        .border(1.dp, NeonCityGreen.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactToolButton(
                        icon = Icons.Rounded.LightMode,
                        label = "Aro",
                        selected = uiState.activeToolTab == CameraToolTab.RING_LIGHT,
                        onClick = { viewModel.toggleToolTab(CameraToolTab.RING_LIGHT) },
                        testTag = "tool_tab_ring_light"
                    )
                    CompactToolButton(
                        icon = Icons.Rounded.FilterVintage,
                        label = "FX",
                        selected = uiState.activeToolTab == CameraToolTab.RETRO_FX,
                        onClick = { viewModel.toggleToolTab(CameraToolTab.RETRO_FX) },
                        testTag = "tool_tab_retro_fx"
                    )
                    CompactToolButton(
                        icon = Icons.Rounded.CropFree,
                        label = "Marco",
                        selected = uiState.activeToolTab == CameraToolTab.FRAMES,
                        onClick = { viewModel.toggleToolTab(CameraToolTab.FRAMES) },
                        testTag = "tool_tab_frames"
                    )
                    CompactToolButton(
                        icon = Icons.Rounded.TagFaces,
                        label = "Stickers",
                        selected = uiState.activeToolTab == CameraToolTab.STICKERS,
                        onClick = { viewModel.toggleToolTab(CameraToolTab.STICKERS) },
                        testTag = "tool_tab_stickers"
                    )
                }

                // Clean Shutter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick In-App Gallery Shortcut
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC0B1F13))
                            .border(1.2.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenGallery)
                            .testTag("shutter_gallery_shortcut"),
                        contentAlignment = Alignment.Center
                    ) {
                        val latest = uiState.lastCapturedPhoto
                        if (latest != null) {
                            AsyncImage(
                                model = File(latest.filePath),
                                contentDescription = "Ir a galería",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Galería",
                                tint = NeonCityGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Shutter Button
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(NeonCityGreen, CyberEmerald)))
                            .border(3.dp, ChromeSilver, CircleShape)
                            .clickable(enabled = hasCameraPermission && !uiState.isCapturing && imageCapture != null) {
                                val capture = imageCapture ?: return@clickable
                                scope.launch {
                                    viewModel.setCapturing(true)
                                    if (uiState.isFrontCamera && preferences.ringLightEnabled) {
                                        viewModel.setFlashBurst(true)
                                        delay(180L)
                                    }
                                    capture.takePicture(
                                        cameraExecutor,
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            override fun onCaptureSuccess(image: ImageProxy) {
                                                val rotation = image.imageInfo.rotationDegrees
                                                val bmp = imageProxyToBitmap(image)
                                                image.close()
                                                if (bmp != null) {
                                                    viewModel.processAndSaveCapturedBitmap(
                                                        rawBitmap = bmp,
                                                        rotationDegrees = rotation,
                                                        isMirrored = uiState.isFrontCamera
                                                    )
                                                } else {
                                                    viewModel.setCapturing(false)
                                                    viewModel.setFlashBurst(false)
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                viewModel.setCapturing(false)
                                                viewModel.setFlashBurst(false)
                                            }
                                        }
                                    )
                                }
                            }
                            .testTag("shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.cd_shutter),
                            tint = DeepCityNight,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Flip Camera Button
                    IconButton(
                        onClick = { viewModel.toggleCameraFacing() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0B1F13))
                            .border(1.2.dp, NeonCityGreen.copy(alpha = 0.7f), CircleShape)
                            .testTag("flip_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlipCameraAndroid,
                            contentDescription = stringResource(R.string.cd_flip_camera),
                            tint = NeonCityGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactToolButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) NeonCityGreen else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) DeepCityNight else ChromeSilver,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) DeepCityNight else ChromeSilver
        )
    }
}

@Composable
private fun CameraPermissionPlaceholder(
    errorMessage: String?,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0x2239FF14))
                .border(1.8.dp, NeonCityGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = NeonCityGreen,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = errorMessage ?: stringResource(R.string.camera_permission_title),
            style = MaterialTheme.typography.titleMedium,
            color = ChromeSilver,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.camera_permission_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedJade,
            textAlign = TextAlign.Center
        )
        if (errorMessage == null) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCityGreen,
                    contentColor = DeepCityNight
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("grant_camera_permission_button")
            ) {
                Text(
                    text = stringResource(R.string.camera_permission_button),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuickCapturedExportBar(
    photo: CapturedPhoto,
    onEditClick: () -> Unit,
    onInstagramClick: () -> Unit,
    onTikTokClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xE0091D11))
            .border(1.dp, NeonCityGreen.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Guardada ✓",
            fontFamily = ShareTechMonoFontFamily,
            color = NeonCityGreen,
            fontSize = 12.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(
                onClick = onInstagramClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFFDD2A7B))
                    .testTag("quick_instagram_button")
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Instagram", tint = Color.White, modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onTikTokClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF101414))
                    .border(1.dp, Color(0xFF25F4EE), RoundedCornerShape(9.dp))
                    .testTag("quick_tiktok_button")
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = "TikTok", tint = Color(0xFF25F4EE), modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF153420))
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = NeonCityGreen, modifier = Modifier.size(17.dp))
            }
            IconButton(
                onClick = onShareClick,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF153420))
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Compartir", tint = ChromeSilver, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun CompactRingLightPanel(
    enabled: Boolean,
    colorArgb: Long,
    intensity: Float,
    onToggle: (Boolean) -> Unit,
    onSelectColor: (Long) -> Unit,
    onIntensityChange: (Float) -> Unit
) {
    val activeColor = Color(colorArgb)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepCityNight,
                    checkedTrackColor = NeonCityGreen
                ),
                modifier = Modifier.testTag("ring_light_switch")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(RingLightPreset.entries) { preset ->
                    val presetColor = Color(preset.colorArgb)
                    val isSelected = colorArgb == preset.colorArgb
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(presetColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) Color.White else Color(0x66FFFFFF),
                                shape = CircleShape
                            )
                            .clickable { onSelectColor(preset.colorArgb) }
                            .testTag("ring_color_${preset.name.lowercase()}")
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${(intensity * 100).toInt()}%",
                fontFamily = ShareTechMonoFontFamily,
                color = activeColor,
                fontSize = 12.sp,
                modifier = Modifier.width(44.dp)
            )
            Slider(
                value = intensity,
                onValueChange = onIntensityChange,
                valueRange = 0.1f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = activeColor,
                    activeTrackColor = activeColor,
                    inactiveTrackColor = Color(0xFF1A3A26)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .testTag("ring_light_intensity_slider")
            )
        }
    }
}

@Composable
private fun CompactRetroFilterPanel(
    selectedFilter: RetroFilter,
    onSelectFilter: (RetroFilter) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(RetroFilter.entries) { filter ->
            val selected = filter == selectedFilter
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) NeonCityGreen else Color(0xFF12281B))
                    .border(
                        1.dp,
                        if (selected) ChromeSilver else NeonCityGreen.copy(alpha = 0.4f),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectFilter(filter) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("filter_chip_${filter.id}")
            ) {
                Text(
                    text = filter.label,
                    fontSize = 12.sp,
                    color = if (selected) DeepCityNight else ChromeSilver,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun CompactFrameAndTimePanel(
    selectedFrame: NeonFrame,
    timestampEnabled: Boolean,
    timestampColorArgb: Long,
    onSelectFrame: (NeonFrame) -> Unit,
    onToggleTimestamp: (Boolean) -> Unit,
    onSelectTimestampColor: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(NeonFrame.entries) { frame ->
                val selected = frame == selectedFrame
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) NeonCityGreen else Color(0xFF12281B))
                        .border(1.dp, NeonCityGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { onSelectFrame(frame) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("frame_chip_${frame.id}")
                ) {
                    Text(
                        text = frame.label,
                        fontSize = 11.sp,
                        color = if (selected) DeepCityNight else ChromeSilver,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = NeonCityGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Fecha", color = ChromeSilver, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Switch(
                    checked = timestampEnabled,
                    onCheckedChange = onToggleTimestamp,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DeepCityNight,
                        checkedTrackColor = NeonCityGreen
                    ),
                    modifier = Modifier.testTag("timestamp_switch")
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TimestampColorPreset.entries.forEach { preset ->
                    val isSel = timestampColorArgb == preset.colorArgb
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(preset.colorArgb))
                            .border(
                                if (isSel) 2.dp else 1.dp,
                                if (isSel) Color.White else Color(0x55FFFFFF),
                                CircleShape
                            )
                            .clickable { onSelectTimestampColor(preset.colorArgb) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStickersPanel(
    importedStickers: List<ImportedSticker>,
    hasPlacedStickers: Boolean,
    onAddBuiltIn: (BuiltInSticker) -> Unit,
    onAddImported: (ImportedSticker) -> Unit,
    onImportClick: () -> Unit,
    onClearAll: () -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Row(
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonCityGreen)
                    .clickable(onClick = onImportClick)
                    .padding(horizontal = 10.dp)
                    .testTag("camera_import_sticker_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = DeepCityNight, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Importar", color = DeepCityNight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        if (hasPlacedStickers) {
            item {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF28141A))
                        .border(1.dp, Color(0xFFFF4D6D), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Limpiar stickers", tint = Color(0xFFFF4D6D), modifier = Modifier.size(18.dp))
                }
            }
        }

        items(importedStickers, key = { it.id }) { sticker ->
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF132A1C))
                    .border(1.dp, NeonCityGreen.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable { onAddImported(sticker) }
                    .padding(4.dp)
            ) {
                AsyncImage(
                    model = File(sticker.filePath),
                    contentDescription = "Sticker",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        items(BuiltInSticker.entries, key = { it.id }) { builtIn ->
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF112619))
                    .border(1.dp, CyberEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onAddBuiltIn(builtIn) }
                    .padding(5.dp)
            ) {
                BuiltInStickerArt(sticker = builtIn, modifier = Modifier.fillMaxSize())
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): android.graphics.Bitmap? {
    return try {
        if (image.format == ImageFormat.JPEG && image.planes.isNotEmpty()) {
            val buffer = image.planes[0].buffer
            val bytes = ByteArray(buffer.remaining())
            buffer.get(bytes)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } else {
            image.toBitmap()
        }
    } catch (_: Exception) {
        null
    }
}
