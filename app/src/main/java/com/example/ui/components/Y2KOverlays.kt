package com.example.ui.components

import android.graphics.Canvas as AndroidCanvas
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.BuiltInSticker
import com.example.model.NeonFrame
import com.example.model.PlacedSticker
import com.example.model.RetroFilter
import com.example.ui.theme.ChromeSilver
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.NeonCityGreen
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.util.RetroImageProcessor
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Edge-only luminous ring light overlay: illuminates exclusively the outer perimeter
 * (top, bottom, left, right borders) so the center stays 100% clear and unobstructed.
 */
@Composable
fun RingLightOverlay(
    enabled: Boolean,
    color: Color,
    intensity: Float,
    flashBurstActive: Boolean,
    modifier: Modifier = Modifier
) {
    val targetAlpha by animateFloatAsState(
        targetValue = when {
            flashBurstActive -> 1.0f
            enabled -> (0.35f + intensity * 0.65f).coerceIn(0.35f, 1.0f)
            else -> 0f
        },
        animationSpec = tween(durationMillis = if (flashBurstActive) 70 else 180),
        label = "ringLightAlpha"
    )

    if (targetAlpha <= 0.01f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        val effIntensity = if (flashBurstActive) 1.0f else intensity

        // Inward edge glow depth grows smoothly with intensity without ever blocking the center
        val edgeDepth = minDim * (0.06f + effIntensity * 0.14f) * (if (flashBurstActive) 1.5f else 1f)
        val solidBorderWidth = minDim * (0.012f + effIntensity * 0.022f)

        // Top glowing edge
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = targetAlpha * 0.92f),
                    color.copy(alpha = targetAlpha * 0.48f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = edgeDepth
            ),
            topLeft = Offset.Zero,
            size = Size(w, edgeDepth)
        )

        // Bottom glowing edge
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = targetAlpha * 0.48f),
                    color.copy(alpha = targetAlpha * 0.92f)
                ),
                startY = h - edgeDepth,
                endY = h
            ),
            topLeft = Offset(0f, h - edgeDepth),
            size = Size(w, edgeDepth)
        )

        // Left glowing edge
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    color.copy(alpha = targetAlpha * 0.92f),
                    color.copy(alpha = targetAlpha * 0.48f),
                    Color.Transparent
                ),
                startX = 0f,
                endX = edgeDepth
            ),
            topLeft = Offset.Zero,
            size = Size(edgeDepth, h)
        )

        // Right glowing edge
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    color.copy(alpha = targetAlpha * 0.48f),
                    color.copy(alpha = targetAlpha * 0.92f)
                ),
                startX = w - edgeDepth,
                endX = w
            ),
            topLeft = Offset(w - edgeDepth, 0f),
            size = Size(edgeDepth, h)
        )

        // Crisp high-output LED tube along the outer frame border
        drawRect(
            color = color.copy(alpha = targetAlpha),
            topLeft = Offset(solidBorderWidth / 2f, solidBorderWidth / 2f),
            size = Size(w - solidBorderWidth, h - solidBorderWidth),
            style = Stroke(width = solidBorderWidth)
        )

        // White-hot inner rim when intensity is high or flash burst triggers
        if (effIntensity > 0.55f || flashBurstActive) {
            val coreAlpha = if (flashBurstActive) 0.9f else ((effIntensity - 0.5f) * 1.4f * targetAlpha).coerceIn(0f, 0.8f)
            val coreWidth = solidBorderWidth * 0.36f
            drawRect(
                color = Color.White.copy(alpha = coreAlpha),
                topLeft = Offset(coreWidth / 2f, coreWidth / 2f),
                size = Size(w - coreWidth, h - coreWidth),
                style = Stroke(width = coreWidth)
            )
        }
    }
}

@Composable
fun RetroFilterLiveOverlay(
    filter: RetroFilter,
    modifier: Modifier = Modifier
) {
    if (filter == RetroFilter.NONE) return

    Canvas(modifier = modifier.fillMaxSize()) {
        when (filter) {
            RetroFilter.NONE -> Unit
            RetroFilter.TIKTOK_GLOW -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x1FFFEAD9),
                            Color(0x0BFFF4EB),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.42f),
                        radius = min(size.width, size.height) * 0.85f
                    )
                )
            }
            RetroFilter.Y2K_DIGICAM -> {
                drawRect(color = Color(0x1600FF99))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x4D000000)),
                        radius = min(size.width, size.height) * 0.82f
                    )
                )
            }
            RetroFilter.NEON_CITY -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x2E00FF87),
                            Color(0x0D002211),
                            Color(0x3039FF14)
                        )
                    )
                )
            }
            RetroFilter.MATRIX_GREEN -> {
                drawRect(color = Color(0x3639FF14))
                val step = 6.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color(0x24001407),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                    y += step
                }
            }
            RetroFilter.VHS_90S -> {
                drawRect(color = Color(0x1800D0FF))
                val step = 5.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Color(0x24000000),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                    y += step
                }
            }
            RetroFilter.CYBER_CHROME -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x22C8FFE0),
                            Color(0x1400331A),
                            Color(0x2439FF14)
                        )
                    )
                )
            }
            RetroFilter.WARM_FLASH -> {
                drawRect(color = Color(0x20FFB347))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x52000000)),
                        radius = min(size.width, size.height) * 0.8f
                    )
                )
            }
        }
    }
}

@Composable
fun NeonFrameLiveOverlay(
    frame: NeonFrame,
    modifier: Modifier = Modifier
) {
    if (frame == NeonFrame.NONE) return

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = min(size.width, size.height)
            val margin = minDim * 0.04f
            val w = size.width
            val h = size.height

            when (frame) {
                NeonFrame.NONE -> Unit
                NeonFrame.NEON_CITY_GLOW -> {
                    val r = minDim * 0.03f
                    drawRoundRect(
                        color = Color(0x5539FF14),
                        topLeft = Offset(margin, margin),
                        size = Size(w - margin * 2, h - margin * 2),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = minDim * 0.025f)
                    )
                    drawRoundRect(
                        color = NeonCityGreen,
                        topLeft = Offset(margin, margin),
                        size = Size(w - margin * 2, h - margin * 2),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = minDim * 0.008f)
                    )
                }
                NeonFrame.CYBER_HUD_2000 -> {
                    val len = minDim * 0.12f
                    val stroke = Stroke(width = minDim * 0.012f, cap = StrokeCap.Square)
                    drawLine(CyberEmerald, Offset(margin, margin), Offset(margin + len, margin), stroke.width)
                    drawLine(CyberEmerald, Offset(margin, margin), Offset(margin, margin + len), stroke.width)
                    drawLine(CyberEmerald, Offset(w - margin - len, margin), Offset(w - margin, margin), stroke.width)
                    drawLine(CyberEmerald, Offset(w - margin, margin), Offset(w - margin, margin + len), stroke.width)
                    drawLine(CyberEmerald, Offset(margin, h - margin), Offset(margin + len, h - margin), stroke.width)
                    drawLine(CyberEmerald, Offset(margin, h - margin - len), Offset(margin, h - margin), stroke.width)
                    drawLine(CyberEmerald, Offset(w - margin - len, h - margin), Offset(w - margin, h - margin), stroke.width)
                    drawLine(CyberEmerald, Offset(w - margin, h - margin - len), Offset(w - margin, h - margin), stroke.width)
                }
                NeonFrame.VHS_REC_FRAME -> {
                    drawRect(
                        color = Color(0x88D6F7DF),
                        topLeft = Offset(margin, margin),
                        size = Size(w - margin * 2, h - margin * 2),
                        style = Stroke(width = minDim * 0.005f)
                    )
                    drawCircle(
                        color = Color(0xFFFF3355),
                        radius = minDim * 0.016f,
                        center = Offset(margin + minDim * 0.05f, margin + minDim * 0.06f)
                    )
                }
                NeonFrame.ACID_BORDER -> {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(NeonCityGreen, Color(0xFF00F0FF), Color(0xFFB4FF39))
                        ),
                        topLeft = Offset(margin * 0.6f, margin * 0.6f),
                        size = Size(w - margin * 1.2f, h - margin * 1.2f),
                        style = Stroke(width = minDim * 0.02f)
                    )
                }
                NeonFrame.CHROME_PIXEL -> {
                    drawRect(
                        color = ChromeSilver,
                        topLeft = Offset(margin, margin),
                        size = Size(w - margin * 2, h - margin * 2),
                        style = Stroke(width = minDim * 0.016f)
                    )
                    drawRect(
                        color = NeonCityGreen,
                        topLeft = Offset(margin * 1.65f, margin * 1.65f),
                        size = Size(w - margin * 3.3f, h - margin * 3.3f),
                        style = Stroke(width = minDim * 0.006f)
                    )
                }
            }
        }

        if (frame == NeonFrame.VHS_REC_FRAME) {
            Text(
                text = "REC",
                color = Color.White,
                fontFamily = ShareTechMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 28.dp, top = 13.dp)
            )
        }
    }
}

@Composable
fun TimestampLiveOverlay(
    enabled: Boolean,
    colorArgb: Long,
    timestampText: String,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(end = 14.dp, bottom = 14.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Text(
            text = timestampText,
            color = Color(colorArgb),
            fontFamily = ShareTechMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            modifier = Modifier
                .background(Color(0x55000000), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun BuiltInStickerArt(
    sticker: BuiltInSticker,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val dim = min(size.width, size.height)
        drawIntoCanvas { canvas ->
            val nativeCanvas: AndroidCanvas = canvas.nativeCanvas
            nativeCanvas.save()
            nativeCanvas.translate(size.width / 2f, size.height / 2f)
            RetroImageProcessor.drawBuiltInStickerToCanvas(nativeCanvas, sticker, dim)
            nativeCanvas.restore()
        }
    }
}

@Composable
fun InteractiveStickersLayer(
    stickers: List<PlacedSticker>,
    selectedStickerId: String?,
    onSelect: (String?) -> Unit,
    onMove: (String, Float, Float) -> Unit,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val boxW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val boxH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val baseStickerSizeDp = (min(maxWidth.value, maxHeight.value) * 0.22f).dp

        stickers.forEach { sticker ->
            val isSelected = sticker.instanceId == selectedStickerId
            val stickerSize = baseStickerSizeDp * sticker.scale
            val stickerPx = with(density) { stickerSize.toPx() }
            val offsetX = (sticker.xNorm * boxW - stickerPx / 2f).roundToInt()
            val offsetY = (sticker.yNorm * boxH - stickerPx / 2f).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .size(stickerSize)
                    .pointerInput(sticker.instanceId, boxW, boxH) {
                        detectDragGestures(
                            onDragStart = { onSelect(sticker.instanceId) }
                        ) { change, dragAmount ->
                            change.consume()
                            val newX = sticker.xNorm + (dragAmount.x / boxW)
                            val newY = sticker.yNorm + (dragAmount.y / boxH)
                            onMove(sticker.instanceId, newX, newY)
                        }
                    }
                    .clickable { onSelect(sticker.instanceId) }
                    .then(
                        if (isSelected) {
                            Modifier.border(
                                1.5.dp,
                                NeonCityGreen,
                                RoundedCornerShape(10.dp)
                            )
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = sticker.rotationDeg },
                    contentAlignment = Alignment.Center
                ) {
                    if (sticker.builtInSticker != null) {
                        BuiltInStickerArt(
                            sticker = sticker.builtInSticker,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!sticker.importedFilePath.isNullOrEmpty()) {
                        AsyncImage(
                            model = File(sticker.importedFilePath),
                            contentDescription = "Sticker",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A1D11))
                            .border(1.dp, NeonCityGreen, CircleShape)
                            .clickable { onRemove(sticker.instanceId) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Quitar sticker",
                            tint = NeonCityGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DirectSocialShareButtons(
    enabled: Boolean,
    onInstagramClick: () -> Unit,
    onTikTokClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFF58529), Color(0xFFDD2A7B), Color(0xFF8134AF))
                    )
                )
                .clickable(enabled = enabled, onClick = onInstagramClick)
                .testTag("share_instagram_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Instagram",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0B0F0D))
                .border(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF25F4EE), Color(0xFFFE2C55))
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = enabled, onClick = onTikTokClick)
                .testTag("share_tiktok_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFF25F4EE),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TikTok",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF14301E))
                .border(1.dp, NeonCityGreen.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .clickable(enabled = enabled, onClick = onMoreClick)
                .padding(horizontal = 14.dp)
                .testTag("share_more_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = "Compartir",
                tint = NeonCityGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
