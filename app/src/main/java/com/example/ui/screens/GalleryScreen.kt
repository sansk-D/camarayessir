package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppPreferences
import com.example.model.CapturedPhoto
import com.example.model.ExportRatio
import com.example.ui.components.Y2KWelcomeBanner
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.MutedJade
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.util.SocialShareHelper
import com.example.viewmodel.NeoCamViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    viewModel: NeoCamViewModel,
    photos: List<CapturedPhoto>,
    preferences: AppPreferences,
    onOpenCamera: () -> Unit,
    onOpenCustomize: () -> Unit,
    onPhotoClick: (CapturedPhoto) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Y2KWelcomeBanner(
            welcomeName = preferences.welcomeName,
            onCustomizeClick = onOpenCustomize
        )

        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xCC0A1D11))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Collections,
                    contentDescription = null,
                    tint = NeonCityGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = stringResource(R.string.gallery_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChromeSilver
                    )
                    Text(
                        text = "${photos.size} ${if (photos.size == 1) "foto" else "fotos"}",
                        fontFamily = ShareTechMonoFontFamily,
                        fontSize = 11.sp,
                        color = NeonCityGreen
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonCityGreen)
                    .clickable(onClick = onOpenCamera)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("gallery_to_camera_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = DeepCityNight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Cámara",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = DeepCityNight
                    )
                }
            }
        }

        if (photos.isEmpty()) {
            EmptyGalleryState(
                onGoCamera = onOpenCamera,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(photos, key = { it.id }) { photo ->
                    GalleryPhotoCard(
                        photo = photo,
                        onClick = { onPhotoClick(photo) },
                        onShareClick = {
                            viewModel.prepareExportUri(photo.filePath, ExportRatio.ORIGINAL) { uri ->
                                SocialShareHelper.shareGeneral(context, uri)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryPhotoCard(
    photo: CapturedPhoto,
    onClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val dateLabel = remember(photo.timestampMillis) {
        SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(photo.timestampMillis))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A170E))
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    listOf(NeonCityGreen.copy(alpha = 0.85f), CyberEmerald.copy(alpha = 0.35f))
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("gallery_photo_${photo.id}")
    ) {
        AsyncImage(
            model = File(photo.filePath),
            contentDescription = "Foto tomada el $dateLabel",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom info & quick share bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xD9030B06))
                    )
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dateLabel,
                fontFamily = ShareTechMonoFontFamily,
                fontSize = 11.sp,
                color = NeonCityGreen
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                    onClick = onClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar foto",
                        tint = ChromeSilver,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Compartir foto",
                        tint = NeonCityGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyGalleryState(
    onGoCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xBA09190F))
            .border(1.dp, NeonCityGreen.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Color(0x2439FF14))
                .border(1.8.dp, NeonCityGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Collections,
                contentDescription = null,
                tint = NeonCityGreen,
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.gallery_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = ChromeSilver,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.gallery_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MutedJade,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onGoCamera,
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCityGreen,
                contentColor = DeepCityNight
            ),
            modifier = Modifier
                .height(48.dp)
                .testTag("empty_gallery_camera_button")
        ) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.gallery_go_camera),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
