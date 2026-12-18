package com.example.domain

import androidx.compose.ui.graphics.Color

enum class Direction(val dx: Int, val dy: Int, val code: Char, val degrees: Float) {
    UP(0, -1, 'U', 0f),
    RIGHT(1, 0, 'R', 90f),
    DOWN(0, 1, 'D', 180f),
    LEFT(-1, 0, 'L', 270f);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }

    companion object {
        fun fromCode(c: Char): Direction = entries.firstOrNull { it.code == c } ?: UP
    }
}

enum class BoardShape(val label: String) {
    RECTANGLE("Classic"),
    DIAMOND("Diamond"),
    CROSS("Cross"),
    RING("Ring"),
    OCTAGON("Octagon"),
    HOURGLASS("Hourglass"),
    FRAME("Frame"),
    STAIRS("Steps"),
    CHAMBER("Chamber"),
    PORTAL("Portal"),
}

enum class DifficultyBand(val label: String, val levelRange: IntRange) {
    BEGINNER("Beginner", 1..50),
    EASY("Easy", 51..150),
    NORMAL("Normal", 151..300),
    INTERMEDIATE("Intermediate", 301..500),
    HARD("Hard", 501..700),
    EXPERT("Expert", 701..900),
    MASTER("Master", 901..1000);

    companion object {
        fun forLevel(levelId: Int): DifficultyBand =
            entries.firstOrNull { levelId in it.levelRange } ?: MASTER
    }
}

data class ArrowCell(
    val id: Int,
    val row: Int,
    val col: Int,
    val direction: Direction,
    val accentIndex: Int = 0,
)

data class LevelData(
    val id: Int,
    val worldId: Int,
    val rows: Int,
    val cols: Int,
    val shape: BoardShape,
    val difficulty: DifficultyBand,
    val difficultyScore: Int,
    val coinReward: Int,
    val arrows: List<ArrowCell>,
    val activeMask: Set<Long>,
    val isDaily: Boolean = false,
    val dailyDateKey: String? = null,
) {
    val parMoves: Int get() = arrows.size

    fun isCellActive(row: Int, col: Int): Boolean {
        if (row !in 0 until rows || col !in 0 until cols) return false
        return activeMask.contains(cellKey(row, col))
    }

    companion object {
        fun cellKey(row: Int, col: Int): Long = (row.toLong() shl 16) or (col.toLong() and 0xFFFFL)
    }
}

data class WorldInfo(
    val id: Int,
    val name: String,
    val tagline: String,
    val startLevel: Int,
    val endLevel: Int,
    val bgTop: Color,
    val bgBottom: Color,
    val primary: Color,
    val secondary: Color,
    val boardSurface: Color,
    val motif: String,
) {
    val levelRange: IntRange get() = startLevel..endLevel
    val strictLives: Boolean get() = id >= 3
}

enum class CosmeticCategory(val label: String) {
    ARROW_SKIN("Arrows"),
    BOARD_THEME("Boards"),
    BACKGROUND("Worlds"),
    PARTICLE_EFFECT("Particles"),
    SPECIAL_FX("FX"),
}

data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val category: CosmeticCategory,
    val price: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val styleCode: Int,
    val isDefault: Boolean = false,
)

enum class AchievementCategory(val label: String) {
    PROGRESS("Levels"),
    MASTERY("Skill"),
    WORLDS("Worlds"),
    DAILY("Daily"),
    COLLECTOR("Shop"),
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val target: Int,
    val coinReward: Int,
    val iconKey: String,
)

data class PlayerStatsSnapshot(
    val totalLevelsCompleted: Int = 0,
    val totalArrowsCleared: Int = 0,
    val totalStars: Int = 0,
    val perfectLevels: Int = 0,
    val highestLevelUnlocked: Int = 1,
    val worldsCompleted: Int = 0,
    val maxCombo: Int = 0,
    val dailyChallengesCompleted: Int = 0,
    val dailyStreak: Int = 0,
    val ownedCosmeticsCount: Int = 5,
    val coinsEarnedTotal: Int = 0,
    val hintsUsedTotal: Int = 0,
    val levelCompletedIds: Set<Int> = emptySet(),
    val worldCompletedCounts: Map<Int, Int> = emptyMap(),
)

data class LivesState(
    val lives: Int,
    val maxLives: Int = LivesManager.MAX_LIVES,
    val msUntilNextLife: Long = 0L,
) {
    val isFull: Boolean get() = lives >= maxLives
    val canPlay: Boolean get() = lives > 0

    fun formattedCountdown(): String {
        if (isFull || msUntilNextLife <= 0L) return "FULL"
        val totalSeconds = (msUntilNextLife / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d".format(minutes, seconds)
    }
}
