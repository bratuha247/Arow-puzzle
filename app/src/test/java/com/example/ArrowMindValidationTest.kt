package com.example

import com.example.ads.AdMobConfig
import com.example.ads.InterstitialPolicy
import com.example.domain.AchievementCatalog
import com.example.domain.ArrowCell
import com.example.domain.CosmeticCategory
import com.example.domain.Direction
import com.example.domain.LevelData
import com.example.domain.LivesManager
import com.example.domain.ShopCatalog
import com.example.domain.WorldCatalog
import com.example.engine.LevelGenerator
import com.example.engine.LevelRepository
import com.example.engine.PuzzleEngine
import com.example.engine.RaycastResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ArrowMindValidationTest {

    @Test
    fun `validate all 1000 levels unique solvable and export asset json`() {
        val levels = LevelGenerator.generateAllLevels()
        assertEquals(1000, levels.size)

        val fingerprints = HashSet<String>(1200)
        for (level in levels) {
            assertTrue("Level ${level.id} must have arrows", level.arrows.isNotEmpty())
            assertTrue("Level ${level.id} worldId in 1..10", level.worldId in 1..10)
            assertTrue(
                "Level ${level.id} must be solvable",
                PuzzleEngine.validateSolvable(level),
            )
            val fp = PuzzleEngine.fingerprint(level)
            assertTrue("Level ${level.id} must have a unique layout", fingerprints.add(fp))
        }

        // Round-trip compact JSON asset verification & export
        val json = LevelGenerator.serializeToJson(levels)
        val parsed = LevelRepository.parseCompactJson(json)
        assertEquals("Round-trip parsed levels must be 1000", 1000, parsed.size)
        for (i in 0 until 1000) {
            assertEquals(levels[i].id, parsed[i].id)
            assertEquals(levels[i].arrows.size, parsed[i].arrows.size)
            assertTrue(PuzzleEngine.validateSolvable(parsed[i]))
        }

        // Persist verified dataset to app/src/main/assets/levels_1000.json if missing or outdated
        val assetFile = File("src/main/assets/${LevelRepository.ASSET_FILE}")
        assetFile.parentFile?.mkdirs()
        assetFile.writeText(json)
        assertTrue("Asset file written", assetFile.exists() && assetFile.length() > 50_000L)
    }

    @Test
    fun `raycast collision works accurately in all four directions`() {
        val upClear = ArrowCell(1, 1, 1, Direction.UP)
        val downBlocker = ArrowCell(2, 2, 1, Direction.DOWN)
        val leftClear = ArrowCell(3, 1, 0, Direction.LEFT)
        val rightBlocked = ArrowCell(4, 1, 0, Direction.RIGHT)
        val all = listOf(upClear, downBlocker, leftClear, rightBlocked)

        assertTrue(PuzzleEngine.checkPath(upClear, listOf(upClear, downBlocker), 4, 4) is RaycastResult.Clear)
        assertTrue(PuzzleEngine.checkPath(downBlocker, listOf(upClear, downBlocker), 4, 4) is RaycastResult.Clear)
        assertTrue(PuzzleEngine.checkPath(leftClear, all, 4, 4) is RaycastResult.Clear)

        val blocked = PuzzleEngine.checkPath(rightBlocked, listOf(rightBlocked, upClear), 4, 4)
        assertTrue(blocked is RaycastResult.Blocked)
        assertEquals(upClear.id, (blocked as RaycastResult.Blocked).blockingArrow.id)

        // Check UP blocked by arrow above it
        val lower = ArrowCell(10, 2, 1, Direction.UP)
        val upper = ArrowCell(11, 0, 1, Direction.RIGHT)
        val upBlocked = PuzzleEngine.checkPath(lower, listOf(lower, upper), 4, 4)
        assertTrue(upBlocked is RaycastResult.Blocked)
        assertEquals(upper.id, (upBlocked as RaycastResult.Blocked).blockingArrow.id)
    }

    @Test
    fun `lives regeneration and clock rollback guard`() {
        val startWall = 1_000_000_000L
        val startMono = 100_000L
        val initial = LivesManager.RegenSnapshot(
            lives = 2,
            lastRegenWallMs = startWall,
            lastRegenElapsedMs = startMono,
            lastMaxWallMs = startWall,
        )

        // After 30 min -> +1 life
        val after30 = LivesManager.evaluate(
            initial,
            nowWallMs = startWall + LivesManager.REGEN_INTERVAL_MS,
            nowElapsedMs = startMono + LivesManager.REGEN_INTERVAL_MS,
        )
        assertEquals(3, after30.state.lives)

        // After 5 hours -> capped at 5
        val after5h = LivesManager.evaluate(
            initial,
            nowWallMs = startWall + LivesManager.REGEN_INTERVAL_MS * 10,
            nowElapsedMs = startMono + LivesManager.REGEN_INTERVAL_MS * 10,
        )
        assertEquals(LivesManager.MAX_LIVES, after5h.state.lives)
        assertTrue(after5h.state.isFull)

        // Backward clock jump should NOT grant free lives
        val rollback = LivesManager.evaluate(
            initial,
            nowWallMs = startWall - 5_000_000L,
            nowElapsedMs = startMono + 10_000L,
        )
        assertTrue(rollback.clockRollbackDetected)
        assertEquals(2, rollback.state.lives)

        // Forgiving early worlds (1-2) vs strict World 3+
        assertFalse(LivesManager.doesBlockedTapCostLife(worldId = 1, isDailyChallenge = false))
        assertFalse(LivesManager.doesBlockedTapCostLife(worldId = 2, isDailyChallenge = false))
        assertTrue(LivesManager.doesBlockedTapCostLife(worldId = 3, isDailyChallenge = false))
        assertTrue(LivesManager.doesBlockedTapCostLife(worldId = 10, isDailyChallenge = false))
        assertFalse(LivesManager.doesBlockedTapCostLife(worldId = 5, isDailyChallenge = true))
    }

    @Test
    fun `interstitial frequency cap enforces every 3 levels and cooldown`() {
        val now = 10_000_000L
        assertFalse(InterstitialPolicy.shouldShowInterstitial(0, 0L, now, true))
        assertFalse(InterstitialPolicy.shouldShowInterstitial(1, 0L, now, true))
        assertFalse(InterstitialPolicy.shouldShowInterstitial(2, 0L, now, true))
        assertTrue(InterstitialPolicy.shouldShowInterstitial(3, 0L, now, true))
        assertFalse(InterstitialPolicy.shouldShowInterstitial(3, now - 10_000L, now, true))
        assertTrue(
            InterstitialPolicy.shouldShowInterstitial(
                6,
                now - AdMobConfig.INTERSTITIAL_COOLDOWN_MS - 1000L,
                now,
                true,
            ),
        )
        assertFalse(InterstitialPolicy.shouldShowInterstitial(6, 0L, now, false))
    }

    @Test
    fun `catalog requirements verified`() {
        assertEquals(10, WorldCatalog.worlds.size)
        assertEquals(20, ShopCatalog.itemsByCategory(CosmeticCategory.ARROW_SKIN).size)
        assertEquals(10, ShopCatalog.itemsByCategory(CosmeticCategory.BOARD_THEME).size)
        assertEquals(10, ShopCatalog.itemsByCategory(CosmeticCategory.BACKGROUND).size)
        assertEquals(10, ShopCatalog.itemsByCategory(CosmeticCategory.PARTICLE_EFFECT).size)
        assertEquals(10, ShopCatalog.itemsByCategory(CosmeticCategory.SPECIAL_FX).size)
        assertTrue("Must have at least 40 achievements", AchievementCatalog.all.size >= 40)

        // Daily challenges across 30 days must all be solvable and distinct
        val dailyFps = HashSet<String>()
        for (day in 1..30) {
            val d = LevelGenerator.generateDailyLevel("2026-12-%02d".format(day))
            assertTrue("Daily day $day must be solvable", PuzzleEngine.validateSolvable(d))
            dailyFps.add(PuzzleEngine.fingerprint(d))
        }
        assertEquals(30, dailyFps.size)
    }
}
