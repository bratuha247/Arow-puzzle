package com.example.engine

import com.example.domain.ArrowCell
import com.example.domain.BoardShape
import com.example.domain.DifficultyBand
import com.example.domain.Direction
import com.example.domain.LevelData
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic level generator for all 1,000 unique solvable ArrowMind levels
 * plus daily offline challenge puzzles.
 *
 * Uses reverse-peeling construction biased toward pointing *into* previously
 * cleared lanes on higher difficulty levels, creating deep dependency chains
 * while mathematically guaranteeing 100% solvability.
 */
object LevelGenerator {

    fun generateAllLevels(): List<LevelData> {
        val levels = ArrayList<LevelData>(1000)
        val usedFingerprints = HashSet<String>(1200)

        for (id in 1..1000) {
            var level = generateLevel(levelId = id, attempt = 0)
            var fp = PuzzleEngine.fingerprint(level)
            var attempt = 1
            while ((!PuzzleEngine.validateSolvable(level) || !usedFingerprints.add(fp)) && attempt < 40) {
                level = generateLevel(levelId = id, attempt = attempt)
                fp = PuzzleEngine.fingerprint(level)
                attempt++
            }
            levels.add(level)
        }
        return levels
    }

    fun generateLevel(levelId: Int, attempt: Int = 0): LevelData {
        val worldId = ((levelId - 1) / 100 + 1).coerceIn(1, 10)
        val band = DifficultyBand.forLevel(levelId)
        val seed = (levelId.toLong() * 7919L) + (attempt.toLong() * 104729L) + 20261218L
        val rng = Random(seed)

        val (rows, cols) = dimensionsFor(levelId, rng)
        val shape = shapeFor(levelId, worldId, rows, cols)
        val mask = buildShapeMask(shape, rows, cols)
        val targetFillRatio = fillRatioFor(levelId, band)
        val maxCells = mask.size
        val targetArrowCount = (maxCells * targetFillRatio).toInt()
            .coerceIn(minOf(4, maxCells), maxCells)

        // Carve symmetrical or organic empty pockets on higher boards for visual interest
        val selectedCells = selectCells(mask, rows, cols, targetArrowCount, levelId, rng)
        val arrows = buildDependencyArrows(
            cells = selectedCells,
            rows = rows,
            cols = cols,
            dependencyBias = dependencyBiasFor(band, levelId),
            rng = rng,
        )

        val initialClearable = PuzzleEngine.findClearableArrows(arrows, rows, cols).size
        val difficultyScore = (
            arrows.size * 10 +
                ((arrows.size - initialClearable).coerceAtLeast(0) * 6) +
                (worldId * 18) +
                shape.ordinal * 4
            ).coerceAtLeast(10)

        val coinReward = 20 + (worldId * 5) + (arrows.size / 3).coerceAtMost(25)

        return LevelData(
            id = levelId,
            worldId = worldId,
            rows = rows,
            cols = cols,
            shape = shape,
            difficulty = band,
            difficultyScore = difficultyScore,
            coinReward = coinReward,
            arrows = arrows,
            activeMask = mask,
        )
    }

    /**
     * Generates a unique deterministic offline daily challenge puzzle for [dateKey] (YYYY-MM-DD).
     */
    fun generateDailyLevel(dateKey: String): LevelData {
        var hash = 1125899906842597L
        for (ch in dateKey) {
            hash = 31L * hash + ch.code.toLong()
        }
        val rng = Random(hash)
        val rows = rng.nextInt(6, 9)
        val cols = rng.nextInt(5, 8)
        val shapes = listOf(
            BoardShape.DIAMOND,
            BoardShape.OCTAGON,
            BoardShape.RING,
            BoardShape.CROSS,
            BoardShape.FRAME,
            BoardShape.CHAMBER,
            BoardShape.HOURGLASS,
        )
        val shape = shapes[rng.nextInt(shapes.size)]
        val mask = buildShapeMask(shape, rows, cols)
        val targetCount = (mask.size * 0.85f).toInt().coerceAtLeast(minOf(10, mask.size))
        val selected = selectCells(mask, rows, cols, targetCount, 350, rng)
        val arrows = buildDependencyArrows(
            cells = selected,
            rows = rows,
            cols = cols,
            dependencyBias = 0.78f,
            rng = rng,
        )
        val worldId = ((abs(hash) % 10L).toInt() + 1)
        return LevelData(
            id = 10_000 + (abs(hash) % 10_000L).toInt(),
            worldId = worldId,
            rows = rows,
            cols = cols,
            shape = shape,
            difficulty = DifficultyBand.INTERMEDIATE,
            difficultyScore = arrows.size * 14,
            coinReward = 120,
            arrows = arrows,
            activeMask = mask,
            isDaily = true,
            dailyDateKey = dateKey,
        )
    }

    private fun dimensionsFor(levelId: Int, rng: Random): Pair<Int, Int> {
        val base = when {
            levelId <= 10 -> 3 to 3
            levelId <= 25 -> 4 to 3
            levelId <= 50 -> 4 to 4
            levelId <= 100 -> if (levelId % 3 == 0) 5 to 4 else 4 to 4
            levelId <= 150 -> if (levelId % 2 == 0) 5 to 5 else 5 to 4
            levelId <= 250 -> if (levelId % 3 == 0) 6 to 5 else 5 to 5
            levelId <= 350 -> 6 to 5
            levelId <= 450 -> if (levelId % 2 == 0) 6 to 6 else 6 to 5
            levelId <= 550 -> if (levelId % 3 == 0) 7 to 5 else 6 to 6
            levelId <= 700 -> if (levelId % 2 == 0) 7 to 6 else 6 to 6
            levelId <= 850 -> if (levelId % 3 == 0) 8 to 6 else 7 to 6
            else -> if (levelId % 2 == 0) 8 to 7 else 7 to 7
        }
        val jitter = if (levelId > 50 && rng.nextInt(5) == 0) 1 else 0
        val rows = (base.first + jitter).coerceIn(3, 8)
        val cols = base.second.coerceIn(3, 7)
        return rows to cols
    }

    private fun shapeFor(levelId: Int, worldId: Int, rows: Int, cols: Int): BoardShape {
        if (levelId <= 15) return BoardShape.RECTANGLE
        if (rows < 5 || cols < 4) {
            return if (levelId % 4 == 0 && rows >= 4 && cols >= 4) BoardShape.OCTAGON else BoardShape.RECTANGLE
        }
        val pool = when (worldId) {
            1 -> listOf(BoardShape.RECTANGLE, BoardShape.OCTAGON, BoardShape.DIAMOND)
            2 -> listOf(BoardShape.RECTANGLE, BoardShape.DIAMOND, BoardShape.RING, BoardShape.STAIRS)
            3 -> listOf(BoardShape.DIAMOND, BoardShape.CROSS, BoardShape.OCTAGON, BoardShape.FRAME)
            4 -> listOf(BoardShape.HOURGLASS, BoardShape.RECTANGLE, BoardShape.STAIRS, BoardShape.CHAMBER)
            5 -> listOf(BoardShape.FRAME, BoardShape.CROSS, BoardShape.RING, BoardShape.PORTAL)
            6 -> listOf(BoardShape.DIAMOND, BoardShape.OCTAGON, BoardShape.PORTAL, BoardShape.FRAME)
            7 -> listOf(BoardShape.CHAMBER, BoardShape.RING, BoardShape.STAIRS, BoardShape.CROSS)
            8 -> listOf(BoardShape.HOURGLASS, BoardShape.FRAME, BoardShape.PORTAL, BoardShape.DIAMOND)
            9 -> listOf(BoardShape.PORTAL, BoardShape.RING, BoardShape.OCTAGON, BoardShape.CHAMBER)
            else -> BoardShape.entries
        }
        return pool[(levelId * 3 + worldId) % pool.size]
    }

    private fun fillRatioFor(levelId: Int, band: DifficultyBand): Float {
        if (levelId <= 5) return 0.56f
        return when (band) {
            DifficultyBand.BEGINNER -> 0.68f
            DifficultyBand.EASY -> 0.76f
            DifficultyBand.NORMAL -> 0.80f
            DifficultyBand.INTERMEDIATE -> 0.84f
            DifficultyBand.HARD -> 0.88f
            DifficultyBand.EXPERT -> 0.92f
            DifficultyBand.MASTER -> 0.95f
        }
    }

    private fun dependencyBiasFor(band: DifficultyBand, levelId: Int): Float {
        if (levelId <= 10) return 0.25f
        return when (band) {
            DifficultyBand.BEGINNER -> 0.42f
            DifficultyBand.EASY -> 0.58f
            DifficultyBand.NORMAL -> 0.68f
            DifficultyBand.INTERMEDIATE -> 0.76f
            DifficultyBand.HARD -> 0.83f
            DifficultyBand.EXPERT -> 0.88f
            DifficultyBand.MASTER -> 0.92f
        }
    }

    fun buildShapeMask(shape: BoardShape, rows: Int, cols: Int): Set<Long> {
        val cells = LinkedHashSet<Long>()
        val centerR = (rows - 1) / 2.0
        val centerC = (cols - 1) / 2.0

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val keep = when (shape) {
                    BoardShape.RECTANGLE -> true
                    BoardShape.OCTAGON -> {
                        val isCorner = (r == 0 || r == rows - 1) && (c == 0 || c == cols - 1)
                        !isCorner
                    }
                    BoardShape.DIAMOND -> {
                        val nr = if (centerR == 0.0) 0.0 else abs(r - centerR) / (centerR + 0.35)
                        val nc = if (centerC == 0.0) 0.0 else abs(c - centerC) / (centerC + 0.35)
                        nr + nc <= 1.28
                    }
                    BoardShape.CROSS -> {
                        val inRowBand = abs(r - centerR) <= (rows * 0.28)
                        val inColBand = abs(c - centerC) <= (cols * 0.28)
                        inRowBand || inColBand
                    }
                    BoardShape.RING -> {
                        val inner = r in 1 until (rows - 1) && c in 1 until (cols - 1) &&
                            abs(r - centerR) < 0.75 && abs(c - centerC) < 0.75
                        !inner
                    }
                    BoardShape.FRAME -> {
                        val isHole = r in 2 until (rows - 2) && c in 2 until (cols - 2)
                        !isHole && !((r == 0 || r == rows - 1) && (c == 0 || c == cols - 1) && rows >= 6 && cols >= 6)
                    }
                    BoardShape.HOURGLASS -> {
                        val distFromMid = abs(r - centerR)
                        val narrow = distFromMid < 0.7 && (c == 0 || c == cols - 1)
                        !narrow
                    }
                    BoardShape.STAIRS -> {
                        val topRightCut = r == 0 && c == cols - 1
                        val bottomLeftCut = r == rows - 1 && c == 0
                        val extraCut = rows >= 6 && cols >= 5 && ((r == 0 && c == cols - 2) || (r == rows - 1 && c == 1))
                        !(topRightCut || bottomLeftCut || extraCut)
                    }
                    BoardShape.CHAMBER -> {
                        val midRow = rows / 2
                        val pillar = (r == midRow && (c == 0 || c == cols - 1)) ||
                            (rows >= 7 && (r == 1 || r == rows - 2) && c == cols / 2)
                        !pillar
                    }
                    BoardShape.PORTAL -> {
                        val corners = (r == 0 || r == rows - 1) && (c == 0 || c == cols - 1)
                        val centerGap = rows >= 6 && cols >= 5 &&
                            abs(r - centerR) < 0.55 && abs(c - centerC) < 0.55
                        !(corners || centerGap)
                    }
                }
                if (keep) {
                    cells.add(LevelData.cellKey(r, c))
                }
            }
        }
        // Fallback safety so a mask is never empty
        if (cells.isEmpty()) {
            for (r in 0 until rows) {
                for (c in 0 until cols) cells.add(LevelData.cellKey(r, c))
            }
        }
        return cells
    }

    private fun selectCells(
        mask: Set<Long>,
        rows: Int,
        cols: Int,
        targetCount: Int,
        levelId: Int,
        rng: Random,
    ): List<Pair<Int, Int>> {
        val all = mask.map { key ->
            val r = (key shr 16).toInt()
            val c = (key and 0xFFFFL).toInt()
            r to c
        }
        if (targetCount >= all.size) return all

        // Prefer balanced placement around center for lower fill counts
        val centerR = (rows - 1) / 2.0
        val centerC = (cols - 1) / 2.0
        val pool = all.toMutableList()
        val chosen = ArrayList<Pair<Int, Int>>(targetCount)
        val symmetric = levelId % 2 == 0 && targetCount >= 6

        if (symmetric) {
            pool.shuffle(rng)
            val added = HashSet<Long>()
            for ((r, c) in pool) {
                if (chosen.size >= targetCount) break
                val key = LevelData.cellKey(r, c)
                if (key in added) continue
                chosen.add(r to c)
                added.add(key)

                val mr = (rows - 1) - r
                val mc = (cols - 1) - c
                val mKey = LevelData.cellKey(mr, mc)
                if (chosen.size < targetCount && mKey in mask && mKey !in added) {
                    chosen.add(mr to mc)
                    added.add(mKey)
                }
            }
            return chosen
        }

        // Organic weighted selection favoring connected central formations
        // Precompute random keys before sorting so comparator stays strictly transitive
        val weighted = all
            .map { pos ->
                val dist = abs(pos.first - centerR) + abs(pos.second - centerC)
                pos to (dist * 0.65 + rng.nextDouble() * 2.2)
            }
            .sortedBy { it.second }
            .map { it.first }
        return weighted.take(targetCount)
    }

    /**
     * Reverse-peeling construction:
     * Iteratively picks an unplaced cell that currently has at least one clear ray
     * to the board edge. Assigns it a direction (preferring directions that cross
     * already-removed cells to build real unlock dependencies!).
     *
     * Guaranteed solvable for every configuration.
     */
    private fun buildDependencyArrows(
        cells: List<Pair<Int, Int>>,
        rows: Int,
        cols: Int,
        dependencyBias: Float,
        rng: Random,
    ): List<ArrowCell> {
        val occupied = Array(rows) { BooleanArray(cols) }
        val removed = Array(rows) { BooleanArray(cols) }
        val remaining = cells.toMutableList()
        for ((r, c) in remaining) occupied[r][c] = true

        val placed = ArrayList<ArrowCell>(cells.size)
        var nextId = 1

        while (remaining.isNotEmpty()) {
            // Find all cells with at least one unobstructed ray to the border
            val candidates = ArrayList<Pair<Pair<Int, Int>, List<Pair<Direction, Int>>>>()
            for (pos in remaining) {
                val (r, c) = pos
                val validDirs = ArrayList<Pair<Direction, Int>>(4)
                for (dir in Direction.entries) {
                    var cr = r + dir.dy
                    var cc = c + dir.dx
                    var blocked = false
                    var crossedRemoved = 0
                    while (cr in 0 until rows && cc in 0 until cols) {
                        if (occupied[cr][cc]) {
                            blocked = true
                            break
                        }
                        if (removed[cr][cc]) crossedRemoved++
                        cr += dir.dy
                        cc += dir.dx
                    }
                    if (!blocked) {
                        validDirs.add(dir to crossedRemoved)
                    }
                }
                if (validDirs.isNotEmpty()) {
                    candidates.add(pos to validDirs)
                }
            }

            // Pick a candidate: slightly prefer cells pointing through removed cells
            // so the player encounters layered chain dependencies.
            val picked = if (candidates.size > 1 && rng.nextFloat() < dependencyBias) {
                val weighted = candidates
                    .map { cand -> cand to (cand.second.maxOf { it.second } * 2 + rng.nextInt(3)) }
                    .sortedByDescending { it.second }
                    .map { it.first }
                val topSlice = maxOf(1, weighted.size / 3)
                weighted[rng.nextInt(topSlice)]
            } else {
                candidates[rng.nextInt(candidates.size)]
            }

            val (pos, validDirs) = picked
            val chosenDir = if (rng.nextFloat() < dependencyBias) {
                val maxCross = validDirs.maxOf { it.second }
                val bestDirs = validDirs.filter { it.second == maxCross }
                bestDirs[rng.nextInt(bestDirs.size)].first
            } else {
                validDirs[rng.nextInt(validDirs.size)].first
            }

            occupied[pos.first][pos.second] = false
            removed[pos.first][pos.second] = true
            remaining.remove(pos)

            placed.add(
                ArrowCell(
                    id = nextId++,
                    row = pos.first,
                    col = pos.second,
                    direction = chosenDir,
                    accentIndex = (pos.first + pos.second + chosenDir.ordinal) % 4,
                ),
            )
        }

        return placed.sortedWith(compareBy<ArrowCell> { it.row }.thenBy { it.col })
            .mapIndexed { index, arrow -> arrow.copy(id = index + 1) }
    }

    /**
     * Compact JSON serializer for bundling all 1,000 verified levels in assets/levels_1000.json.
     */
    fun serializeToJson(levels: List<LevelData>): String {
        val sb = StringBuilder(levels.size * 180)
        sb.append("{\"v\":1,\"levels\":[")
        levels.forEachIndexed { idx, level ->
            if (idx > 0) sb.append(',')
            sb.append("{\"id\":").append(level.id)
                .append(",\"w\":").append(level.worldId)
                .append(",\"r\":").append(level.rows)
                .append(",\"c\":").append(level.cols)
                .append(",\"s\":").append(level.shape.ordinal)
                .append(",\"d\":").append(level.difficultyScore)
                .append(",\"rw\":").append(level.coinReward)
                .append(",\"m\":\"")
            val maskSorted = level.activeMask.sorted()
            maskSorted.forEachIndexed { mIdx, key ->
                if (mIdx > 0) sb.append('.')
                val r = (key shr 16).toInt()
                val c = (key and 0xFFFFL).toInt()
                sb.append(r).append('_').append(c)
            }
            sb.append("\",\"a\":\"")
            level.arrows.forEachIndexed { aIdx, arrow ->
                if (aIdx > 0) sb.append('.')
                sb.append(arrow.row).append('_').append(arrow.col).append(arrow.direction.code)
            }
            sb.append("\"}")
        }
        sb.append("]}")
        return sb.toString()
    }
}
