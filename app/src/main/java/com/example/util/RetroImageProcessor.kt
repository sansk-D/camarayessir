package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.model.BuiltInSticker
import com.example.model.CameraFormat
import com.example.model.ExportRatio
import com.example.model.NeonFrame
import com.example.model.PlacedSticker
import com.example.model.RetroFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object RetroImageProcessor {

    fun getFilterColorMatrix(filter: RetroFilter): FloatArray {
        return when (filter) {
            RetroFilter.NONE -> floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            // Flattering soft-warm skin-brightening look inspired by TikTok beauty camera
            RetroFilter.TIKTOK_GLOW -> floatArrayOf(
                1.07f, 0.03f, 0.01f, 0f, 12f,
                0.02f, 1.06f, 0.02f, 0f, 11f,
                0.01f, 0.02f, 1.04f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.Y2K_DIGICAM -> floatArrayOf(
                1.08f, 0.04f, 0f, 0f, 6f,
                0f, 1.12f, 0.05f, 0f, 8f,
                0.03f, 0.08f, 1.18f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.NEON_CITY -> floatArrayOf(
                0.82f, 0.05f, 0f, 0f, -8f,
                0.05f, 1.32f, 0.08f, 0f, 14f,
                0f, 0.14f, 1.05f, 0f, 4f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.MATRIX_GREEN -> floatArrayOf(
                0.22f, 0.15f, 0.05f, 0f, -10f,
                0.18f, 1.28f, 0.18f, 0f, 12f,
                0.08f, 0.25f, 0.35f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.VHS_90S -> floatArrayOf(
                1.14f, 0.06f, 0.05f, 0f, 10f,
                0.02f, 1.02f, 0.04f, 0f, 6f,
                0.08f, 0.06f, 1.12f, 0f, 16f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.CYBER_CHROME -> floatArrayOf(
                0.45f, 0.55f, 0.25f, 0f, 6f,
                0.30f, 0.85f, 0.25f, 0f, 10f,
                0.28f, 0.55f, 0.45f, 0f, 8f,
                0f, 0f, 0f, 1f, 0f
            )
            RetroFilter.WARM_FLASH -> floatArrayOf(
                1.24f, 0.08f, 0f, 0f, 14f,
                0.04f, 1.10f, 0f, 0f, 8f,
                0f, 0.02f, 0.84f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f
            )
        }
    }

    fun cropToCameraFormat(source: Bitmap, format: CameraFormat): Bitmap {
        return cropToAspect(source, format.widthRatio, format.heightRatio)
    }

    fun cropToAspect(source: Bitmap, widthRatio: Int, heightRatio: Int): Bitmap {
        if (widthRatio <= 0 || heightRatio <= 0) return source
        val targetAspect = widthRatio.toFloat() / heightRatio.toFloat()
        val srcAspect = source.width.toFloat() / source.height.toFloat()

        val cropW: Int
        val cropH: Int
        if (srcAspect > targetAspect) {
            cropH = source.height
            cropW = (cropH * targetAspect).toInt().coerceAtLeast(1)
        } else {
            cropW = source.width
            cropH = (cropW / targetAspect).toInt().coerceAtLeast(1)
        }
        val startX = ((source.width - cropW) / 2).coerceAtLeast(0)
        val startY = ((source.height - cropH) / 2).coerceAtLeast(0)
        return Bitmap.createBitmap(source, startX, startY, cropW, cropH)
    }

    fun composeFinalBitmap(
        source: Bitmap,
        filter: RetroFilter,
        frame: NeonFrame,
        timestampEnabled: Boolean,
        timestampColorArgb: Long,
        timestampMillis: Long = System.currentTimeMillis(),
        stickers: List<PlacedSticker> = emptyList(),
        isMirrored: Boolean = false
    ): Bitmap {
        val width = source.width
        val height = source.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(getFilterColorMatrix(filter)))
        }
        canvas.save()
        if (isMirrored) {
            canvas.scale(-1f, 1f, width / 2f, height / 2f)
        }
        canvas.drawBitmap(source, 0f, 0f, basePaint)
        canvas.restore()

        drawRetroAtmosphere(canvas, width, height, filter)

        stickers.forEach { sticker ->
            drawPlacedSticker(canvas, width, height, sticker)
        }

        drawNeonFrame(canvas, width, height, frame)

        if (timestampEnabled) {
            drawTimestampOverlay(canvas, width, height, timestampColorArgb.toInt(), timestampMillis)
        }

        return output
    }

    private fun drawRetroAtmosphere(
        canvas: Canvas,
        width: Int,
        height: Int,
        filter: RetroFilter
    ) {
        val minDim = min(width, height).toFloat()
        when (filter) {
            RetroFilter.TIKTOK_GLOW -> {
                val glow = Paint().apply {
                    shader = RadialGradient(
                        width / 2f,
                        height * 0.42f,
                        minDim * 0.85f,
                        intArrayOf(0x1CFFE8D6, 0x00000000),
                        floatArrayOf(0f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glow)
            }
            RetroFilter.VHS_90S, RetroFilter.MATRIX_GREEN -> {
                val linePaint = Paint().apply {
                    color = if (filter == RetroFilter.MATRIX_GREEN) 0x2639FF14 else 0x22000000
                    strokeWidth = (height / 240f).coerceAtLeast(1.5f)
                }
                val step = (height / 110f).coerceAtLeast(5f)
                var y = 0f
                while (y < height) {
                    canvas.drawLine(0f, y, width.toFloat(), y, linePaint)
                    y += step
                }
            }
            RetroFilter.NEON_CITY -> {
                val glowPaint = Paint().apply {
                    shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        intArrayOf(0x2800FF87, 0x00000000, 0x2639FF14),
                        floatArrayOf(0f, 0.5f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
            }
            RetroFilter.Y2K_DIGICAM, RetroFilter.WARM_FLASH -> {
                val vignette = Paint().apply {
                    shader = RadialGradient(
                        width / 2f,
                        height / 2f,
                        minDim * 0.78f,
                        intArrayOf(0x00000000, 0x3A000000),
                        floatArrayOf(0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignette)
            }
            else -> Unit
        }
    }

    private fun drawNeonFrame(canvas: Canvas, width: Int, height: Int, frame: NeonFrame) {
        if (frame == NeonFrame.NONE) return
        val w = width.toFloat()
        val h = height.toFloat()
        val minDim = min(w, h)
        val margin = minDim * 0.04f

        when (frame) {
            NeonFrame.NONE -> Unit
            NeonFrame.NEON_CITY_GLOW -> {
                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0x5539FF14
                    strokeWidth = minDim * 0.028f
                }
                val crispPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFF39FF14.toInt()
                    strokeWidth = minDim * 0.008f
                }
                val rect = RectF(margin, margin, w - margin, h - margin)
                val radius = minDim * 0.03f
                canvas.drawRoundRect(rect, radius, radius, glowPaint)
                canvas.drawRoundRect(rect, radius, radius, crispPaint)
            }
            NeonFrame.CYBER_HUD_2000 -> {
                val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFF00FF87.toInt()
                    strokeWidth = minDim * 0.012f
                    strokeCap = Paint.Cap.SQUARE
                }
                val cornerLen = minDim * 0.12f
                canvas.drawLine(margin, margin, margin + cornerLen, margin, bracketPaint)
                canvas.drawLine(margin, margin, margin, margin + cornerLen, bracketPaint)
                canvas.drawLine(w - margin - cornerLen, margin, w - margin, margin, bracketPaint)
                canvas.drawLine(w - margin, margin, w - margin, margin + cornerLen, bracketPaint)
                canvas.drawLine(margin, h - margin, margin + cornerLen, h - margin, bracketPaint)
                canvas.drawLine(margin, h - margin - cornerLen, margin, h - margin, bracketPaint)
                canvas.drawLine(w - margin - cornerLen, h - margin, w - margin, h - margin, bracketPaint)
                canvas.drawLine(w - margin, h - margin - cornerLen, w - margin, h - margin, bracketPaint)
            }
            NeonFrame.VHS_REC_FRAME -> {
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0x88D6F7DF.toInt()
                    strokeWidth = minDim * 0.005f
                }
                canvas.drawRect(margin, margin, w - margin, h - margin, borderPaint)

                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFF3355.toInt()
                }
                val dotRadius = minDim * 0.016f
                canvas.drawCircle(margin + minDim * 0.05f, margin + minDim * 0.06f, dotRadius, dotPaint)

                val recPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = minDim * 0.04f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                canvas.drawText("REC", margin + minDim * 0.082f, margin + minDim * 0.074f, recPaint)
            }
            NeonFrame.ACID_BORDER -> {
                val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    shader = LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(0xFF39FF14.toInt(), 0xFF00F0FF.toInt(), 0xFFB4FF39.toInt()),
                        null,
                        Shader.TileMode.CLAMP
                    )
                    strokeWidth = minDim * 0.02f
                }
                canvas.drawRect(margin * 0.6f, margin * 0.6f, w - margin * 0.6f, h - margin * 0.6f, outerPaint)
            }
            NeonFrame.CHROME_PIXEL -> {
                val silverPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFFD6F7DF.toInt()
                    strokeWidth = minDim * 0.016f
                }
                val innerNeon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFF39FF14.toInt()
                    strokeWidth = minDim * 0.006f
                }
                canvas.drawRect(margin, margin, w - margin, h - margin, silverPaint)
                canvas.drawRect(margin * 1.65f, margin * 1.65f, w - margin * 1.65f, h - margin * 1.65f, innerNeon)
            }
        }
    }

    private fun drawTimestampOverlay(
        canvas: Canvas,
        width: Int,
        height: Int,
        colorInt: Int,
        timestampMillis: Long
    ) {
        val text = formatY2KTimestamp(timestampMillis)
        val minDim = min(width, height).toFloat()
        val textSize = (minDim * 0.048f).coerceIn(22f, 64f)

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCC000000.toInt()
            this.textSize = textSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.06f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorInt
            this.textSize = textSize
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.06f
            setShadowLayer(textSize * 0.25f, 0f, 0f, colorInt)
        }

        val textWidth = textPaint.measureText(text)
        val x = width - textWidth - minDim * 0.065f
        val y = height - minDim * 0.07f
        canvas.drawText(text, x + 2f, y + 2f, shadowPaint)
        canvas.drawText(text, x, y, textPaint)
    }

    fun formatY2KTimestamp(timestampMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("''yy MM dd  HH:mm", Locale.US)
        return sdf.format(Date(timestampMillis))
    }

    private fun drawPlacedSticker(
        canvas: Canvas,
        width: Int,
        height: Int,
        sticker: PlacedSticker
    ) {
        val cx = sticker.xNorm * width
        val cy = sticker.yNorm * height
        val baseSize = min(width, height) * 0.22f * sticker.scale

        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(sticker.rotationDeg)

        if (sticker.builtInSticker != null) {
            drawBuiltInStickerToCanvas(canvas, sticker.builtInSticker, baseSize)
        } else if (!sticker.importedFilePath.isNullOrEmpty()) {
            val bmp = BitmapFactory.decodeFile(sticker.importedFilePath)
            if (bmp != null) {
                val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
                val targetW: Float
                val targetH: Float
                if (aspect >= 1f) {
                    targetW = baseSize
                    targetH = baseSize / aspect
                } else {
                    targetH = baseSize
                    targetW = baseSize * aspect
                }
                val dest = RectF(-targetW / 2f, -targetH / 2f, targetW / 2f, targetH / 2f)
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(bmp, null, dest, paint)
                bmp.recycle()
            }
        }

        canvas.restore()
    }

    fun drawBuiltInStickerToCanvas(canvas: Canvas, sticker: BuiltInSticker, size: Float) {
        val half = size / 2f
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = size * 0.06f
            color = 0xFF39FF14.toInt()
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            setShadowLayer(size * 0.14f, 0f, 0f, 0xFF39FF14.toInt())
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0xFF0A1F12.toInt()
        }

        when (sticker) {
            BuiltInSticker.CYBER_STAR -> {
                val path = Path()
                val points = 8
                val outer = half * 0.9f
                val inner = half * 0.34f
                for (i in 0 until points) {
                    val angle = Math.toRadians((i * 360.0 / points) - 90.0)
                    val r = if (i % 2 == 0) outer else inner
                    val px = (cos(angle) * r).toFloat()
                    val py = (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                fillPaint.color = 0xFF39FF14.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFFD6F7DF.toInt()
                strokePaint.strokeWidth = size * 0.04f
                canvas.drawPath(path, strokePaint)
            }
            BuiltInSticker.NEON_HEART -> {
                val path = Path().apply {
                    moveTo(0f, half * 0.72f)
                    cubicTo(-half * 1.05f, half * 0.1f, -half * 0.85f, -half * 0.78f, 0f, -half * 0.28f)
                    cubicTo(half * 0.85f, -half * 0.78f, half * 1.05f, half * 0.1f, 0f, half * 0.72f)
                    close()
                }
                fillPaint.color = 0xCC0C2615.toInt()
                canvas.drawPath(path, fillPaint)
                strokePaint.color = 0xFF39FF14.toInt()
                canvas.drawPath(path, strokePaint)
            }
            BuiltInSticker.ALIEN_Y2K -> {
                val headPath = Path().apply {
                    moveTo(0f, -half * 0.85f)
                    cubicTo(half * 0.88f, -half * 0.85f, half * 0.82f, half * 0.25f, 0f, half * 0.85f)
                    cubicTo(-half * 0.82f, half * 0.25f, -half * 0.88f, -half * 0.85f, 0f, -half * 0.85f)
                    close()
                }
                fillPaint.color = 0xFF39FF14.toInt()
                canvas.drawPath(headPath, fillPaint)
                strokePaint.color = 0xFF041409.toInt()
                strokePaint.strokeWidth = size * 0.04f
                canvas.drawPath(headPath, strokePaint)

                val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF040D07.toInt() }
                canvas.save()
                canvas.translate(-half * 0.28f, -half * 0.08f)
                canvas.rotate(-22f)
                canvas.drawOval(RectF(-half * 0.18f, -half * 0.11f, half * 0.18f, half * 0.11f), eyePaint)
                canvas.restore()

                canvas.save()
                canvas.translate(half * 0.28f, -half * 0.08f)
                canvas.rotate(22f)
                canvas.drawOval(RectF(-half * 0.18f, -half * 0.11f, half * 0.18f, half * 0.11f), eyePaint)
                canvas.restore()
            }
            BuiltInSticker.Y2K_BADGE -> {
                val rect = RectF(-half * 0.92f, -half * 0.44f, half * 0.92f, half * 0.44f)
                fillPaint.color = 0xE607180C.toInt()
                canvas.drawRoundRect(rect, half * 0.44f, half * 0.44f, fillPaint)
                strokePaint.color = 0xFF39FF14.toInt()
                canvas.drawRoundRect(rect, half * 0.44f, half * 0.44f, strokePaint)
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFD6F7DF.toInt()
                    textSize = size * 0.30f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                canvas.drawText("Y2K", 0f, size * 0.10f, textPaint)
            }
            BuiltInSticker.NEON_BUTTERFLY -> {
                val wingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = 0xAA00FF87.toInt()
                }
                canvas.drawOval(RectF(-half * 0.88f, -half * 0.65f, -half * 0.06f, half * 0.05f), wingPaint)
                canvas.drawOval(RectF(-half * 0.72f, 0f, -half * 0.06f, half * 0.58f), wingPaint)
                canvas.drawOval(RectF(half * 0.06f, -half * 0.65f, half * 0.88f, half * 0.05f), wingPaint)
                canvas.drawOval(RectF(half * 0.06f, 0f, half * 0.72f, half * 0.58f), wingPaint)
                canvas.drawOval(RectF(-half * 0.88f, -half * 0.65f, -half * 0.06f, half * 0.05f), strokePaint)
                canvas.drawOval(RectF(half * 0.06f, -half * 0.65f, half * 0.88f, half * 0.05f), strokePaint)
                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFD6F7DF.toInt()
                    strokeWidth = size * 0.06f
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(0f, -half * 0.48f, 0f, half * 0.52f, bodyPaint)
            }
            BuiltInSticker.CHROME_DISC -> {
                val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        -half, -half, half, half,
                        intArrayOf(0xFFD6F7DF.toInt(), 0xFF39FF14.toInt(), 0xFF00F0FF.toInt(), 0xFFD6F7DF.toInt()),
                        null,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawCircle(0f, 0f, half * 0.85f, discPaint)
                strokePaint.color = 0xFF39FF14.toInt()
                strokePaint.strokeWidth = size * 0.04f
                canvas.drawCircle(0f, 0f, half * 0.85f, strokePaint)
                val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF050C07.toInt() }
                canvas.drawCircle(0f, 0f, half * 0.24f, holePaint)
            }
        }
    }

    fun applyExportRatio(source: Bitmap, ratio: ExportRatio): Bitmap {
        if (ratio == ExportRatio.ORIGINAL || ratio.widthRatio <= 0 || ratio.heightRatio <= 0) {
            return source
        }
        return cropToAspect(source, ratio.widthRatio, ratio.heightRatio)
    }

    fun rotateAndScaleBitmap(source: Bitmap, rotationDegrees: Int, maxDim: Int = 1800): Bitmap {
        val scale = if (source.width > maxDim || source.height > maxDim) {
            maxDim.toFloat() / maxOf(source.width, source.height).toFloat()
        } else {
            1f
        }
        val matrix = Matrix().apply {
            if (rotationDegrees != 0) postRotate(rotationDegrees.toFloat())
            if (scale < 1f) postScale(scale, scale)
        }
        return if (rotationDegrees != 0 || scale < 1f) {
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }
    }
}
