package com.example.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.CapturedPhoto
import com.example.model.ExportRatio
import com.example.model.ImportedSticker
import com.example.util.RetroImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MediaRepository(private val context: Context) {

    private val capturesDir: File
        get() = File(context.filesDir, "captured_photos").apply { if (!exists()) mkdirs() }

    private val stickersDir: File
        get() = File(context.filesDir, "stickers").apply { if (!exists()) mkdirs() }

    private val exportsDir: File
        get() = File(context.cacheDir, "shared_exports").apply { if (!exists()) mkdirs() }

    suspend fun loadCapturedPhotos(): List<CapturedPhoto> = withContext(Dispatchers.IO) {
        val files = capturesDir.listFiles { file ->
            file.isFile && (file.extension.equals("jpg", true) || file.extension.equals("jpeg", true) || file.extension.equals("png", true))
        } ?: emptyArray()

        files.sortedByDescending { it.lastModified() }.map { file ->
            CapturedPhoto(
                id = file.nameWithoutExtension,
                filePath = file.absolutePath,
                timestampMillis = file.lastModified(),
                sizeBytes = file.length()
            )
        }
    }

    suspend fun saveCapturedBitmap(bitmap: Bitmap): Result<CapturedPhoto> = withContext(Dispatchers.IO) {
        runCatching {
            val timestamp = System.currentTimeMillis()
            val fileStamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date(timestamp))
            val fileName = "NEOCAM_$fileStamp.jpg"

            // 1. Save in-app gallery copy
            val localFile = File(capturesDir, fileName)
            FileOutputStream(localFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }

            // 2. Quick-save to public device Gallery via MediaStore (no storage permission needed on API 29+)
            saveBitmapToMediaStore(bitmap, fileName)

            CapturedPhoto(
                id = localFile.nameWithoutExtension,
                filePath = localFile.absolutePath,
                timestampMillis = localFile.lastModified(),
                sizeBytes = localFile.length()
            )
        }
    }

    suspend fun saveBitmapToGalleryOnly(bitmap: Bitmap, prefix: String = "NEOCAM_EDIT"): Result<Uri?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fileStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                saveBitmapToMediaStore(bitmap, "${prefix}_$fileStamp.jpg")
            }
        }

    suspend fun saveEditedCopyToAppAndGallery(bitmap: Bitmap): Result<CapturedPhoto> =
        saveCapturedBitmap(bitmap)

    suspend fun deleteCapturedPhoto(photo: CapturedPhoto): Boolean = withContext(Dispatchers.IO) {
        val file = File(photo.filePath)
        if (file.exists()) file.delete() else false
    }

    suspend fun loadImportedStickers(): List<ImportedSticker> = withContext(Dispatchers.IO) {
        val files = stickersDir.listFiles { file ->
            file.isFile && file.extension.equals("png", true)
        } ?: emptyArray()

        files.sortedByDescending { it.lastModified() }.map { file ->
            ImportedSticker(
                id = file.nameWithoutExtension,
                filePath = file.absolutePath,
                createdAt = file.lastModified()
            )
        }
    }

    suspend fun importStickerFromUri(uri: Uri): Result<ImportedSticker> = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = decodeSampledBitmapFromUri(uri, maxSize = 512)
                ?: throw IllegalStateException("No se pudo leer la imagen del sticker")
            val fileStamp = System.currentTimeMillis()
            val outFile = File(stickersDir, "sticker_$fileStamp.png")
            FileOutputStream(outFile).use { out ->
                decoded.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            decoded.recycle()
            ImportedSticker(
                id = outFile.nameWithoutExtension,
                filePath = outFile.absolutePath,
                createdAt = outFile.lastModified()
            )
        }
    }

    suspend fun deleteImportedSticker(sticker: ImportedSticker): Boolean = withContext(Dispatchers.IO) {
        val file = File(sticker.filePath)
        if (file.exists()) file.delete() else false
    }

    suspend fun importCustomBackgroundFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val decoded = decodeSampledBitmapFromUri(uri, maxSize = 1440)
                ?: throw IllegalStateException("No se pudo cargar el fondo seleccionado")
            val outFile = File(context.filesDir, "custom_background_${System.currentTimeMillis()}.jpg")
            // Clean previous custom backgrounds
            context.filesDir.listFiles { f ->
                f.isFile && f.name.startsWith("custom_background_")
            }?.forEach { it.delete() }

            FileOutputStream(outFile).use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            decoded.recycle()
            outFile.absolutePath
        }
    }

    suspend fun prepareExportShareUri(
        sourceFilePath: String,
        exportRatio: ExportRatio
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val original = BitmapFactory.decodeFile(sourceFilePath)
                ?: throw IllegalStateException("No se pudo abrir la foto para exportar")
            val prepared = RetroImageProcessor.applyExportRatio(original, exportRatio)
            val exportFile = File(exportsDir, "neocam_share_${System.currentTimeMillis()}.jpg")
            // Keep export cache tidy
            exportsDir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(8)?.forEach { it.delete() }

            FileOutputStream(exportFile).use { out ->
                prepared.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            if (prepared !== original) prepared.recycle()
            original.recycle()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                exportFile
            )
        }
    }

    suspend fun prepareBitmapShareUri(
        bitmap: Bitmap,
        exportRatio: ExportRatio
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val prepared = RetroImageProcessor.applyExportRatio(bitmap, exportRatio)
            val exportFile = File(exportsDir, "neocam_share_${System.currentTimeMillis()}.jpg")
            FileOutputStream(exportFile).use { out ->
                prepared.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            if (prepared !== bitmap) prepared.recycle()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                exportFile
            )
        }
    }

    private fun saveBitmapToMediaStore(bitmap: Bitmap, displayName: String): Uri? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/NeoCamY2K")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return null

        try {
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            return null
        }
        return uri
    }

    private fun decodeSampledBitmapFromUri(uri: Uri, maxSize: Int): Bitmap? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        var sampleSize = 1
        while (boundsOptions.outWidth / sampleSize > maxSize || boundsOptions.outHeight / sampleSize > maxSize) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return null

        val rotation = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        return if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            if (rotated !== bitmap) bitmap.recycle()
            rotated
        } else {
            bitmap
        }
    }
}
