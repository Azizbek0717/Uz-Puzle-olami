package com.example.data.local

import com.example.data.model.JigsawPiece
import com.example.data.model.LevelProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class SavedBoardPayload(
    val pieces: List<JigsawPiece>,
    val elapsedSeconds: Int,
    val moves: Int,
)

class PuzzleRepository(private val dao: PuzzleDao) {

    val allProgress: Flow<Map<Int, LevelProgress>> = dao.observeAllProgress().map { list ->
        list.associate { entity ->
            entity.levelId to LevelProgress(
                levelId = entity.levelId,
                isCompleted = entity.isCompleted,
                stars = entity.stars,
                bestTimeSeconds = entity.bestTimeSeconds,
                bestMoves = entity.bestMoves,
                completedAtMillis = entity.completedAtMillis,
                savedPieceCount = entity.savedPieceCount,
                savedPlacedCount = entity.savedPlacedCount,
                savedElapsedSeconds = entity.savedElapsedSeconds,
                hasActiveSave = entity.hasActiveSave,
            )
        }
    }

    suspend fun loadSavedBoard(levelId: Int): SavedBoardPayload? {
        val entity = dao.getProgress(levelId) ?: return null
        if (!entity.hasActiveSave || entity.savedStateJson.isBlank()) return null
        return try {
            val arr = JSONArray(entity.savedStateJson)
            val pieces = ArrayList<JigsawPiece>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                pieces.add(
                    JigsawPiece(
                        id = obj.getInt("id"),
                        row = obj.getInt("r"),
                        col = obj.getInt("c"),
                        topTab = obj.getInt("tt"),
                        rightTab = obj.getInt("rt"),
                        bottomTab = obj.getInt("bt"),
                        leftTab = obj.getInt("lt"),
                        boardX = obj.getDouble("bx").toFloat(),
                        boardY = obj.getDouble("by").toFloat(),
                        isPlaced = obj.getBoolean("p"),
                        isInTray = obj.getBoolean("t"),
                        rotationQuarter = obj.getInt("rot"),
                        zOrder = obj.optInt("z", i),
                    )
                )
            }
            SavedBoardPayload(pieces, entity.savedElapsedSeconds, entity.savedMoves)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveBoard(levelId: Int, pieces: List<JigsawPiece>, elapsedSeconds: Int, moves: Int) {
        val existing = dao.getProgress(levelId) ?: LevelProgressEntity(levelId = levelId)
        val arr = JSONArray()
        pieces.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("r", p.row)
                    put("c", p.col)
                    put("tt", p.topTab)
                    put("rt", p.rightTab)
                    put("bt", p.bottomTab)
                    put("lt", p.leftTab)
                    put("bx", p.boardX.toDouble())
                    put("by", p.boardY.toDouble())
                    put("p", p.isPlaced)
                    put("t", p.isInTray)
                    put("rot", p.rotationQuarter)
                    put("z", p.zOrder)
                }
            )
        }
        val placed = pieces.count { it.isPlaced }
        dao.upsertProgress(
            existing.copy(
                hasActiveSave = placed < pieces.size,
                savedElapsedSeconds = elapsedSeconds,
                savedMoves = moves,
                savedPlacedCount = placed,
                savedPieceCount = pieces.size,
                savedStateJson = arr.toString(),
            )
        )
    }

    suspend fun markCompleted(levelId: Int, stars: Int, elapsedSeconds: Int, moves: Int) {
        val existing = dao.getProgress(levelId) ?: LevelProgressEntity(levelId = levelId)
        val bestTime = existing.bestTimeSeconds?.let { minOf(it, elapsedSeconds) } ?: elapsedSeconds
        val bestMoves = existing.bestMoves?.let { minOf(it, moves) } ?: moves
        dao.upsertProgress(
            existing.copy(
                isCompleted = true,
                stars = maxOf(existing.stars, stars),
                bestTimeSeconds = bestTime,
                bestMoves = bestMoves,
                completedAtMillis = System.currentTimeMillis(),
                hasActiveSave = false,
                savedElapsedSeconds = 0,
                savedMoves = 0,
                savedPlacedCount = 0,
                savedPieceCount = 0,
                savedStateJson = "",
            )
        )
    }

    suspend fun clearActiveSave(levelId: Int) {
        val existing = dao.getProgress(levelId) ?: return
        dao.upsertProgress(
            existing.copy(
                hasActiveSave = false,
                savedElapsedSeconds = 0,
                savedMoves = 0,
                savedPlacedCount = 0,
                savedPieceCount = 0,
                savedStateJson = "",
            )
        )
    }

    suspend fun clearAll() {
        dao.clearAllProgress()
    }
}
