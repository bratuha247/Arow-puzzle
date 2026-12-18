package com.example.domain

/**
 * Lives regeneration and anti-clock-manipulation rules.
 *
 * - Starting & max lives: 5
 * - Regeneration rate: 1 life every 30 minutes
 * - Worlds 1–2 (levels 1–200): Forgiving — blocked taps never cost a life
 * - Worlds 3+ (levels 201+): Strict — blocked taps cost 1 life
 * - Clock guard: tracks max observed wall-clock + boot-relative elapsedRealtime anchor
 *   so setting the device clock backward cannot farm free lives, while normal reboots
 *   continue regenerating cleanly.
 */
object LivesManager {
    const val MAX_LIVES = 5
    const val REGEN_INTERVAL_MS = 30L * 60L * 1000L // 30 minutes
    const val REFILL_ONE_LIFE_COST = 80
    const val HINT_COST = 40
    const val DAILY_LOGIN_BASE_REWARD = 60

    data class RegenSnapshot(
        val lives: Int,
        val lastRegenWallMs: Long,
        val lastRegenElapsedMs: Long,
        val lastMaxWallMs: Long,
    )

    data class RegenResult(
        val snapshot: RegenSnapshot,
        val state: LivesState,
        val changed: Boolean,
        val clockRollbackDetected: Boolean,
    )

    fun doesBlockedTapCostLife(worldId: Int, isDailyChallenge: Boolean): Boolean {
        if (isDailyChallenge) return false
        return worldId >= 3
    }

    fun evaluate(
        current: RegenSnapshot,
        nowWallMs: Long,
        nowElapsedMs: Long,
    ): RegenResult {
        val safeLives = current.lives.coerceIn(0, MAX_LIVES)
        val clockRollback = current.lastMaxWallMs > 0L && nowWallMs + 60_000L < current.lastMaxWallMs
        val effectiveMaxWall = maxOf(current.lastMaxWallMs, nowWallMs)

        if (safeLives >= MAX_LIVES) {
            val next = RegenSnapshot(
                lives = MAX_LIVES,
                lastRegenWallMs = effectiveMaxWall,
                lastRegenElapsedMs = nowElapsedMs,
                lastMaxWallMs = effectiveMaxWall,
            )
            return RegenResult(
                snapshot = next,
                state = LivesState(lives = MAX_LIVES, maxLives = MAX_LIVES, msUntilNextLife = 0L),
                changed = safeLives != current.lives || current.lastMaxWallMs != effectiveMaxWall,
                clockRollbackDetected = clockRollback,
            )
        }

        // Compute elapsed time using monotonic clock when in the same boot session,
        // falling back to non-negative wall clock delta across reboots.
        val sameBoot = current.lastRegenElapsedMs > 0L && nowElapsedMs >= current.lastRegenElapsedMs
        val elapsedMs = when {
            clockRollback && sameBoot -> (nowElapsedMs - current.lastRegenElapsedMs).coerceAtLeast(0L)
            clockRollback -> 0L
            current.lastRegenWallMs <= 0L -> 0L
            else -> {
                val wallDelta = (nowWallMs - current.lastRegenWallMs).coerceAtLeast(0L)
                if (sameBoot) {
                    val monoDelta = (nowElapsedMs - current.lastRegenElapsedMs).coerceAtLeast(0L)
                    // Prefer the smaller delta if wall clock was jumped dramatically forward
                    if (wallDelta > monoDelta + 120_000L) monoDelta else wallDelta
                } else {
                    wallDelta
                }
            }
        }

        val gained = (elapsedMs / REGEN_INTERVAL_MS).toInt()
        val updatedLives = (safeLives + gained).coerceAtMost(MAX_LIVES)
        val remainderMs = if (updatedLives >= MAX_LIVES) 0L else elapsedMs % REGEN_INTERVAL_MS
        val msUntilNext = if (updatedLives >= MAX_LIVES) 0L else REGEN_INTERVAL_MS - remainderMs

        val newRegenWall = when {
            updatedLives >= MAX_LIVES -> effectiveMaxWall
            gained > 0 -> effectiveMaxWall - remainderMs
            current.lastRegenWallMs <= 0L -> effectiveMaxWall
            else -> current.lastRegenWallMs
        }
        val newRegenElapsed = when {
            updatedLives >= MAX_LIVES -> nowElapsedMs
            gained > 0 -> (nowElapsedMs - remainderMs).coerceAtLeast(0L)
            current.lastRegenElapsedMs <= 0L -> nowElapsedMs
            else -> current.lastRegenElapsedMs
        }

        val next = RegenSnapshot(
            lives = updatedLives,
            lastRegenWallMs = newRegenWall,
            lastRegenElapsedMs = newRegenElapsed,
            lastMaxWallMs = effectiveMaxWall,
        )

        return RegenResult(
            snapshot = next,
            state = LivesState(lives = updatedLives, maxLives = MAX_LIVES, msUntilNextLife = msUntilNext),
            changed = updatedLives != current.lives || gained > 0 || current.lastMaxWallMs != effectiveMaxWall,
            clockRollbackDetected = clockRollback,
        )
    }

    fun consumeLife(current: RegenSnapshot, nowWallMs: Long, nowElapsedMs: Long): RegenSnapshot {
        val evaluated = evaluate(current, nowWallMs, nowElapsedMs).snapshot
        if (evaluated.lives <= 0) return evaluated
        val wasFull = evaluated.lives >= MAX_LIVES
        return evaluated.copy(
            lives = evaluated.lives - 1,
            lastRegenWallMs = if (wasFull) maxOf(evaluated.lastMaxWallMs, nowWallMs) else evaluated.lastRegenWallMs,
            lastRegenElapsedMs = if (wasFull) nowElapsedMs else evaluated.lastRegenElapsedMs,
            lastMaxWallMs = maxOf(evaluated.lastMaxWallMs, nowWallMs),
        )
    }

    fun grantLives(current: RegenSnapshot, amount: Int, nowWallMs: Long, nowElapsedMs: Long): RegenSnapshot {
        val evaluated = evaluate(current, nowWallMs, nowElapsedMs).snapshot
        val updated = (evaluated.lives + amount).coerceIn(0, MAX_LIVES)
        return evaluated.copy(
            lives = updated,
            lastRegenWallMs = if (updated >= MAX_LIVES) maxOf(evaluated.lastMaxWallMs, nowWallMs) else evaluated.lastRegenWallMs,
            lastRegenElapsedMs = if (updated >= MAX_LIVES) nowElapsedMs else evaluated.lastRegenElapsedMs,
            lastMaxWallMs = maxOf(evaluated.lastMaxWallMs, nowWallMs),
        )
    }
}
