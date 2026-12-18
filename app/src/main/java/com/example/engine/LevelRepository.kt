package com.example.engine

import android.content.Context
import com.example.domain.ArrowCell
import com.example.domain.BoardShape
import com.example.domain.DifficultyBand
import com.example.domain.Direction
import com.example.domain.LevelData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Loads the pre-generated, solver-verified 1,000 levels from assets/levels_1000.json
 * completely offline using a fast zero-dependency parser.
 */
class LevelRepository(private val context: Context?) {
    @Volatile
    private var cachedLevels: List<LevelData>? = null

    suspend fun getAllLevels(): List<LevelData> {
        cachedLevels?.let { return it }
        return withContext(Dispatchers.Default) {
            cachedLevels?.let { return@withContext it }
            val loaded = loadFromAssetsOrGenerate()
            cachedLevels = loaded
            loaded
        }
    }

    suspend fun getLevel(levelId: Int): LevelData {
        val all = getAllLevels()
        return all.getOrNull(levelId - 1) ?: all.first()
    }

    fun getDailyLevel(dateKey: String): LevelData = LevelGenerator.generateDailyLevel(dateKey)

    private fun loadFromAssetsOrGenerate(): List<LevelData> {
        val ctx = context ?: return LevelGenerator.generateAllLevels()
        return try {
            val raw = ctx.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            val parsed = parseCompactJson(raw)
            if (parsed.size == 1000) parsed else LevelGenerator.generateAllLevels()
        } catch (_: Throwable) {
            LevelGenerator.generateAllLevels()
        }
    }

    companion object {
        const val ASSET_FILE = "levels_1000.json"

        private val LEVEL_REGEX = Regex(
            """\{"id":(\d+),"w":(\d+),"r":(\d+),"c":(\d+),"s":(\d+),"d":(\d+),"rw":(\d+),"m":"([^"]+)","a":"([^"]+)"\}""",
        )

        fun parseCompactJson(json: String): List<LevelData> {
            val result = ArrayList<LevelData>(1000)
            for (match in LEVEL_REGEX.findAll(json)) {
                val id = match.groupValues[1].toInt()
                val worldId = match.groupValues[2].toInt()
                val rows = match.groupValues[3].toInt()
                val cols = match.groupValues[4].toInt()
                val shapeOrd = match.groupValues[5].toInt().coerceIn(0, BoardShape.entries.lastIndex)
                val diffScore = match.groupValues[6].toInt()
                val coinReward = match.groupValues[7].toInt()
                val maskRaw = match.groupValues[8]
                val arrowsRaw = match.groupValues[9]

                val mask = HashSet<Long>()
                for (token in maskRaw.split('.')) {
                    val u = token.indexOf('_')
                    if (u > 0) {
                        val r = token.substring(0, u).toInt()
                        val c = token.substring(u + 1).toInt()
                        mask.add(LevelData.cellKey(r, c))
                    }
                }

                val arrows = ArrayList<ArrowCell>()
                var arrowId = 1
                for (token in arrowsRaw.split('.')) {
                    val u = token.indexOf('_')
                    if (u > 0 && token.length > u + 2) {
                        val r = token.substring(0, u).toInt()
                        val dirCode = token.last()
                        val c = token.substring(u + 1, token.length - 1).toInt()
                        val dir = Direction.fromCode(dirCode)
                        arrows.add(
                            ArrowCell(
                                id = arrowId++,
                                row = r,
                                col = c,
                                direction = dir,
                                accentIndex = (r + c + dir.ordinal) % 4,
                            ),
                        )
                    }
                }

                result.add(
                    LevelData(
                        id = id,
                        worldId = worldId,
                        rows = rows,
                        cols = cols,
                        shape = BoardShape.entries[shapeOrd],
                        difficulty = DifficultyBand.forLevel(id),
                        difficultyScore = diffScore,
                        coinReward = coinReward,
                        arrows = arrows,
                        activeMask = mask,
                    ),
                )
            }
            return result
        }
    }
}
