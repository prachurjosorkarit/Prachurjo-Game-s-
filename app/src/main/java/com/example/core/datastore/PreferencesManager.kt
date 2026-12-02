package com.example.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prachurjoDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "prachurjo_games_prefs"
)

enum class GraphicsQuality(val label: String, val shadowAlpha: Float, val grainDetail: Int) {
    LOW("Low", 0.14f, 4),
    MEDIUM("Medium", 0.24f, 10),
    HIGH("High", 0.34f, 18),
    ULTRA("Ultra", 0.42f, 26),
    CUSTOM("Custom", 0.32f, 16)
}

enum class VirtualRoomPreset(val id: String, val label: String, val subtitle: String) {
    CLASSIC_WOOD("classic_wood", "Classic Wooden Room", "Warm walnut table & parlor glow"),
    MODERN_GAMING("modern_gaming", "Modern Gaming Room", "Sleek slate desk & cool studio rim"),
    LUXURY_HALL("luxury_hall", "Luxury Room", "Deep mahogany & gilded soft ambiance"),
    NATURE_RETREAT("nature_retreat", "Nature-Inspired Room", "Botanical sage & sunlit oak surface"),
    MINIMAL_WHITE("minimal_white", "Minimal White Room", "Gallery daylight & clean studio backdrop")
}

enum class BoardMaterialPreset(
    val id: String,
    val label: String,
    val lightHex: Long,
    val darkHex: Long,
    val frameHex: Long,
    val frameAccentHex: Long,
    val surfaceHex: Long
) {
    CLASSIC_BIRCH("classic_birch", "Classic Birch & Walnut", 0xFFF3DFC1, 0xFF8B5A2B, 0xFF3A2315, 0xFF5A3722, 0xFFF5DEC0),
    ROYAL_MARBLE("royal_marble", "Royal Marble", 0xFFF1F5F9, 0xFF475569, 0xFF1E293B, 0xFF334155, 0xFFF2F4F8),
    EMERALD_CLUB("emerald_club", "Emerald Tournament", 0xFFECFDF5, 0xFF1E6B52, 0xFF133A2E, 0xFF1D5242, 0xFFEDF4EC),
    ROSEWOOD_GOLD("rosewood_gold", "Rosewood Heritage", 0xFFF8E6D2, 0xFF6B2D26, 0xFF3B1512, 0xFF5D231E, 0xFFF3DAC2),
    OBSIDIAN_SLATE("obsidian_slate", "Obsidian Slate", 0xFFD8DEE9, 0xFF3B4252, 0xFF1B1F27, 0xFF2E3440, 0xFFE5E9F0),
    TEAK_CRAFT("teak_craft", "Warm Teak", 0xFFF6E3C5, 0xFF9C6635, 0xFF4A2E19, 0xFF6B4423, 0xFFF2D6AE)
}

enum class LightingPreset(val id: String, val label: String, val highlightAlpha: Float, val warmthTint: Long) {
    STUDIO_DAYLIGHT("studio_daylight", "Studio Daylight", 0.22f, 0xFFFFFFFF),
    WARM_PARLOR("warm_parlor", "Warm Parlor", 0.26f, 0xFFFFE4B5),
    COOL_GALLERY("cool_gallery", "Cool Gallery", 0.18f, 0xFFDCEEFF),
    DRAMATIC_SPOT("dramatic_spot", "Dramatic Spot", 0.34f, 0xFFFFF3D6)
}

enum class SoundPackPreset(val id: String, val label: String, val pitchMultiplier: Float, val warmth: Float) {
    CLASSIC_WOOD("classic_wood", "Classic Wood", 1.0f, 1.0f),
    STUDIO_CRISP("studio_crisp", "Studio Crisp", 1.15f, 0.8f),
    ROYAL_MARBLE("royal_marble", "Royal Marble", 1.28f, 0.65f),
    SOFT_ZEN("soft_zen", "Soft Zen", 0.86f, 1.2f)
}

enum class BackgroundMode(val id: String, val label: String) {
    THEME_DEFAULT("theme_default", "Theme Default"),
    BUILT_IN_WALLPAPER("wallpaper", "Built-in Wallpaper"),
    SOLID_COLOR("solid", "Solid Color"),
    GRADIENT("gradient", "Gradient"),
    GALLERY_PHOTO("gallery", "Photo Picker")
}

data class StudioPreferences(
    val activeThemeId: String = "premium_white",
    val favoriteThemeIds: Set<String> = emptySet(),
    val boardMaterialId: String = BoardMaterialPreset.CLASSIC_BIRCH.id,
    val boardSurfacePattern: String = "Classic",
    val tableAppearance: String = "Warm Walnut",
    val lightingPresetId: String = LightingPreset.WARM_PARLOR.id,
    val shadowQuality: Int = 2, // 0=Off, 1=Soft, 2=Realistic
    val backgroundModeId: String = BackgroundMode.THEME_DEFAULT.id,
    val backgroundWallpaperId: String = "classic_room",
    val backgroundSolidHex: Long = 0xFFF7F8FC,
    val backgroundGradientId: String = "sky_pearl",
    val backgroundGalleryUri: String = "",
    val backgroundFitMode: String = "Crop",
    val backgroundBlur: Boolean = false,
    val carromPieceStyle: String = "Classic Wood",
    val carromStrikerStyle: String = "Royal Crest",
    val chessPieceStyle: String = "Staunton Classic",
    val sixteenGutiPieceStyle: String = "Ivory & Ebony",
    val carromShowAimGuide: Boolean = true,
    val chessDefaultMinutes: Int = 10,
    val sixteenGutiMandatoryCapture: Boolean = false,
    val virtualRoomEnabled: Boolean = true,
    val virtualRoomId: String = VirtualRoomPreset.CLASSIC_WOOD.id,
    val defaultCamera3D: Boolean = true,
    val masterSoundEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.35f,
    val ambientVolume: Float = 0.30f,
    val carromVolume: Float = 0.90f,
    val chessVolume: Float = 0.85f,
    val sixteenGutiVolume: Float = 0.85f,
    val soundPackId: String = SoundPackPreset.CLASSIC_WOOD.id,
    val animationEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val particleEffectsEnabled: Boolean = true,
    val victoryAnimationEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val reducedMotion: Boolean = false,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val preferredFps: Int = 60,
    val batterySaver: Boolean = false,
    val languageCode: String = "en",
    val activeProfileId: Long = 1L,
    val completedDailyChallenges: Set<String> = emptySet()
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val ACTIVE_THEME = stringPreferencesKey("active_theme")
        val FAVORITE_THEMES = stringSetPreferencesKey("favorite_themes")
        val BOARD_MATERIAL = stringPreferencesKey("board_material")
        val BOARD_PATTERN = stringPreferencesKey("board_pattern")
        val TABLE_APPEARANCE = stringPreferencesKey("table_appearance")
        val LIGHTING_PRESET = stringPreferencesKey("lighting_preset")
        val SHADOW_QUALITY = intPreferencesKey("shadow_quality")
        val BG_MODE = stringPreferencesKey("bg_mode")
        val BG_WALLPAPER = stringPreferencesKey("bg_wallpaper")
        val BG_SOLID = longPreferencesKey("bg_solid")
        val BG_GRADIENT = stringPreferencesKey("bg_gradient")
        val BG_GALLERY_URI = stringPreferencesKey("bg_gallery_uri")
        val BG_FIT = stringPreferencesKey("bg_fit")
        val BG_BLUR = booleanPreferencesKey("bg_blur")
        val CARROM_PIECE = stringPreferencesKey("carrom_piece")
        val CARROM_STRIKER = stringPreferencesKey("carrom_striker")
        val CHESS_PIECE = stringPreferencesKey("chess_piece")
        val GUTI_PIECE = stringPreferencesKey("guti_piece")
        val CARROM_AIM_GUIDE = booleanPreferencesKey("carrom_aim_guide")
        val CHESS_DEFAULT_MIN = intPreferencesKey("chess_default_min")
        val GUTI_MANDATORY_CAPTURE = booleanPreferencesKey("guti_mandatory_capture")
        val VIRTUAL_ROOM_ENABLED = booleanPreferencesKey("virtual_room_enabled")
        val VIRTUAL_ROOM_ID = stringPreferencesKey("virtual_room_id")
        val DEFAULT_CAMERA_3D = booleanPreferencesKey("default_camera_3d")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SFX_VOL = floatPreferencesKey("sfx_vol")
        val MUSIC_VOL = floatPreferencesKey("music_vol")
        val AMBIENT_VOL = floatPreferencesKey("ambient_vol")
        val CARROM_VOL = floatPreferencesKey("carrom_vol")
        val CHESS_VOL = floatPreferencesKey("chess_vol")
        val GUTI_VOL = floatPreferencesKey("guti_vol")
        val SOUND_PACK = stringPreferencesKey("sound_pack")
        val ANIM_ENABLED = booleanPreferencesKey("anim_enabled")
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val PARTICLES = booleanPreferencesKey("particles")
        val VICTORY_ANIM = booleanPreferencesKey("victory_anim")
        val HAPTICS = booleanPreferencesKey("haptics")
        val VIBRATION = booleanPreferencesKey("vibration")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val GRAPHICS_QUALITY = stringPreferencesKey("graphics_quality")
        val PREFERRED_FPS = intPreferencesKey("preferred_fps")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val LANGUAGE = stringPreferencesKey("language")
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
        val COMPLETED_DAILY = stringSetPreferencesKey("completed_daily")
    }

    val preferencesFlow: Flow<StudioPreferences> = context.prachurjoDataStore.data.map { p ->
        val quality = p[Keys.GRAPHICS_QUALITY]?.let { name ->
            GraphicsQuality.entries.firstOrNull { it.name == name }
        } ?: GraphicsQuality.HIGH
        StudioPreferences(
            activeThemeId = p[Keys.ACTIVE_THEME] ?: "premium_white",
            favoriteThemeIds = p[Keys.FAVORITE_THEMES] ?: emptySet(),
            boardMaterialId = p[Keys.BOARD_MATERIAL] ?: BoardMaterialPreset.CLASSIC_BIRCH.id,
            boardSurfacePattern = p[Keys.BOARD_PATTERN] ?: "Classic",
            tableAppearance = p[Keys.TABLE_APPEARANCE] ?: "Warm Walnut",
            lightingPresetId = p[Keys.LIGHTING_PRESET] ?: LightingPreset.WARM_PARLOR.id,
            shadowQuality = p[Keys.SHADOW_QUALITY] ?: 2,
            backgroundModeId = p[Keys.BG_MODE] ?: BackgroundMode.THEME_DEFAULT.id,
            backgroundWallpaperId = p[Keys.BG_WALLPAPER] ?: "classic_room",
            backgroundSolidHex = p[Keys.BG_SOLID] ?: 0xFFF7F8FC,
            backgroundGradientId = p[Keys.BG_GRADIENT] ?: "sky_pearl",
            backgroundGalleryUri = p[Keys.BG_GALLERY_URI] ?: "",
            backgroundFitMode = p[Keys.BG_FIT] ?: "Crop",
            backgroundBlur = p[Keys.BG_BLUR] ?: false,
            carromPieceStyle = p[Keys.CARROM_PIECE] ?: "Classic Wood",
            carromStrikerStyle = p[Keys.CARROM_STRIKER] ?: "Royal Crest",
            chessPieceStyle = p[Keys.CHESS_PIECE] ?: "Staunton Classic",
            sixteenGutiPieceStyle = p[Keys.GUTI_PIECE] ?: "Ivory & Ebony",
            carromShowAimGuide = p[Keys.CARROM_AIM_GUIDE] ?: true,
            chessDefaultMinutes = p[Keys.CHESS_DEFAULT_MIN] ?: 10,
            sixteenGutiMandatoryCapture = p[Keys.GUTI_MANDATORY_CAPTURE] ?: false,
            virtualRoomEnabled = p[Keys.VIRTUAL_ROOM_ENABLED] ?: true,
            virtualRoomId = p[Keys.VIRTUAL_ROOM_ID] ?: VirtualRoomPreset.CLASSIC_WOOD.id,
            defaultCamera3D = p[Keys.DEFAULT_CAMERA_3D] ?: true,
            masterSoundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            sfxVolume = p[Keys.SFX_VOL] ?: 0.85f,
            musicVolume = p[Keys.MUSIC_VOL] ?: 0.35f,
            ambientVolume = p[Keys.AMBIENT_VOL] ?: 0.30f,
            carromVolume = p[Keys.CARROM_VOL] ?: 0.90f,
            chessVolume = p[Keys.CHESS_VOL] ?: 0.85f,
            sixteenGutiVolume = p[Keys.GUTI_VOL] ?: 0.85f,
            soundPackId = p[Keys.SOUND_PACK] ?: SoundPackPreset.CLASSIC_WOOD.id,
            animationEnabled = p[Keys.ANIM_ENABLED] ?: true,
            animationSpeed = p[Keys.ANIM_SPEED] ?: 1.0f,
            particleEffectsEnabled = p[Keys.PARTICLES] ?: true,
            victoryAnimationEnabled = p[Keys.VICTORY_ANIM] ?: true,
            hapticsEnabled = p[Keys.HAPTICS] ?: true,
            vibrationEnabled = p[Keys.VIBRATION] ?: true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            graphicsQuality = quality,
            preferredFps = p[Keys.PREFERRED_FPS] ?: 60,
            batterySaver = p[Keys.BATTERY_SAVER] ?: false,
            languageCode = p[Keys.LANGUAGE] ?: "en",
            activeProfileId = p[Keys.ACTIVE_PROFILE_ID] ?: 1L,
            completedDailyChallenges = p[Keys.COMPLETED_DAILY] ?: emptySet()
        )
    }

    suspend fun update(transform: (StudioPreferences) -> StudioPreferences) {
        context.prachurjoDataStore.edit { prefs ->
            val current = StudioPreferences(
                activeThemeId = prefs[Keys.ACTIVE_THEME] ?: "premium_white",
                favoriteThemeIds = prefs[Keys.FAVORITE_THEMES] ?: emptySet(),
                boardMaterialId = prefs[Keys.BOARD_MATERIAL] ?: BoardMaterialPreset.CLASSIC_BIRCH.id,
                boardSurfacePattern = prefs[Keys.BOARD_PATTERN] ?: "Classic",
                tableAppearance = prefs[Keys.TABLE_APPEARANCE] ?: "Warm Walnut",
                lightingPresetId = prefs[Keys.LIGHTING_PRESET] ?: LightingPreset.WARM_PARLOR.id,
                shadowQuality = prefs[Keys.SHADOW_QUALITY] ?: 2,
                backgroundModeId = prefs[Keys.BG_MODE] ?: BackgroundMode.THEME_DEFAULT.id,
                backgroundWallpaperId = prefs[Keys.BG_WALLPAPER] ?: "classic_room",
                backgroundSolidHex = prefs[Keys.BG_SOLID] ?: 0xFFF7F8FC,
                backgroundGradientId = prefs[Keys.BG_GRADIENT] ?: "sky_pearl",
                backgroundGalleryUri = prefs[Keys.BG_GALLERY_URI] ?: "",
                backgroundFitMode = prefs[Keys.BG_FIT] ?: "Crop",
                backgroundBlur = prefs[Keys.BG_BLUR] ?: false,
                carromPieceStyle = prefs[Keys.CARROM_PIECE] ?: "Classic Wood",
                carromStrikerStyle = prefs[Keys.CARROM_STRIKER] ?: "Royal Crest",
                chessPieceStyle = prefs[Keys.CHESS_PIECE] ?: "Staunton Classic",
                sixteenGutiPieceStyle = prefs[Keys.GUTI_PIECE] ?: "Ivory & Ebony",
                carromShowAimGuide = prefs[Keys.CARROM_AIM_GUIDE] ?: true,
                chessDefaultMinutes = prefs[Keys.CHESS_DEFAULT_MIN] ?: 10,
                sixteenGutiMandatoryCapture = prefs[Keys.GUTI_MANDATORY_CAPTURE] ?: false,
                virtualRoomEnabled = prefs[Keys.VIRTUAL_ROOM_ENABLED] ?: true,
                virtualRoomId = prefs[Keys.VIRTUAL_ROOM_ID] ?: VirtualRoomPreset.CLASSIC_WOOD.id,
                defaultCamera3D = prefs[Keys.DEFAULT_CAMERA_3D] ?: true,
                masterSoundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                sfxVolume = prefs[Keys.SFX_VOL] ?: 0.85f,
                musicVolume = prefs[Keys.MUSIC_VOL] ?: 0.35f,
                ambientVolume = prefs[Keys.AMBIENT_VOL] ?: 0.30f,
                carromVolume = prefs[Keys.CARROM_VOL] ?: 0.90f,
                chessVolume = prefs[Keys.CHESS_VOL] ?: 0.85f,
                sixteenGutiVolume = prefs[Keys.GUTI_VOL] ?: 0.85f,
                soundPackId = prefs[Keys.SOUND_PACK] ?: SoundPackPreset.CLASSIC_WOOD.id,
                animationEnabled = prefs[Keys.ANIM_ENABLED] ?: true,
                animationSpeed = prefs[Keys.ANIM_SPEED] ?: 1.0f,
                particleEffectsEnabled = prefs[Keys.PARTICLES] ?: true,
                victoryAnimationEnabled = prefs[Keys.VICTORY_ANIM] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
                reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
                graphicsQuality = prefs[Keys.GRAPHICS_QUALITY]?.let { n ->
                    GraphicsQuality.entries.firstOrNull { it.name == n }
                } ?: GraphicsQuality.HIGH,
                preferredFps = prefs[Keys.PREFERRED_FPS] ?: 60,
                batterySaver = prefs[Keys.BATTERY_SAVER] ?: false,
                languageCode = prefs[Keys.LANGUAGE] ?: "en",
                activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L,
                completedDailyChallenges = prefs[Keys.COMPLETED_DAILY] ?: emptySet()
            )
            val next = transform(current)
            prefs[Keys.ACTIVE_THEME] = next.activeThemeId
            prefs[Keys.FAVORITE_THEMES] = next.favoriteThemeIds
            prefs[Keys.BOARD_MATERIAL] = next.boardMaterialId
            prefs[Keys.BOARD_PATTERN] = next.boardSurfacePattern
            prefs[Keys.TABLE_APPEARANCE] = next.tableAppearance
            prefs[Keys.LIGHTING_PRESET] = next.lightingPresetId
            prefs[Keys.SHADOW_QUALITY] = next.shadowQuality
            prefs[Keys.BG_MODE] = next.backgroundModeId
            prefs[Keys.BG_WALLPAPER] = next.backgroundWallpaperId
            prefs[Keys.BG_SOLID] = next.backgroundSolidHex
            prefs[Keys.BG_GRADIENT] = next.backgroundGradientId
            prefs[Keys.BG_GALLERY_URI] = next.backgroundGalleryUri
            prefs[Keys.BG_FIT] = next.backgroundFitMode
            prefs[Keys.BG_BLUR] = next.backgroundBlur
            prefs[Keys.CARROM_PIECE] = next.carromPieceStyle
            prefs[Keys.CARROM_STRIKER] = next.carromStrikerStyle
            prefs[Keys.CHESS_PIECE] = next.chessPieceStyle
            prefs[Keys.GUTI_PIECE] = next.sixteenGutiPieceStyle
            prefs[Keys.CARROM_AIM_GUIDE] = next.carromShowAimGuide
            prefs[Keys.CHESS_DEFAULT_MIN] = next.chessDefaultMinutes
            prefs[Keys.GUTI_MANDATORY_CAPTURE] = next.sixteenGutiMandatoryCapture
            prefs[Keys.VIRTUAL_ROOM_ENABLED] = next.virtualRoomEnabled
            prefs[Keys.VIRTUAL_ROOM_ID] = next.virtualRoomId
            prefs[Keys.DEFAULT_CAMERA_3D] = next.defaultCamera3D
            prefs[Keys.SOUND_ENABLED] = next.masterSoundEnabled
            prefs[Keys.SFX_VOL] = next.sfxVolume
            prefs[Keys.MUSIC_VOL] = next.musicVolume
            prefs[Keys.AMBIENT_VOL] = next.ambientVolume
            prefs[Keys.CARROM_VOL] = next.carromVolume
            prefs[Keys.CHESS_VOL] = next.chessVolume
            prefs[Keys.GUTI_VOL] = next.sixteenGutiVolume
            prefs[Keys.SOUND_PACK] = next.soundPackId
            prefs[Keys.ANIM_ENABLED] = next.animationEnabled
            prefs[Keys.ANIM_SPEED] = next.animationSpeed
            prefs[Keys.PARTICLES] = next.particleEffectsEnabled
            prefs[Keys.VICTORY_ANIM] = next.victoryAnimationEnabled
            prefs[Keys.HAPTICS] = next.hapticsEnabled
            prefs[Keys.VIBRATION] = next.vibrationEnabled
            prefs[Keys.REDUCED_MOTION] = next.reducedMotion
            prefs[Keys.GRAPHICS_QUALITY] = next.graphicsQuality.name
            prefs[Keys.PREFERRED_FPS] = next.preferredFps
            prefs[Keys.BATTERY_SAVER] = next.batterySaver
            prefs[Keys.LANGUAGE] = next.languageCode
            prefs[Keys.ACTIVE_PROFILE_ID] = next.activeProfileId
            prefs[Keys.COMPLETED_DAILY] = next.completedDailyChallenges
        }
    }

    suspend fun resetAllCustomization() {
        update { current ->
            StudioPreferences(
                activeProfileId = current.activeProfileId,
                completedDailyChallenges = current.completedDailyChallenges,
                languageCode = current.languageCode
            )
        }
    }
}
