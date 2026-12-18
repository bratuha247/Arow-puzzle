package com.example.domain

/**
 * 42 distinct achievements with clear progress tracking and coin rewards.
 */
object AchievementCatalog {
    val all: List<AchievementDef> = listOf(
        // Progress (12)
        AchievementDef("ach_first_arrow", "First Arrow", "Launch your very first arrow off the board", AchievementCategory.PROGRESS, 1, 25, "arrow"),
        AchievementDef("ach_first_win", "First Victory", "Complete Level 1", AchievementCategory.PROGRESS, 1, 50, "trophy"),
        AchievementDef("ach_lvl_5", "Getting Started", "Complete 5 levels", AchievementCategory.PROGRESS, 5, 60, "bolt"),
        AchievementDef("ach_lvl_10", "10 Levels Cleared", "Complete 10 levels", AchievementCategory.PROGRESS, 10, 100, "flag"),
        AchievementDef("ach_lvl_25", "Quarter Century", "Complete 25 levels", AchievementCategory.PROGRESS, 25, 150, "flag"),
        AchievementDef("ach_lvl_50", "Halfway Hero", "Complete 50 levels", AchievementCategory.PROGRESS, 50, 250, "medal"),
        AchievementDef("ach_lvl_100", "Century Solver", "Complete 100 levels", AchievementCategory.PROGRESS, 100, 400, "crown"),
        AchievementDef("ach_lvl_200", "Dual World Master", "Complete 200 levels", AchievementCategory.PROGRESS, 200, 500, "crown"),
        AchievementDef("ach_lvl_300", "Pathfinder Elite", "Complete 300 levels", AchievementCategory.PROGRESS, 300, 650, "diamond"),
        AchievementDef("ach_lvl_500", "Grand Tactician", "Complete 500 levels", AchievementCategory.PROGRESS, 500, 900, "diamond"),
        AchievementDef("ach_lvl_750", "Puzzle Legend", "Complete 750 levels", AchievementCategory.PROGRESS, 750, 1200, "star"),
        AchievementDef("ach_lvl_1000", "Master Solver", "Complete all 1,000 levels", AchievementCategory.PROGRESS, 1000, 2500, "crown"),

        // Mastery & Arrows (10)
        AchievementDef("ach_arrows_50", "Quick Draw", "Clear 50 arrows total", AchievementCategory.MASTERY, 50, 60, "arrow"),
        AchievementDef("ach_arrows_250", "Arrow Sweeper", "Clear 250 arrows total", AchievementCategory.MASTERY, 250, 120, "arrow"),
        AchievementDef("ach_arrows_1000", "Thousand Flights", "Clear 1,000 arrows total", AchievementCategory.MASTERY, 1000, 300, "bolt"),
        AchievementDef("ach_arrows_5000", "Storm of Arrows", "Clear 5,000 arrows total", AchievementCategory.MASTERY, 5000, 700, "bolt"),
        AchievementDef("ach_perfect_1", "Perfect Puzzle", "Clear a level with zero blocked taps", AchievementCategory.MASTERY, 1, 50, "spark"),
        AchievementDef("ach_perfect_10", "Sharp Mind", "Achieve 10 perfect levels", AchievementCategory.MASTERY, 10, 150, "spark"),
        AchievementDef("ach_perfect_50", "Flawless Flow", "Achieve 50 perfect levels", AchievementCategory.MASTERY, 50, 400, "spark"),
        AchievementDef("ach_combo_5", "Chain Starter", "Clear 5 arrows in a row without mistakes", AchievementCategory.MASTERY, 5, 75, "flame"),
        AchievementDef("ach_combo_12", "Unstoppable Flow", "Hit a 12-arrow clear combo", AchievementCategory.MASTERY, 12, 180, "flame"),
        AchievementDef("ach_stars_100", "Star Collector", "Earn 100 total stars", AchievementCategory.MASTERY, 100, 250, "star"),

        // Worlds (10)
        AchievementDef("ach_world_1", "Valley Wanderer", "Finish Green Valley (100/100)", AchievementCategory.WORLDS, 100, 350, "world"),
        AchievementDef("ach_world_2", "Ocean Voyager", "Finish Blue Ocean (100/100)", AchievementCategory.WORLDS, 100, 400, "world"),
        AchievementDef("ach_world_3", "Crystal Climber", "Finish Crystal Mountains (100/100)", AchievementCategory.WORLDS, 100, 450, "world"),
        AchievementDef("ach_world_4", "Dune Sovereign", "Finish Desert Kingdom (100/100)", AchievementCategory.WORLDS, 100, 500, "world"),
        AchievementDef("ach_world_5", "Neon Phantom", "Finish Neon City (100/100)", AchievementCategory.WORLDS, 100, 550, "world"),
        AchievementDef("ach_world_6", "Frost Pioneer", "Finish Frozen Planet (100/100)", AchievementCategory.WORLDS, 100, 600, "world"),
        AchievementDef("ach_world_7", "Forest Sage", "Finish Magic Forest (100/100)", AchievementCategory.WORLDS, 100, 650, "world"),
        AchievementDef("ach_world_8", "Magma Champion", "Finish Lava Kingdom (100/100)", AchievementCategory.WORLDS, 100, 700, "world"),
        AchievementDef("ach_world_9", "Galaxy Navigator", "Finish Cosmic Galaxy (100/100)", AchievementCategory.WORLDS, 100, 800, "world"),
        AchievementDef("ach_world_10", "Dimension Ascendant", "Finish Ultimate Dimension (100/100)", AchievementCategory.WORLDS, 100, 1200, "crown"),

        // Daily (5)
        AchievementDef("ach_daily_1", "Daily Challenger", "Complete your first daily challenge", AchievementCategory.DAILY, 1, 75, "calendar"),
        AchievementDef("ach_daily_7", "Daily Champion", "Complete 7 daily challenges", AchievementCategory.DAILY, 7, 250, "calendar"),
        AchievementDef("ach_daily_30", "Monthly Devotion", "Complete 30 daily challenges", AchievementCategory.DAILY, 30, 800, "calendar"),
        AchievementDef("ach_streak_3", "3-Day Spark", "Reach a 3-day daily streak", AchievementCategory.DAILY, 3, 120, "flame"),
        AchievementDef("ach_streak_7", "Week on Fire", "Reach a 7-day daily streak", AchievementCategory.DAILY, 7, 300, "flame"),

        // Shop & Explorer (5)
        AchievementDef("ach_shop_1", "Fresh Look", "Unlock your first shop item", AchievementCategory.COLLECTOR, 6, 80, "shop"),
        AchievementDef("ach_shop_5", "Style Curator", "Own 10 cosmetic items total", AchievementCategory.COLLECTOR, 10, 180, "shop"),
        AchievementDef("ach_shop_15", "Gallery Collector", "Own 20 cosmetic items total", AchievementCategory.COLLECTOR, 20, 400, "shop"),
        AchievementDef("ach_coins_1000", "Treasure Seeker", "Earn 1,000 lifetime coins", AchievementCategory.COLLECTOR, 1000, 200, "coin"),
        AchievementDef("ach_world_explorer", "World Explorer", "Unlock World 3 (Crystal Mountains)", AchievementCategory.COLLECTOR, 201, 250, "world"),
    )

    fun progressFor(def: AchievementDef, stats: PlayerStatsSnapshot): Int {
        val raw = when (def.id) {
            "ach_first_arrow" -> stats.totalArrowsCleared
            "ach_first_win", "ach_lvl_5", "ach_lvl_10", "ach_lvl_25", "ach_lvl_50",
            "ach_lvl_100", "ach_lvl_200", "ach_lvl_300", "ach_lvl_500", "ach_lvl_750", "ach_lvl_1000",
            -> stats.totalLevelsCompleted

            "ach_arrows_50", "ach_arrows_250", "ach_arrows_1000", "ach_arrows_5000" -> stats.totalArrowsCleared
            "ach_perfect_1", "ach_perfect_10", "ach_perfect_50" -> stats.perfectLevels
            "ach_combo_5", "ach_combo_12" -> stats.maxCombo
            "ach_stars_100" -> stats.totalStars

            "ach_world_1" -> stats.worldCompletedCounts[1] ?: 0
            "ach_world_2" -> stats.worldCompletedCounts[2] ?: 0
            "ach_world_3" -> stats.worldCompletedCounts[3] ?: 0
            "ach_world_4" -> stats.worldCompletedCounts[4] ?: 0
            "ach_world_5" -> stats.worldCompletedCounts[5] ?: 0
            "ach_world_6" -> stats.worldCompletedCounts[6] ?: 0
            "ach_world_7" -> stats.worldCompletedCounts[7] ?: 0
            "ach_world_8" -> stats.worldCompletedCounts[8] ?: 0
            "ach_world_9" -> stats.worldCompletedCounts[9] ?: 0
            "ach_world_10" -> stats.worldCompletedCounts[10] ?: 0

            "ach_daily_1", "ach_daily_7", "ach_daily_30" -> stats.dailyChallengesCompleted
            "ach_streak_3", "ach_streak_7" -> stats.dailyStreak
            "ach_shop_1", "ach_shop_5", "ach_shop_15" -> stats.ownedCosmeticsCount
            "ach_coins_1000" -> stats.coinsEarnedTotal
            "ach_world_explorer" -> stats.highestLevelUnlocked
            else -> 0
        }
        return raw.coerceIn(0, def.target)
    }
}
