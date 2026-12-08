package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MediaRepository
import com.example.data.PreferencesRepository
import com.example.model.AppPreferences
import com.example.model.BackgroundPreset
import com.example.model.BuiltInSticker
import com.example.model.CameraFormat
import com.example.model.CapturedPhoto
import com.example.model.ExportRatio
import com.example.model.ImportedSticker
import com.example.model.NeonFrame
import com.example.model.PlacedSticker
import com.example.model.RetroFilter
import com.example.util.RetroImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class CameraToolTab(val label: String) {
    RING_LIGHT("Aro"),
    RETRO_FX("FX"),
    FRAMES("Marco"),
    STICKERS("Stickers")
}

data class CameraUiState(
    val isFrontCamera: Boolean = true,
    val cameraFormat: CameraFormat = CameraFormat.TIKTOK_4_13,
    val tiktokBeautyZoom: Boolean = true,
    val selectedFilter: RetroFilter = RetroFilter.TIKTOK_GLOW,
    val selectedFrame: NeonFrame = NeonFrame.NONE,
    val activeToolTab: CameraToolTab? = null,
    val placedStickers: List<PlacedSticker> = emptyList(),
    val selectedStickerId: String? = null,
    val isCapturing: Boolean = false,
    val flashBurstActive: Boolean = false,
    val lastCapturedPhoto: CapturedPhoto? = null,
    val statusMessage: String? = null,
    val isExporting: Boolean = false
)

class NeoCamViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private val mediaRepo = MediaRepository(application.applicationContext)

    val preferences: StateFlow<AppPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppPreferences()
    )

    private val _cameraState = MutableStateFlow(CameraUiState())
    val cameraState: StateFlow<CameraUiState> = _cameraState.asStateFlow()

    private val _galleryPhotos = MutableStateFlow<List<CapturedPhoto>>(emptyList())
    val galleryPhotos: StateFlow<List<CapturedPhoto>> = _galleryPhotos.asStateFlow()

    private val _importedStickers = MutableStateFlow<List<ImportedSticker>>(emptyList())
    val importedStickers: StateFlow<List<ImportedSticker>> = _importedStickers.asStateFlow()

    init {
        refreshGallery()
        refreshImportedStickers()
    }

    fun refreshGallery() {
        viewModelScope.launch {
            _galleryPhotos.value = mediaRepo.loadCapturedPhotos()
        }
    }

    fun refreshImportedStickers() {
        viewModelScope.launch {
            _importedStickers.value = mediaRepo.loadImportedStickers()
        }
    }

    fun toggleCameraFacing() {
        _cameraState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun cycleCameraFormat() {
        _cameraState.update { state ->
            val formats = CameraFormat.entries
            val next = formats[(formats.indexOf(state.cameraFormat) + 1) % formats.size]
            state.copy(cameraFormat = next)
        }
    }

    fun selectCameraFormat(format: CameraFormat) {
        _cameraState.update { it.copy(cameraFormat = format) }
    }

    fun toggleTiktokBeautyZoom() {
        _cameraState.update { state ->
            val next = !state.tiktokBeautyZoom
            state.copy(
                tiktokBeautyZoom = next,
                selectedFilter = if (next && state.selectedFilter == RetroFilter.NONE) {
                    RetroFilter.TIKTOK_GLOW
                } else if (!next && state.selectedFilter == RetroFilter.TIKTOK_GLOW) {
                    RetroFilter.NONE
                } else {
                    state.selectedFilter
                }
            )
        }
    }

    fun toggleToolTab(tab: CameraToolTab) {
        _cameraState.update { state ->
            state.copy(activeToolTab = if (state.activeToolTab == tab) null else tab)
        }
    }

    fun closeToolDrawer() {
        _cameraState.update { it.copy(activeToolTab = null) }
    }

    fun selectFilter(filter: RetroFilter) {
        _cameraState.update { it.copy(selectedFilter = filter) }
    }

    fun selectFrame(frame: NeonFrame) {
        _cameraState.update { it.copy(selectedFrame = frame) }
    }

    fun setRingLightEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setRingLightEnabled(enabled) }
    }

    fun setRingLightColor(colorArgb: Long) {
        viewModelScope.launch {
            prefsRepo.setRingLightColor(colorArgb)
            if (!preferences.value.ringLightEnabled) {
                prefsRepo.setRingLightEnabled(true)
            }
        }
    }

    fun setRingLightIntensity(intensity: Float) {
        viewModelScope.launch { prefsRepo.setRingLightIntensity(intensity) }
    }

    fun setTimestampEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTimestampEnabled(enabled) }
    }

    fun setTimestampColor(colorArgb: Long) {
        viewModelScope.launch { prefsRepo.setTimestampColor(colorArgb) }
    }

    fun setBackgroundPreset(preset: BackgroundPreset) {
        viewModelScope.launch { prefsRepo.setBackgroundPreset(preset) }
    }

    fun setWelcomeName(name: String) {
        viewModelScope.launch { prefsRepo.setWelcomeName(name) }
    }

    fun importCustomBackground(uri: Uri) {
        viewModelScope.launch {
            mediaRepo.importCustomBackgroundFromUri(uri).onSuccess { path ->
                prefsRepo.setCustomBackgroundPath(path)
                showMessage("Fondo actualizado")
            }.onFailure {
                showMessage("No se pudo cargar el fondo")
            }
        }
    }

    fun importSticker(uri: Uri, addToCameraImmediately: Boolean = true) {
        viewModelScope.launch {
            mediaRepo.importStickerFromUri(uri).onSuccess { sticker ->
                refreshImportedStickers()
                if (addToCameraImmediately) {
                    addImportedStickerToCamera(sticker)
                }
                showMessage("Sticker importado")
            }.onFailure {
                showMessage("Error al importar sticker")
            }
        }
    }

    fun deleteImportedSticker(sticker: ImportedSticker) {
        viewModelScope.launch {
            mediaRepo.deleteImportedSticker(sticker)
            _cameraState.update { state ->
                state.copy(
                    placedStickers = state.placedStickers.filterNot { it.importedFilePath == sticker.filePath }
                )
            }
            refreshImportedStickers()
        }
    }

    fun addBuiltInStickerToCamera(sticker: BuiltInSticker) {
        val instance = PlacedSticker(
            instanceId = UUID.randomUUID().toString(),
            builtInSticker = sticker,
            xNorm = 0.5f,
            yNorm = 0.48f,
            scale = 1.0f
        )
        _cameraState.update {
            it.copy(
                placedStickers = it.placedStickers + instance,
                selectedStickerId = instance.instanceId
            )
        }
    }

    fun addImportedStickerToCamera(sticker: ImportedSticker) {
        val instance = PlacedSticker(
            instanceId = UUID.randomUUID().toString(),
            importedFilePath = sticker.filePath,
            xNorm = 0.5f,
            yNorm = 0.48f,
            scale = 1.0f
        )
        _cameraState.update {
            it.copy(
                placedStickers = it.placedStickers + instance,
                selectedStickerId = instance.instanceId
            )
        }
    }

    fun selectPlacedSticker(instanceId: String?) {
        _cameraState.update { it.copy(selectedStickerId = instanceId) }
    }

    fun movePlacedSticker(instanceId: String, xNorm: Float, yNorm: Float) {
        _cameraState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map { s ->
                    if (s.instanceId == instanceId) {
                        s.copy(
                            xNorm = xNorm.coerceIn(0.08f, 0.92f),
                            yNorm = yNorm.coerceIn(0.08f, 0.92f)
                        )
                    } else s
                }
            )
        }
    }

    fun scaleSelectedSticker(scale: Float) {
        val selected = _cameraState.value.selectedStickerId ?: return
        _cameraState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map { s ->
                    if (s.instanceId == selected) s.copy(scale = scale.coerceIn(0.45f, 2.2f)) else s
                }
            )
        }
    }

    fun rotateSelectedSticker(deltaDeg: Float) {
        val selected = _cameraState.value.selectedStickerId ?: return
        _cameraState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.map { s ->
                    if (s.instanceId == selected) s.copy(rotationDeg = (s.rotationDeg + deltaDeg) % 360f) else s
                }
            )
        }
    }

    fun removePlacedSticker(instanceId: String) {
        _cameraState.update { state ->
            state.copy(
                placedStickers = state.placedStickers.filterNot { it.instanceId == instanceId },
                selectedStickerId = if (state.selectedStickerId == instanceId) null else state.selectedStickerId
            )
        }
    }

    fun clearCameraStickers() {
        _cameraState.update { it.copy(placedStickers = emptyList(), selectedStickerId = null) }
    }

    fun setFlashBurst(active: Boolean) {
        _cameraState.update { it.copy(flashBurstActive = active) }
    }

    fun setCapturing(capturing: Boolean) {
        _cameraState.update { it.copy(isCapturing = capturing) }
    }

    fun processAndSaveCapturedBitmap(rawBitmap: Bitmap, rotationDegrees: Int, isMirrored: Boolean) {
        viewModelScope.launch {
            _cameraState.update { it.copy(isCapturing = true) }
            try {
                val state = _cameraState.value
                val prefs = preferences.value
                val composed = withContext(Dispatchers.Default) {
                    val oriented = RetroImageProcessor.rotateAndScaleBitmap(rawBitmap, rotationDegrees, 1800)
                    val cropped = RetroImageProcessor.cropToCameraFormat(oriented, state.cameraFormat)
                    if (cropped !== oriented && oriented !== rawBitmap) oriented.recycle()
                    val result = RetroImageProcessor.composeFinalBitmap(
                        source = cropped,
                        filter = state.selectedFilter,
                        frame = state.selectedFrame,
                        timestampEnabled = prefs.timestampEnabled,
                        timestampColorArgb = prefs.timestampColorArgb,
                        timestampMillis = System.currentTimeMillis(),
                        stickers = state.placedStickers,
                        isMirrored = isMirrored
                    )
                    if (cropped !== rawBitmap) cropped.recycle()
                    result
                }

                mediaRepo.saveCapturedBitmap(composed).onSuccess { savedPhoto ->
                    refreshGallery()
                    _cameraState.update {
                        it.copy(
                            isCapturing = false,
                            flashBurstActive = false,
                            lastCapturedPhoto = savedPhoto,
                            statusMessage = "Guardada en Galería ✓"
                        )
                    }
                }.onFailure {
                    _cameraState.update {
                        it.copy(
                            isCapturing = false,
                            flashBurstActive = false,
                            statusMessage = "Error al guardar"
                        )
                    }
                }
                composed.recycle()
            } catch (_: Exception) {
                _cameraState.update {
                    it.copy(
                        isCapturing = false,
                        flashBurstActive = false,
                        statusMessage = "Error al procesar foto"
                    )
                }
            } finally {
                if (!rawBitmap.isRecycled) rawBitmap.recycle()
            }
        }
    }

    fun saveEditedPhoto(
        sourceFilePath: String,
        filter: RetroFilter,
        frame: NeonFrame,
        timestampEnabled: Boolean,
        timestampColorArgb: Long,
        stickers: List<PlacedSticker>,
        onSaved: (CapturedPhoto?) -> Unit = {}
    ) {
        viewModelScope.launch {
            _cameraState.update { it.copy(isExporting = true) }
            val resultPhoto = withContext(Dispatchers.Default) {
                val raw = android.graphics.BitmapFactory.decodeFile(sourceFilePath) ?: return@withContext null
                val composed = RetroImageProcessor.composeFinalBitmap(
                    source = raw,
                    filter = filter,
                    frame = frame,
                    timestampEnabled = timestampEnabled,
                    timestampColorArgb = timestampColorArgb,
                    timestampMillis = System.currentTimeMillis(),
                    stickers = stickers,
                    isMirrored = false
                )
                raw.recycle()
                val saved = mediaRepo.saveEditedCopyToAppAndGallery(composed).getOrNull()
                composed.recycle()
                saved
            }
            if (resultPhoto != null) {
                refreshGallery()
                _cameraState.update {
                    it.copy(
                        isExporting = false,
                        lastCapturedPhoto = resultPhoto,
                        statusMessage = "Guardada en Galería ✓"
                    )
                }
            } else {
                _cameraState.update {
                    it.copy(isExporting = false, statusMessage = "Error al guardar")
                }
            }
            onSaved(resultPhoto)
        }
    }

    fun prepareExportUri(
        filePath: String,
        ratio: ExportRatio,
        onReady: (Uri) -> Unit
    ) {
        viewModelScope.launch {
            _cameraState.update { it.copy(isExporting = true) }
            mediaRepo.prepareExportShareUri(filePath, ratio).onSuccess { uri ->
                _cameraState.update { it.copy(isExporting = false) }
                onReady(uri)
            }.onFailure {
                _cameraState.update {
                    it.copy(isExporting = false, statusMessage = "Error al exportar")
                }
            }
        }
    }

    fun prepareEditedExportUri(
        sourceFilePath: String,
        filter: RetroFilter,
        frame: NeonFrame,
        timestampEnabled: Boolean,
        timestampColorArgb: Long,
        stickers: List<PlacedSticker>,
        ratio: ExportRatio,
        onReady: (Uri) -> Unit
    ) {
        viewModelScope.launch {
            _cameraState.update { it.copy(isExporting = true) }
            val uri = withContext(Dispatchers.Default) {
                val raw = android.graphics.BitmapFactory.decodeFile(sourceFilePath) ?: return@withContext null
                val composed = RetroImageProcessor.composeFinalBitmap(
                    source = raw,
                    filter = filter,
                    frame = frame,
                    timestampEnabled = timestampEnabled,
                    timestampColorArgb = timestampColorArgb,
                    timestampMillis = System.currentTimeMillis(),
                    stickers = stickers,
                    isMirrored = false
                )
                raw.recycle()
                val prepared = mediaRepo.prepareBitmapShareUri(composed, ratio).getOrNull()
                composed.recycle()
                prepared
            }
            _cameraState.update { it.copy(isExporting = false) }
            if (uri != null) {
                onReady(uri)
            } else {
                showMessage("Error al exportar")
            }
        }
    }

    fun deletePhoto(photo: CapturedPhoto, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            mediaRepo.deleteCapturedPhoto(photo)
            if (_cameraState.value.lastCapturedPhoto?.id == photo.id) {
                _cameraState.update { it.copy(lastCapturedPhoto = null) }
            }
            refreshGallery()
            showMessage("Foto borrada")
            onDeleted()
        }
    }

    fun clearStatusMessage() {
        _cameraState.update { it.copy(statusMessage = null) }
    }

    private fun showMessage(msg: String) {
        _cameraState.update { it.copy(statusMessage = msg) }
    }
}
