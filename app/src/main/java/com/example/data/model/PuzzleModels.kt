package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CatAnimalsColor
import com.example.ui.theme.CatCartoonColor
import com.example.ui.theme.CatCosmosColor
import com.example.ui.theme.CatNatureColor
import com.example.ui.theme.CatWorldColor

enum class PuzzleCategory(
    @StringRes val labelRes: Int,
    val accent: Color,
) {
    NATURE(R.string.cat_nature, CatNatureColor),
    COSMOS(R.string.cat_cosmos, CatCosmosColor),
    CARTOON(R.string.cat_cartoon, CatCartoonColor),
    ANIMALS(R.string.cat_animals, CatAnimalsColor),
    WORLD(R.string.cat_world, CatWorldColor),
}

enum class DifficultyTier(
    @StringRes val labelRes: Int,
    val color: Color,
) {
    EASY(R.string.diff_easy, Color(0xFF21966B)),
    MEDIUM(R.string.diff_medium, Color(0xFF1E7BC4)),
    HARD(R.string.diff_hard, Color(0xFFE0851B)),
    EXPERT(R.string.diff_expert, Color(0xFFD64550)),
    LEGEND(R.string.diff_legend, Color(0xFF7B3FE4)),
}

data class PuzzleLevel(
    val id: Int,
    val title: String,
    val category: PuzzleCategory,
    val difficulty: DifficultyTier,
    val rows: Int,
    val cols: Int,
    val rotationEnabled: Boolean,
    val seed: Long,
    val variantIndex: Int, // 0..19 within its category
    @DrawableRes val bundledDrawableRes: Int? = null,
    val photoQuery: String = "",
    val rewardCoins: Int = 25,
    val parSeconds: Int = 90,
) {
    val pieceCount: Int get() = rows * cols
}

data class LevelProgress(
    val levelId: Int,
    val isCompleted: Boolean = false,
    val stars: Int = 0,
    val bestTimeSeconds: Int? = null,
    val bestMoves: Int? = null,
    val completedAtMillis: Long = 0L,
    val savedPieceCount: Int = 0,
    val savedPlacedCount: Int = 0,
    val savedElapsedSeconds: Int = 0,
    val hasActiveSave: Boolean = false,
)

data class JigsawPiece(
    val id: Int,
    val row: Int,
    val col: Int,
    // Edge tabs: 0 = flat border, 1 = outward tab, -1 = inward blank
    val topTab: Int,
    val rightTab: Int,
    val bottomTab: Int,
    val leftTab: Int,
    // Current normalized position inside board coordinate space [0..1] when placed or floating
    val boardX: Float = 0f,
    val boardY: Float = 0f,
    val isPlaced: Boolean = false,
    val isInTray: Boolean = true,
    // Rotation step: 0 = upright (0°), 1 = 90°, 2 = 180°, 3 = 270°
    val rotationQuarter: Int = 0,
    val zOrder: Int = 0,
) {
    val isEdgePiece: Boolean
        get() = topTab == 0 || rightTab == 0 || bottomTab == 0 || leftTab == 0
}

data class AppSettings(
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val ghostPreviewDefault: Boolean = true,
    val darkTheme: Boolean = false,
    val unlockAllPreview: Boolean = false,
    val coins: Int = 120,
    val musicVolumePercent: Int = 50,
    val selectedMusicId: String = "auto",
)
