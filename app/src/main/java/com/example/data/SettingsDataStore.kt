package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.zugzwangDataStore by preferencesDataStore(name = "zugzwang_settings")

enum class BoardThemeOption(
    val id: String,
    val label: String,
    val lightSquareHex: Long,
    val darkSquareHex: Long
) {
    TOURNAMENT_OBSIDIAN("obsidian", "Tournament Obsidian", 0xFF474C57, 0xFF282B33),
    CLASSIC_WALNUT("walnut", "Classic Walnut", 0xFFD9C3A3, 0xFF8C6239),
    EMERALD_SLATE("emerald", "Emerald Slate", 0xFFDCE3D5, 0xFF4E7359),
    MIDNIGHT_NAVY("navy", "Midnight Navy", 0xFFC8D2DE, 0xFF3A4E66),
    HIGH_CONTRAST("contrast", "High Contrast Onyx", 0xFFF4EFE6, 0xFF141519),
    WARM_IVORY("ivory", "Warm Tournament Ivory", 0xFFEAE2D0, 0xFF6B5D4D);

    companion object {
        fun fromId(id: String): BoardThemeOption =
            entries.firstOrNull { it.id == id } ?: TOURNAMENT_OBSIDIAN
    }
}

enum class PieceSetOption(val id: String, val label: String) {
    CLASSIC("classic", "Classic Staunton"),
    MODERN_FLAT("modern", "Flat Geometric"),
    CRISP_OUTLINE("outline", "Engraved Outline");

    companion object {
        fun fromId(id: String): PieceSetOption =
            entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}

data class UserSettings(
    val boardTheme: BoardThemeOption = BoardThemeOption.TOURNAMENT_OBSIDIAN,
    val pieceSet: PieceSetOption = PieceSetOption.CLASSIC,
    val showCoordinates: Boolean = true,
    val animationSpeedMs: Int = 180,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.7f,
    val moveConfirmation: Boolean = false,
    val autoQueen: Boolean = false,
    val showLegalMovesInOpenPlay: Boolean = true,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val defaultEngineElo: Int = 2200,
    val blindfoldTtsEnabled: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val BOARD_THEME = stringPreferencesKey("board_theme")
        val PIECE_SET = stringPreferencesKey("piece_set")
        val SHOW_COORDS = booleanPreferencesKey("show_coords")
        val ANIM_SPEED = intPreferencesKey("anim_speed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val MOVE_CONFIRM = booleanPreferencesKey("move_confirm")
        val AUTO_QUEEN = booleanPreferencesKey("auto_queen")
        val SHOW_LEGAL = booleanPreferencesKey("show_legal")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ENGINE_ELO = intPreferencesKey("engine_elo")
        val BLINDFOLD_TTS = booleanPreferencesKey("blindfold_tts")
    }

    val settingsFlow: Flow<UserSettings> = context.zugzwangDataStore.data.map { prefs ->
        UserSettings(
            boardTheme = BoardThemeOption.fromId(prefs[Keys.BOARD_THEME] ?: BoardThemeOption.TOURNAMENT_OBSIDIAN.id),
            pieceSet = PieceSetOption.fromId(prefs[Keys.PIECE_SET] ?: PieceSetOption.CLASSIC.id),
            showCoordinates = prefs[Keys.SHOW_COORDS] ?: true,
            animationSpeedMs = prefs[Keys.ANIM_SPEED] ?: 180,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.7f,
            moveConfirmation = prefs[Keys.MOVE_CONFIRM] ?: false,
            autoQueen = prefs[Keys.AUTO_QUEEN] ?: false,
            showLegalMovesInOpenPlay = prefs[Keys.SHOW_LEGAL] ?: true,
            appThemeMode = AppThemeMode.entries.firstOrNull {
                it.name == prefs[Keys.THEME_MODE]
            } ?: AppThemeMode.DARK,
            defaultEngineElo = prefs[Keys.ENGINE_ELO] ?: 2200,
            blindfoldTtsEnabled = prefs[Keys.BLINDFOLD_TTS] ?: false
        )
    }

    suspend fun update(transform: (UserSettings) -> UserSettings) {
        context.zugzwangDataStore.edit { prefs ->
            val current = UserSettings(
                boardTheme = BoardThemeOption.fromId(prefs[Keys.BOARD_THEME] ?: BoardThemeOption.TOURNAMENT_OBSIDIAN.id),
                pieceSet = PieceSetOption.fromId(prefs[Keys.PIECE_SET] ?: PieceSetOption.CLASSIC.id),
                showCoordinates = prefs[Keys.SHOW_COORDS] ?: true,
                animationSpeedMs = prefs[Keys.ANIM_SPEED] ?: 180,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.7f,
                moveConfirmation = prefs[Keys.MOVE_CONFIRM] ?: false,
                autoQueen = prefs[Keys.AUTO_QUEEN] ?: false,
                showLegalMovesInOpenPlay = prefs[Keys.SHOW_LEGAL] ?: true,
                appThemeMode = AppThemeMode.entries.firstOrNull {
                    it.name == prefs[Keys.THEME_MODE]
                } ?: AppThemeMode.DARK,
                defaultEngineElo = prefs[Keys.ENGINE_ELO] ?: 2200,
                blindfoldTtsEnabled = prefs[Keys.BLINDFOLD_TTS] ?: false
            )
            val next = transform(current)
            prefs[Keys.BOARD_THEME] = next.boardTheme.id
            prefs[Keys.PIECE_SET] = next.pieceSet.id
            prefs[Keys.SHOW_COORDS] = next.showCoordinates
            prefs[Keys.ANIM_SPEED] = next.animationSpeedMs
            prefs[Keys.SOUND_ENABLED] = next.soundEnabled
            prefs[Keys.SOUND_VOLUME] = next.soundVolume
            prefs[Keys.MOVE_CONFIRM] = next.moveConfirmation
            prefs[Keys.AUTO_QUEEN] = next.autoQueen
            prefs[Keys.SHOW_LEGAL] = next.showLegalMovesInOpenPlay
            prefs[Keys.THEME_MODE] = next.appThemeMode.name
            prefs[Keys.ENGINE_ELO] = next.defaultEngineElo
            prefs[Keys.BLINDFOLD_TTS] = next.blindfoldTtsEnabled
        }
    }
}
