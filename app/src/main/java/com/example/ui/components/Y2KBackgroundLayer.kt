package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppPreferences
import com.example.model.BackgroundPreset
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepCityNight
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.OrbitronFontFamily
import java.io.File

@Composable
fun Y2KBackgroundLayer(
    preferences: AppPreferences,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(DeepCityNight)) {
        when (preferences.backgroundPreset) {
            BackgroundPreset.NEON_CITY -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_neon_city),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.Y2K_GRID -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_y2k_grid),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.LIQUID_CHROME -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_liquid_chrome),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.CUSTOM_PHOTO -> {
                val customPath = preferences.customBackgroundPath
                if (!customPath.isNullOrEmpty() && File(customPath).exists()) {
                    AsyncImage(
                        model = File(customPath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_neon_city),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            BackgroundPreset.MIDNIGHT_SCAN -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF030805),
                                    Color(0xFF071A0E),
                                    Color(0xFF020704)
                                )
                            )
                        )
                )
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x88030905),
                        Color(0x55040D07),
                        Color(0xA6030805)
                    )
                )
            )
            val step = 12.dp.toPx()
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = Color(0x0B39FF14),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
    }
}

@Composable
fun Y2KWelcomeBanner(
    welcomeName: String,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayText = "Bienvenido ${welcomeName.trim().ifEmpty { "pdaniel" }}"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xBF091B10))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(NeonCityGreen.copy(alpha = 0.85f), CyberEmerald.copy(alpha = 0.5f))
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(NeonCityGreen)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = displayText,
                color = NeonCityGreen,
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("welcome_pdaniel_text")
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x2B39FF14))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .clickable(onClick = onCustomizeClick)
                .padding(horizontal = 9.dp, vertical = 5.dp)
                .testTag("banner_customize_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Fondo",
                    tint = NeonCityGreen,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Fondo",
                    color = ChromeSilver,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
