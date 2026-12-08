package com.example.model

enum class CameraFormat(val id: String, val label: String, val widthRatio: Int, val heightRatio: Int) {
    TIKTOK_4_13("4_13", "4:13", 4, 13),
    PORTRAIT_9_16("9_16", "9:16", 9, 16),
    PORTRAIT_3_4("3_4", "3:4", 3, 4);

    val aspectRatio: Float get() = widthRatio.toFloat() / heightRatio.toFloat()
}

enum class RetroFilter(val id: String, val label: String) {
    NONE("none", "Normal"),
    TIKTOK_GLOW("tiktok_glow", "TikTok Glow"),
    Y2K_DIGICAM("y2k_digicam", "Digicam '03"),
    NEON_CITY("neon_city", "Ciudad Neón"),
    MATRIX_GREEN("matrix_green", "Matrix '99"),
    VHS_90S("vhs_90s", "VHS Retro"),
    CYBER_CHROME("cyber_chrome", "Cromo"),
    WARM_FLASH("warm_flash", "Flash 2000");

    companion object {
        fun fromId(id: String): RetroFilter = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class NeonFrame(val id: String, val label: String) {
    NONE("none", "Sin Marco"),
    NEON_CITY_GLOW("neon_city_glow", "Neón"),
    CYBER_HUD_2000("cyber_hud_2000", "Esquinas"),
    VHS_REC_FRAME("vhs_rec_frame", "REC"),
    ACID_BORDER("acid_border", "Láser"),
    CHROME_PIXEL("chrome_pixel", "Cromo");

    companion object {
        fun fromId(id: String): NeonFrame = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class RingLightPreset(val label: String, val colorArgb: Long) {
    NEON_GREEN("Neón", 0xFF39FF14),
    EMERALD("Esmeralda", 0xFF00FF87),
    COOL_WHITE("Blanco", 0xFFFFFFFF),
    WARM_GLOW("Cálido", 0xFFFFDFB0),
    CYBER_CYAN("Cian", 0xFF00F0FF),
    Y2K_PINK("Rosa", 0xFFFF3EC9),
    ACID_LIME("Lima", 0xFFB4FF39),
    NEON_VIOLET("Lila", 0xFFB967FF)
}

enum class TimestampColorPreset(val label: String, val colorArgb: Long) {
    NEON_GREEN("Verde", 0xFF39FF14),
    RETRO_AMBER("Ámbar", 0xFFFF9E1B),
    CYBER_CYAN("Cian", 0xFF00F0FF),
    CHROME_WHITE("Blanco", 0xFFF2FFF5)
}

enum class BackgroundPreset(val id: String, val label: String) {
    NEON_CITY("neon_city", "Ciudad"),
    Y2K_GRID("y2k_grid", "Grid Y2K"),
    LIQUID_CHROME("liquid_chrome", "Cromo"),
    MIDNIGHT_SCAN("midnight_scan", "Oscuro"),
    CUSTOM_PHOTO("custom_photo", "Tu Foto");

    companion object {
        fun fromId(id: String): BackgroundPreset = entries.firstOrNull { it.id == id } ?: NEON_CITY
    }
}

enum class BuiltInSticker(val id: String, val label: String) {
    CYBER_STAR("cyber_star", "Estrella"),
    NEON_HEART("neon_heart", "Corazón"),
    ALIEN_Y2K("alien_y2k", "Alien"),
    Y2K_BADGE("y2k_badge", "Y2K"),
    NEON_BUTTERFLY("neon_butterfly", "Mariposa"),
    CHROME_DISC("chrome_disc", "CD");

    companion object {
        fun fromId(id: String): BuiltInSticker? = entries.firstOrNull { it.id == id }
    }
}

enum class ExportRatio(val label: String, val widthRatio: Int, val heightRatio: Int) {
    ORIGINAL("Original", 0, 0),
    TIKTOK_4_13("4:13 TikTok", 4, 13),
    STORY_9_16("9:16 Reels/TikTok", 9, 16),
    FEED_4_5("4:5 Instagram", 4, 5),
    SQUARE_1_1("1:1 Cuadrado", 1, 1)
}

data class PlacedSticker(
    val instanceId: String,
    val builtInSticker: BuiltInSticker? = null,
    val importedFilePath: String? = null,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.5f,
    val scale: Float = 1.0f,
    val rotationDeg: Float = 0f
)

data class ImportedSticker(
    val id: String,
    val filePath: String,
    val createdAt: Long
)

data class CapturedPhoto(
    val id: String,
    val filePath: String,
    val timestampMillis: Long,
    val sizeBytes: Long
)

data class AppPreferences(
    val backgroundPreset: BackgroundPreset = BackgroundPreset.NEON_CITY,
    val customBackgroundPath: String? = null,
    val ringLightEnabled: Boolean = true,
    val ringLightColorArgb: Long = RingLightPreset.NEON_GREEN.colorArgb,
    val ringLightIntensity: Float = 0.78f,
    val timestampEnabled: Boolean = true,
    val timestampColorArgb: Long = TimestampColorPreset.NEON_GREEN.colorArgb,
    val welcomeName: String = "pdaniel"
)
