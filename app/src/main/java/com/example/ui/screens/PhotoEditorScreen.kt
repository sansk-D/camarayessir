package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppPreferences
import com.example.model.BuiltInSticker
import com.example.model.CapturedPhoto
import com.example.model.ExportRatio
import com.example.model.ImportedSticker
import com.example.model.NeonFrame
import com.example.model.PlacedSticker
import com.example.model.RetroFilter
import com.example.model.TimestampColorPreset
import com.example.ui.components.BuiltInStickerArt
import com.example.ui.components.DirectSocialShareButtons
import com.example.ui.components.InteractiveStickersLayer
import com.example.ui.components.NeonFrameLiveOverlay
import com.example.ui.components.RetroFilterLiveOverlay
import com.example.ui.components.TimestampLiveOverlay
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.ErrorNeonRed
import com.example.ui.theme.MutedJade
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.util.RetroImageProcessor
import com.example.util.SocialShareHelper
import com.example.viewmodel.NeoCamViewModel
import java.io.File
import java.util.UUID

private enum class EditorTab(val label: String) {
    EXPORT("Compartir"),
    RETRO_FX("FX"),
    FRAMES("Marco / Fecha"),
    STICKERS("Stickers")
}

@Composable
fun PhotoEditorScreen(
    viewModel: NeoCamViewModel,
    photo: CapturedPhoto,
    preferences: AppPreferences,
    importedStickers: List<ImportedSticker>,
    isExporting: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    BackHandler(onBack = onBack)

    var selectedFilter by remember(photo.id) { mutableStateOf(RetroFilter.NONE) }
    var selectedFrame by remember(photo.id) { mutableStateOf(NeonFrame.NONE) }
    var timestampEnabled by remember(photo.id) { mutableStateOf(false) }
    var timestampColorArgb by remember(photo.id) { mutableStateOf(preferences.timestampColorArgb) }
    var placedStickers by remember(photo.id) { mutableStateOf<List<PlacedSticker>>(emptyList()) }
    var selectedStickerId by remember(photo.id) { mutableStateOf<String?>(null) }
    var selectedRatio by remember(photo.id) { mutableStateOf(ExportRatio.ORIGINAL) }
    var activeTab by remember(photo.id) { mutableStateOf(EditorTab.EXPORT) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val stickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            viewModel.importSticker(it, addToCameraImmediately = false)
        }
    }

    val liveTimestamp = remember(photo.timestampMillis) {
        RetroImageProcessor.formatY2KTimestamp(photo.timestampMillis)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xCC0A1D11))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver a la galería",
                        tint = NeonCityGreen
                    )
                }
                Text(
                    text = "Editar foto",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChromeSilver
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("editor_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_photo),
                        tint = ErrorNeonRed
                    )
                }

                Button(
                    onClick = {
                        viewModel.saveEditedPhoto(
                            sourceFilePath = photo.filePath,
                            filter = selectedFilter,
                            frame = selectedFrame,
                            timestampEnabled = timestampEnabled,
                            timestampColorArgb = timestampColorArgb,
                            stickers = placedStickers
                        )
                    },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCityGreen,
                        contentColor = DeepCityNight
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("editor_save_gallery_button")
                ) {
                    Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Photo Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF050D07))
                .border(1.4.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = File(photo.filePath),
                contentDescription = "Foto en edición",
                contentScale = ContentScale.Fit,
                colorFilter = if (selectedFilter != RetroFilter.NONE) {
                    ColorFilter.colorMatrix(ColorMatrix(RetroImageProcessor.getFilterColorMatrix(selectedFilter)))
                } else null,
                modifier = Modifier.fillMaxSize()
            )

            RetroFilterLiveOverlay(filter = selectedFilter)
            NeonFrameLiveOverlay(frame = selectedFrame)
            TimestampLiveOverlay(
                enabled = timestampEnabled,
                colorArgb = timestampColorArgb,
                timestampText = liveTimestamp
            )

            InteractiveStickersLayer(
                stickers = placedStickers,
                selectedStickerId = selectedStickerId,
                onSelect = { selectedStickerId = it },
                onMove = { id, x, y ->
                    placedStickers = placedStickers.map {
                        if (it.instanceId == id) it.copy(xNorm = x.coerceIn(0.08f, 0.92f), yNorm = y.coerceIn(0.08f, 0.92f)) else it
                    }
                },
                onRemove = { id ->
                    placedStickers = placedStickers.filterNot { it.instanceId == id }
                    if (selectedStickerId == id) selectedStickerId = null
                }
            )

            if (selectedStickerId != null) {
                val selected = placedStickers.firstOrNull { it.instanceId == selectedStickerId }
                if (selected != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC06140B))
                            .border(1.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                placedStickers = placedStickers.map {
                                    if (it.instanceId == selected.instanceId) {
                                        it.copy(scale = (it.scale - 0.15f).coerceIn(0.45f, 2.2f))
                                    } else it
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Reducir sticker", tint = ChromeSilver)
                        }
                        IconButton(
                            onClick = {
                                placedStickers = placedStickers.map {
                                    if (it.instanceId == selected.instanceId) {
                                        it.copy(scale = (it.scale + 0.15f).coerceIn(0.45f, 2.2f))
                                    } else it
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Agrandar sticker", tint = NeonCityGreen)
                        }
                        IconButton(
                            onClick = {
                                placedStickers = placedStickers.map {
                                    if (it.instanceId == selected.instanceId) {
                                        it.copy(rotationDeg = (it.rotationDeg + 18f) % 360f)
                                    } else it
                                }
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = "Rotar sticker", tint = CyberEmerald)
                        }
                    }
                }
            }

            if (isExporting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x77020804)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonCityGreen)
                }
            }
        }

        // Bottom Editor Deck
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xD9091A10))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EditorTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        label = {
                            Text(
                                text = tab.label,
                                fontFamily = ShareTechMonoFontFamily,
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCityGreen,
                            selectedLabelColor = DeepCityNight,
                            containerColor = Color(0xFF11291B),
                            labelColor = ChromeSilver
                        )
                    )
                }
            }

            when (activeTab) {
                EditorTab.EXPORT -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ExportRatio.entries) { ratio ->
                                val selected = ratio == selectedRatio
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) NeonCityGreen else Color(0xFF132A1C))
                                        .border(
                                            1.dp,
                                            if (selected) ChromeSilver else NeonCityGreen.copy(alpha = 0.4f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedRatio = ratio }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("export_ratio_${ratio.name.lowercase()}")
                                ) {
                                    Text(
                                        text = ratio.label,
                                        fontFamily = ShareTechMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) DeepCityNight else ChromeSilver
                                    )
                                }
                            }
                        }

                        DirectSocialShareButtons(
                            enabled = !isExporting,
                            onInstagramClick = {
                                viewModel.prepareEditedExportUri(
                                    sourceFilePath = photo.filePath,
                                    filter = selectedFilter,
                                    frame = selectedFrame,
                                    timestampEnabled = timestampEnabled,
                                    timestampColorArgb = timestampColorArgb,
                                    stickers = placedStickers,
                                    ratio = selectedRatio
                                ) { uri ->
                                    SocialShareHelper.shareToInstagram(context, uri)
                                }
                            },
                            onTikTokClick = {
                                viewModel.prepareEditedExportUri(
                                    sourceFilePath = photo.filePath,
                                    filter = selectedFilter,
                                    frame = selectedFrame,
                                    timestampEnabled = timestampEnabled,
                                    timestampColorArgb = timestampColorArgb,
                                    stickers = placedStickers,
                                    ratio = selectedRatio
                                ) { uri ->
                                    SocialShareHelper.shareToTikTok(context, uri)
                                }
                            },
                            onMoreClick = {
                                viewModel.prepareEditedExportUri(
                                    sourceFilePath = photo.filePath,
                                    filter = selectedFilter,
                                    frame = selectedFrame,
                                    timestampEnabled = timestampEnabled,
                                    timestampColorArgb = timestampColorArgb,
                                    stickers = placedStickers,
                                    ratio = selectedRatio
                                ) { uri ->
                                    SocialShareHelper.shareGeneral(context, uri)
                                }
                            }
                        )
                    }
                }

                EditorTab.RETRO_FX -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RetroFilter.entries) { filter ->
                            val selected = filter == selectedFilter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) NeonCityGreen else Color(0xFF132A1C))
                                    .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = filter.label,
                                    fontFamily = ShareTechMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (selected) DeepCityNight else ChromeSilver
                                )
                            }
                        }
                    }
                }

                EditorTab.FRAMES -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NeonFrame.entries) { frame ->
                                val selected = frame == selectedFrame
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) NeonCityGreen else Color(0xFF132A1C))
                                        .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .clickable { selectedFrame = frame }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = frame.label,
                                        fontFamily = ShareTechMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) DeepCityNight else ChromeSilver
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
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = timestampEnabled,
                                    onCheckedChange = { timestampEnabled = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DeepCityNight,
                                        checkedTrackColor = NeonCityGreen
                                    )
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
                                            .border(if (isSel) 2.dp else 1.dp, Color.White, CircleShape)
                                            .clickable { timestampColorArgb = preset.colorArgb }
                                    )
                                }
                            }
                        }
                    }
                }

                EditorTab.STICKERS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NeonCityGreen)
                                    .clickable {
                                        stickerPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = DeepCityNight, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Importar Sticker", color = DeepCityNight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (placedStickers.isNotEmpty()) {
                                TextButton(onClick = { placedStickers = emptyList(); selectedStickerId = null }) {
                                    Text("Limpiar", color = ErrorNeonRed, fontSize = 12.sp)
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(importedStickers, key = { it.id }) { sticker ->
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF132A1C))
                                        .border(1.dp, NeonCityGreen.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            val newItem = PlacedSticker(
                                                instanceId = UUID.randomUUID().toString(),
                                                importedFilePath = sticker.filePath
                                            )
                                            placedStickers = placedStickers + newItem
                                            selectedStickerId = newItem.instanceId
                                        }
                                        .padding(4.dp)
                                ) {
                                    AsyncImage(
                                        model = File(sticker.filePath),
                                        contentDescription = "Agregar sticker importado",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            items(BuiltInSticker.entries, key = { it.id }) { builtIn ->
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF112619))
                                        .border(1.dp, CyberEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .clickable {
                                            val newItem = PlacedSticker(
                                                instanceId = UUID.randomUUID().toString(),
                                                builtInSticker = builtIn
                                            )
                                            placedStickers = placedStickers + newItem
                                            selectedStickerId = newItem.instanceId
                                        }
                                        .padding(6.dp)
                                ) {
                                    BuiltInStickerArt(sticker = builtIn, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF0D1F14),
            titleContentColor = ChromeSilver,
            textContentColor = MutedJade,
            title = { Text("¿Borrar esta foto?") },
            text = { Text("Se eliminará de la galería de la app.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deletePhoto(photo, onDeleted = onBack)
                    }
                ) {
                    Text("Borrar", color = ErrorNeonRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", color = NeonCityGreen)
                }
            }
        )
    }
}
