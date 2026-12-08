package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppPreferences
import com.example.model.BackgroundPreset
import com.example.model.ImportedSticker
import com.example.model.RingLightPreset
import com.example.ui.components.Y2KWelcomeBanner
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.ErrorNeonRed
import com.example.ui.theme.MutedJade
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.viewmodel.NeoCamViewModel
import java.io.File

@Composable
fun CustomizeScreen(
    viewModel: NeoCamViewModel,
    preferences: AppPreferences,
    importedStickers: List<ImportedSticker>,
    modifier: Modifier = Modifier
) {
    var nameInput by remember(preferences.welcomeName) { mutableStateOf(preferences.welcomeName) }

    val bgPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importCustomBackground(it) }
    }

    val stickerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.importSticker(it, addToCameraImmediately = false) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Bienvenido pdaniel Banner Preview
        Y2KWelcomeBanner(
            welcomeName = nameInput,
            onCustomizeClick = {}
        )

        // Section 1: Customizable Background Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xD4091B10))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = NeonCityGreen, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.customize_bg_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChromeSilver
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(BackgroundPreset.entries) { preset ->
                    val isSelected = preferences.backgroundPreset == preset
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF0E2316))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) NeonCityGreen else NeonCityGreen.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (preset == BackgroundPreset.CUSTOM_PHOTO && preferences.customBackgroundPath == null) {
                                    bgPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                } else {
                                    viewModel.setBackgroundPreset(preset)
                                }
                            }
                            .padding(6.dp)
                            .testTag("bg_preset_${preset.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF040B06)),
                            contentAlignment = Alignment.Center
                        ) {
                            when (preset) {
                                BackgroundPreset.NEON_CITY -> Image(
                                    painter = painterResource(R.drawable.img_bg_neon_city),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                BackgroundPreset.Y2K_GRID -> Image(
                                    painter = painterResource(R.drawable.img_bg_y2k_grid),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                BackgroundPreset.LIQUID_CHROME -> Image(
                                    painter = painterResource(R.drawable.img_bg_liquid_chrome),
                                    contentDescription = preset.label,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                BackgroundPreset.MIDNIGHT_SCAN -> Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF030805), Color(0xFF0D2B17))
                                            )
                                        )
                                )
                                BackgroundPreset.CUSTOM_PHOTO -> {
                                    val path = preferences.customBackgroundPath
                                    if (!path.isNullOrEmpty() && File(path).exists()) {
                                        AsyncImage(
                                            model = File(path),
                                            contentDescription = preset.label,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Image,
                                            contentDescription = null,
                                            tint = NeonCityGreen,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Seleccionado",
                                    tint = NeonCityGreen,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = preset.label,
                            fontFamily = ShareTechMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (isSelected) NeonCityGreen else ChromeSilver,
                            maxLines = 1
                        )
                    }
                }
            }

            Button(
                onClick = {
                    bgPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCityGreen,
                    contentColor = DeepCityNight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_custom_background_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.customize_bg_import), fontWeight = FontWeight.Bold)
            }
        }

        // Section 2: Imported Stickers Library
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xD4091B10))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.customize_stickers_section),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChromeSilver
                )
                Button(
                    onClick = {
                        stickerPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberEmerald,
                        contentColor = DeepCityNight
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("customize_import_sticker_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Importar", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (importedStickers.isEmpty()) {
                Text(
                    text = "Sin stickers aún. Toca Importar para agregar uno.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedJade
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(importedStickers, key = { it.id }) { sticker ->
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF12281B))
                                .border(1.dp, NeonCityGreen.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(6.dp)
                        ) {
                            AsyncImage(
                                model = File(sticker.filePath),
                                contentDescription = "Sticker guardado",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xDD1A0B0F))
                                    .border(1.dp, ErrorNeonRed, CircleShape)
                                    .clickable { viewModel.deleteImportedSticker(sticker) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Eliminar sticker",
                                    tint = ErrorNeonRed,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Ring Light Default & Greeting Name
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xD4091B10))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Aro de luz y nombre",
                style = MaterialTheme.typography.titleMedium,
                color = ChromeSilver
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(RingLightPreset.entries) { preset ->
                    val isSel = preferences.ringLightColorArgb == preset.colorArgb
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(preset.colorArgb))
                            .border(if (isSel) 2.5.dp else 1.dp, Color.White, CircleShape)
                            .clickable { viewModel.setRingLightColor(preset.colorArgb) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "INTENSIDAD ${(preferences.ringLightIntensity * 100).toInt()}%",
                    fontFamily = ShareTechMonoFontFamily,
                    fontSize = 11.sp,
                    color = NeonCityGreen,
                    modifier = Modifier.width(120.dp)
                )
                Slider(
                    value = preferences.ringLightIntensity,
                    onValueChange = { viewModel.setRingLightIntensity(it) },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCityGreen,
                        activeTrackColor = NeonCityGreen
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nombre en banner") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCityGreen,
                        unfocusedBorderColor = NeonCityGreen.copy(alpha = 0.4f),
                        focusedTextColor = ChromeSilver,
                        unfocusedTextColor = ChromeSilver,
                        focusedLabelColor = NeonCityGreen,
                        unfocusedLabelColor = MutedJade
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.setWelcomeName(nameInput) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCityGreen,
                        contentColor = DeepCityNight
                    ),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Aplicar", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
