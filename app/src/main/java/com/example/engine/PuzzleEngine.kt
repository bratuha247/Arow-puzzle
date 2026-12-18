package com.example.engine

import com.example.domain.ArrowCell
import com.example.domain.Direction
import com.example.domain.LevelData

sealed interface RaycastResult {
    data object Clear : RaycastResult
    data class Blocked(val blockingArrow: ArrowCell) : RaycastResult
}

/**
 * Pure Kotlin puzzle rules, raycast collision checker, solver, and star calculator.
 * Zero Android dependencies for fast JVM verification.
 */
object PuzzleEngine {

    /**
     * Checks whether [arrow] has a completely unobstructed straight-line path
     * toward the board exit in its pointing direction.
     */
    fun checkPath(
        arrow: ArrowCell,
        remainingArrows: Collection<ArrowCell>,
        rows: Int,
        cols: Int,
    ): RaycastResult {
        var r = arrow.row + arrow.direction.dy
        var c = arrow.col + arrow.direction.dx

        // Index active positions efficiently when checking repeatedly via board map overload
        while (r in 0 until rows && c in 0 until cols) {
            val blocker = remainingArrows.firstOrNull {
                it.id != arrow.id && it.row == r && it.col == c
            }
            if (blocker != null) {
                return RaycastResult.Blocked(blocker)
            }
            r += arrow.direction.dy
            c += arrow.direction.dx
        }
        return RaycastResult.Clear
    }

    /**
     * Fast raycast using pre-indexed occupancy grid.
     */
    fun checkPathIndexed(
        arrow: ArrowCell,
        grid: Array<Array<ArrowCell?>>,
        rows: Int,
        cols: Int,
    ): RaycastResult {
        var r = arrow.row + arrow.direction.dy
        var c = arrow.col + arrow.direction.dx
        while (r in 0 until rows && c in 0 until cols) {
            val blocker = grid[r][c]
            if (blocker != null && blocker.id != arrow.id) {
                return RaycastResult.Blocked(blocker)
            }
            r += arrow.direction.dy
            c += arrow.direction.dx
        }
        return RaycastResult.Clear
    }

    /**
     * Returns all arrows that can currently exit unobstructed.
     */
    fun findClearableArrows(
        remainingArrows: List<ArrowCell>,
        rows: Int,
        cols: Int,
    ): List<ArrowCell> {
        val grid = Array(rows) { arrayOfNulls<ArrowCell>(cols) }
        for (a in remainingArrows) {
            if (a.row in 0 until rows && a.col in 0 until cols) {
                grid[a.row][a.col] = a
            }
        }
        return remainingArrows.filter { checkPathIndexed(it, grid, rows, cols) is RaycastResult.Clear }
    }

    /**
     * Returns the best arrow to highlight as a hint (preferring arrows whose removal
     * unblocks the most other arrows).
     */
    fun findBestHint(
        remainingArrows: List<ArrowCell>,
        rows: Int,
        cols: Int,
    ): ArrowCell? {
        if (remainingArrows.isEmpty()) return null
        val grid = Array(rows) { arrayOfNulls<ArrowCell>(cols) }
        for (a in remainingArrows) {
            if (a.row in 0 until rows && a.col in 0 until cols) {
                grid[a.row][a.col] = a
            }
        }
        val clearable = remainingArrows.filter {
            checkPathIndexed(it, grid, rows, cols) is RaycastResult.Clear
        }
        if (clearable.isEmpty()) return null
        if (clearable.size == 1) return clearable.first()

        var bestArrow = clearable.first()
        var bestUnlocked = -1
        for (candidate in clearable) {
            grid[candidate.row][candidate.col] = null
            var unlockedCount = 0
            for (other in remainingArrows) {
                if (other.id == candidate.id) continue
                if (checkPathIndexed(other, grid, rows, cols) is RaycastResult.Clear) {
                    unlockedCount++
                }
            }
            grid[candidate.row][candidate.col] = candidate
            if (unlockedCount > bestUnlocked) {
                bestUnlocked = unlockedCount
                bestArrow = candidate
            }
        }
        return bestArrow
    }

    /**
     * Verifies forward solvability by greedily peeling clearable arrows until empty.
     * In arrow-clearing games, removing a clear arrow is strictly monotonic (never
     * creates a new obstruction), so greedy peeling is BOTH sound and complete!
     */
    fun validateSolvable(level: LevelData): Boolean {
        if (level.arrows.isEmpty()) return false
        val seenPositions = HashSet<Long>()
        val grid = Array(level.rows) { arrayOfNulls<ArrowCell>(level.cols) }
        for (arrow in level.arrows) {
            if (arrow.row !in 0 until level.rows || arrow.col !in 0 until level.cols) return false
            val key = LevelData.cellKey(arrow.row, arrow.col)
            if (!seenPositions.add(key)) return false
            if (!level.isCellActive(arrow.row, arrow.col)) return false
            grid[arrow.row][arrow.col] = arrow
        }

        val remaining = level.arrows.toMutableList()
        while (remaining.isNotEmpty()) {
            val idx = remaining.indexOfFirst {
                checkPathIndexed(it, grid, level.rows, level.cols) is RaycastResult.Clear
            }
            if (idx < 0) return false
            val removed = remaining.removeAt(idx)
            grid[removed.row][removed.col] = null
        }
        return true
    }

    /**
     * Computes a compact canonical layout fingerprint for uniqueness verification.
     */
    fun fingerprint(level: LevelData): String {
        val sb = StringBuilder()
        sb.append(level.rows).append('x').append(level.cols).append(':').append(level.shape.ordinal).append('|')
        level.arrows
            .sortedWith(compareBy<ArrowCell> { it.row }.thenBy { it.col })
            .forEach { sb.append(it.row).append(',').append(it.col).append(it.direction.code).append(';') }
        return sb.toString()
    }

    /**
     * Calculates star rating based on blocked tap mistakes during the level.
     */
    fun calculateStars(mistakes: Int): Int = when {
        mistakes == 0 -> 3
        mistakes <= 2 -> 2
        else -> 1
    }
}
