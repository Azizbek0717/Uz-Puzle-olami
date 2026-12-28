package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.art.PuzzleArtworkCache
import com.example.data.catalog.LevelCatalog
import com.example.data.local.PuzzleDatabase
import com.example.data.local.PuzzleRepository
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.data.model.DifficultyTier
import com.example.data.model.JigsawPiece
import com.example.data.model.LevelProgress
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleLevel
import com.example.engine.BackgroundMusicPlayer
import com.example.engine.FeedbackHelper
import com.example.engine.JigsawPieceSlicer
import com.example.engine.MusicCatalog
import com.example.engine.MusicTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
    HOME, LEVELS, COLLECTION, SETTINGS
}

data class ActiveGameState(
    val level: PuzzleLevel,
    val isCustomPhoto: Boolean = false,
    val isLoading: Boolean = true,
    val sourceBitmap: Bitmap? = null,
    val pieceBitmaps: Map<Int, Bitmap> = emptyMap(),
    val pieces: List<JigsawPiece> = emptyList(),
    val selectedPieceId: Int? = null,
    val elapsedSeconds: Int = 0,
    val moves: Int = 0,
    val edgesOnly: Boolean = false,
    val showGhost: Boolean = true,
    val showPreviewOverlay: Boolean = false,
    val isCompleted: Boolean = false,
    val earnedStars: Int = 0,
    val earnedCoins: Int = 0,
    val lastSnappedPieceId: Int? = null,
    val hintMessage: String? = null,
    val loadError: Boolean = false,
) {
    val placedCount: Int get() = pieces.count { it.isPlaced }
    val totalCount: Int get() = pieces.size
}

class PuzzleAppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PuzzleDatabase.getInstance(application)
    private val puzzleRepository = PuzzleRepository(database.puzzleDao())
    private val settingsRepository = SettingsRepository(application)
    val artworkCache = PuzzleArtworkCache(application)
    private val feedback = FeedbackHelper(application)
    private val musicPlayer = BackgroundMusicPlayer()

    val allLevels: List<PuzzleLevel> = LevelCatalog.levels
    val musicTracks: List<MusicTrack> = MusicCatalog.tracks

    val progressMap: StateFlow<Map<Int, LevelProgress>> = puzzleRepository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _currentMusicTrackId = MutableStateFlow(MusicCatalog.tracks.first().id)
    val currentMusicTrackId: StateFlow<String> = _currentMusicTrackId.asStateFlow()

    private var lastNonZeroVolume = 50

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { appSettings ->
                musicPlayer.setVolumePercent(appSettings.musicVolumePercent)
                if (appSettings.musicVolumePercent > 0) {
                    lastNonZeroVolume = appSettings.musicVolumePercent
                }
                if (appSettings.selectedMusicId != "auto") {
                    val chosen = MusicCatalog.getById(appSettings.selectedMusicId)
                    if (chosen != null) {
                        musicPlayer.setTrack(chosen)
                        _currentMusicTrackId.value = chosen.id
                    }
                }
            }
        }
        musicPlayer.start()
    }

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow<PuzzleCategory?>(null)
    val selectedCategory: StateFlow<PuzzleCategory?> = _selectedCategory.asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGameState?>(null)
    val activeGame: StateFlow<ActiveGameState?> = _activeGame.asStateFlow()

    private val _customPickerUri = MutableStateFlow<Uri?>(null)
    val customPickerUri: StateFlow<Uri?> = _customPickerUri.asStateFlow()

    private var timerJob: Job? = null
    private var maxZ = 100

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectCategory(category: PuzzleCategory?) {
        _selectedCategory.value = category
    }

    fun openCategoryInLevels(category: PuzzleCategory) {
        _selectedCategory.value = category
        _currentTab.value = AppTab.LEVELS
    }

    fun isLevelUnlocked(levelId: Int, progress: Map<Int, LevelProgress>, appSettings: AppSettings): Boolean {
        if (levelId <= 1 || appSettings.unlockAllPreview) return true
        // Unlock level N when level N-1 is completed, or if it already has progress/save
        return progress[levelId - 1]?.isCompleted == true || progress[levelId]?.isCompleted == true || progress[levelId]?.hasActiveSave == true
    }

    fun nextSuggestedLevel(progress: Map<Int, LevelProgress>): PuzzleLevel {
        val activeSave = progress.values
            .filter { it.hasActiveSave && !it.isCompleted }
            .maxByOrNull { it.levelId }
        if (activeSave != null) return LevelCatalog.getLevel(activeSave.levelId)

        val firstIncomplete = allLevels.firstOrNull { progress[it.id]?.isCompleted != true }
        return firstIncomplete ?: allLevels.first()
    }

    fun startLevel(level: PuzzleLevel, forceFresh: Boolean = false) {
        timerJob?.cancel()
        val ghostDefault = settings.value.ghostPreviewDefault
        applyAutoTrackForCategory(level.category)
        _activeGame.value = ActiveGameState(
            level = level,
            isLoading = true,
            showGhost = ghostDefault,
        )

        viewModelScope.launch {
            val source = artworkCache.getFullBitmap(level, sizePx = 860)
            if (source == null) {
                _activeGame.value = ActiveGameState(
                    level = level,
                    isLoading = false,
                    loadError = true,
                    showGhost = ghostDefault,
                )
                return@launch
            }
            val rawSaved = if (!forceFresh) puzzleRepository.loadSavedBoard(level.id) else null
            val saved = rawSaved?.takeIf { it.pieces.size == level.pieceCount }
            val pieces = saved?.pieces ?: JigsawPieceSlicer.generatePieces(
                rows = level.rows,
                cols = level.cols,
                rotationEnabled = level.rotationEnabled,
                seed = level.seed,
            )
            maxZ = (pieces.maxOfOrNull { it.zOrder } ?: 0) + 1
            val bitmaps = withContext(Dispatchers.Default) {
                JigsawPieceSlicer.sliceAllPieces(source, level.rows, level.cols, pieces)
            }
            _activeGame.value = ActiveGameState(
                level = level,
                isLoading = false,
                sourceBitmap = source,
                pieceBitmaps = bitmaps,
                pieces = pieces,
                elapsedSeconds = saved?.elapsedSeconds ?: 0,
                moves = saved?.moves ?: 0,
                showGhost = ghostDefault,
            )
            startTimer()
        }
    }

    fun setPendingCustomUri(uri: Uri?) {
        _customPickerUri.value = uri
    }

    fun startCustomPhotoPuzzle(uri: Uri, rows: Int, cols: Int, rotationEnabled: Boolean) {
        _customPickerUri.value = null
        timerJob?.cancel()
        val customLevel = PuzzleLevel(
            id = 0,
            title = "Mening rasmim",
            category = PuzzleCategory.WORLD,
            difficulty = when {
                rows * cols <= 16 -> DifficultyTier.EASY
                rows * cols <= 25 -> DifficultyTier.MEDIUM
                rows * cols <= 36 -> DifficultyTier.HARD
                else -> DifficultyTier.EXPERT
            },
            rows = rows,
            cols = cols,
            rotationEnabled = rotationEnabled,
            seed = System.currentTimeMillis(),
            variantIndex = 0,
            rewardCoins = 40,
            parSeconds = rows * cols * 5,
        )
        val ghostDefault = settings.value.ghostPreviewDefault
        _activeGame.value = ActiveGameState(
            level = customLevel,
            isCustomPhoto = true,
            isLoading = true,
            showGhost = ghostDefault,
        )
        viewModelScope.launch {
            val source = artworkCache.decodeCustomUri(uri, 860)
            if (source == null) {
                _activeGame.value = null
                return@launch
            }
            val pieces = JigsawPieceSlicer.generatePieces(rows, cols, rotationEnabled, customLevel.seed)
            maxZ = (pieces.maxOfOrNull { it.zOrder } ?: 0) + 1
            val bitmaps = withContext(Dispatchers.Default) {
                JigsawPieceSlicer.sliceAllPieces(source, rows, cols, pieces)
            }
            _activeGame.value = ActiveGameState(
                level = customLevel,
                isCustomPhoto = true,
                isLoading = false,
                sourceBitmap = source,
                pieceBitmaps = bitmaps,
                pieces = pieces,
                showGhost = ghostDefault,
            )
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val game = _activeGame.value ?: break
                if (!game.isLoading && !game.isCompleted) {
                    _activeGame.update { it?.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun exitGame() {
        val current = _activeGame.value
        timerJob?.cancel()
        if (current != null && !current.isCustomPhoto && !current.isCompleted && !current.isLoading) {
            val snapshot = current.pieces
            val elapsed = current.elapsedSeconds
            val moves = current.moves
            val levelId = current.level.id
            viewModelScope.launch {
                if (snapshot.any { it.isPlaced || !it.isInTray }) {
                    puzzleRepository.saveBoard(levelId, snapshot, elapsed, moves)
                }
            }
        }
        _activeGame.value = null
    }

    fun toggleEdgesOnly() {
        _activeGame.update { it?.copy(edgesOnly = !it.edgesOnly) }
    }

    fun toggleGhost() {
        _activeGame.update { it?.copy(showGhost = !it.showGhost) }
    }

    fun setPreviewOverlay(show: Boolean) {
        _activeGame.update { it?.copy(showPreviewOverlay = show) }
    }

    fun clearHintMessage() {
        _activeGame.update { it?.copy(hintMessage = null) }
    }

    fun shuffleTray() {
        _activeGame.update { state ->
            state ?: return@update null
            val trayIds = state.pieces.filter { !it.isPlaced && it.isInTray }.map { it.id }.shuffled()
            val orderMap = trayIds.withIndex().associate { (i, id) -> id to i }
            val updated = state.pieces.map { p ->
                val newZ = orderMap[p.id]
                if (newZ != null) p.copy(zOrder = newZ) else p
            }
            state.copy(pieces = updated)
        }
    }

    fun spawnFromTrayToBoard(pieceId: Int) {
        val current = _activeGame.value ?: return
        if (current.isCompleted) return
        val newZ = ++maxZ
        // Place neatly near board center slightly offset to avoid stacking directly on top
        val spreadIndex = current.pieces.count { !it.isPlaced && !it.isInTray }
        val cols = current.level.cols
        val rows = current.level.rows
        val targetX = (0.5f + ((spreadIndex % 3) - 1) * 0.14f - 0.5f / cols).coerceIn(0.02f, 1f - 1f / cols)
        val targetY = (0.48f + (((spreadIndex / 3) % 3) - 1) * 0.14f - 0.5f / rows).coerceIn(0.02f, 1f - 1f / rows)

        val updated = current.pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                p.copy(
                    isInTray = false,
                    boardX = targetX,
                    boardY = targetY,
                    zOrder = newZ,
                )
            } else p
        }
        _activeGame.value = current.copy(pieces = updated, selectedPieceId = pieceId)
        persistProgressAsync()
    }

    fun movePieceOnBoard(
        pieceId: Int,
        normX: Float,
        normY: Float,
        dropped: Boolean,
        fromTray: Boolean = false,
    ) {
        val current = _activeGame.value ?: return
        if (current.isCompleted) return
        val piece = current.pieces.firstOrNull { it.id == pieceId } ?: return
        if (piece.isPlaced) return

        val rows = current.level.rows
        val cols = current.level.cols
        val targetX = piece.col.toFloat() / cols
        val targetY = piece.row.toFloat() / rows
        val maxCellSnap = 0.42f

        val newZ = ++maxZ
        val canSnap = dropped &&
            piece.rotationQuarter == 0 &&
            kotlin.math.abs(normX - targetX) * cols <= maxCellSnap &&
            kotlin.math.abs(normY - targetY) * rows <= maxCellSnap

        val clampedX = normX.coerceIn(-0.08f, 1f - (1f / cols) + 0.08f)
        val clampedY = normY.coerceIn(-0.08f, 1f - (1f / rows) + 0.08f)

        val updatedPieces = current.pieces.map { p ->
            if (p.id == pieceId) {
                if (canSnap) {
                    p.copy(
                        isPlaced = true,
                        isInTray = false,
                        boardX = targetX,
                        boardY = targetY,
                        rotationQuarter = 0,
                        zOrder = 0,
                    )
                } else {
                    p.copy(
                        isInTray = false,
                        boardX = clampedX,
                        boardY = clampedY,
                        zOrder = newZ,
                    )
                }
            } else p
        }

        val newMoves = if (dropped || fromTray) current.moves + 1 else current.moves
        val newState = current.copy(
            pieces = updatedPieces,
            moves = newMoves,
            selectedPieceId = if (canSnap) null else pieceId,
            lastSnappedPieceId = if (canSnap) pieceId else current.lastSnappedPieceId,
        )
        _activeGame.value = newState

        if (canSnap) {
            val s = settings.value
            feedback.onPieceSnap(s.hapticsEnabled, s.soundEnabled)
            checkCompletion(newState)
        } else if (dropped) {
            persistProgressAsync()
        }
    }

    fun returnPieceToTray(pieceId: Int) {
        _activeGame.update { state ->
            state ?: return@update null
            val updated = state.pieces.map { p ->
                if (p.id == pieceId && !p.isPlaced) {
                    p.copy(isInTray = true, zOrder = ++maxZ)
                } else p
            }
            state.copy(pieces = updated, selectedPieceId = null)
        }
        persistProgressAsync()
    }

    fun rotatePiece(pieceId: Int) {
        val current = _activeGame.value ?: return
        if (current.isCompleted) return
        val piece = current.pieces.firstOrNull { it.id == pieceId } ?: return
        if (piece.isPlaced) return

        val nextRot = (piece.rotationQuarter + 1) % 4
        val rows = current.level.rows
        val cols = current.level.cols
        val targetX = piece.col.toFloat() / cols
        val targetY = piece.row.toFloat() / rows
        val maxCellSnap = 0.38f
        val autoSnap = !piece.isInTray && nextRot == 0 &&
            kotlin.math.abs(piece.boardX - targetX) * cols <= maxCellSnap &&
            kotlin.math.abs(piece.boardY - targetY) * rows <= maxCellSnap

        val updated = current.pieces.map { p ->
            if (p.id == pieceId) {
                if (autoSnap) {
                    p.copy(isPlaced = true, boardX = targetX, boardY = targetY, rotationQuarter = 0, zOrder = 0)
                } else {
                    p.copy(rotationQuarter = nextRot, zOrder = ++maxZ)
                }
            } else p
        }
        val s = settings.value
        if (autoSnap) {
            feedback.onPieceSnap(s.hapticsEnabled, s.soundEnabled)
        } else {
            feedback.onPieceRotate(s.hapticsEnabled, s.soundEnabled)
        }
        val newState = current.copy(
            pieces = updated,
            moves = current.moves + 1,
            selectedPieceId = if (autoSnap) null else pieceId,
            lastSnappedPieceId = if (autoSnap) pieceId else current.lastSnappedPieceId,
        )
        _activeGame.value = newState
        if (autoSnap) checkCompletion(newState) else persistProgressAsync()
    }

    fun useHint() {
        val current = _activeGame.value ?: return
        if (current.isCompleted) return
        val candidate = current.pieces.firstOrNull { !it.isPlaced && it.id == current.selectedPieceId }
            ?: current.pieces.firstOrNull { !it.isPlaced }
            ?: return

        viewModelScope.launch {
            val spent = settingsRepository.spendCoins(20)
            if (!spent) {
                _activeGame.update { it?.copy(hintMessage = "Maslahat uchun 20 tanga kerak") }
                return@launch
            }
            val rows = current.level.rows
            val cols = current.level.cols
            val targetX = candidate.col.toFloat() / cols
            val targetY = candidate.row.toFloat() / rows
            val updated = current.pieces.map { p ->
                if (p.id == candidate.id) {
                    p.copy(
                        isPlaced = true,
                        isInTray = false,
                        boardX = targetX,
                        boardY = targetY,
                        rotationQuarter = 0,
                        zOrder = 0,
                    )
                } else p
            }
            val s = settings.value
            feedback.onPieceSnap(s.hapticsEnabled, s.soundEnabled)
            val newState = current.copy(
                pieces = updated,
                selectedPieceId = null,
                lastSnappedPieceId = candidate.id,
            )
            _activeGame.value = newState
            checkCompletion(newState)
        }
    }

    private fun checkCompletion(state: ActiveGameState) {
        if (state.pieces.isNotEmpty() && state.pieces.all { it.isPlaced }) {
            timerJob?.cancel()
            val par = state.level.parSeconds
            val stars = when {
                state.elapsedSeconds <= par -> 3
                state.elapsedSeconds <= (par * 1.8f).toInt() -> 2
                else -> 1
            }
            val coins = state.level.rewardCoins + (stars - 1) * 10
            val s = settings.value
            feedback.onLevelComplete(s.hapticsEnabled, s.soundEnabled)

            _activeGame.value = state.copy(
                isCompleted = true,
                earnedStars = stars,
                earnedCoins = coins,
            )

            viewModelScope.launch {
                settingsRepository.addCoins(coins)
                if (!state.isCustomPhoto) {
                    puzzleRepository.markCompleted(state.level.id, stars, state.elapsedSeconds, state.moves)
                }
            }
        } else {
            persistProgressAsync()
        }
    }

    private fun persistProgressAsync() {
        val current = _activeGame.value ?: return
        if (current.isCustomPhoto || current.isCompleted || current.isLoading) return
        val snapshot = current.pieces
        val elapsed = current.elapsedSeconds
        val moves = current.moves
        val levelId = current.level.id
        viewModelScope.launch {
            puzzleRepository.saveBoard(levelId, snapshot, elapsed, moves)
        }
    }

    fun setHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHaptics(enabled) }
    }

    fun setSound(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSound(enabled) }
    }

    fun setGhostPreview(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setGhostPreview(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkTheme(enabled) }
    }

    fun setUnlockAll(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUnlockAll(enabled) }
    }

    fun setMusicVolume(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        if (clamped > 0) lastNonZeroVolume = clamped
        musicPlayer.setVolumePercent(clamped)
        viewModelScope.launch { settingsRepository.setMusicVolume(clamped) }
    }

    fun toggleMusicMute() {
        val current = settings.value.musicVolumePercent
        setMusicVolume(if (current > 0) 0 else lastNonZeroVolume.coerceAtLeast(30))
    }

    fun selectMusicTrack(trackId: String) {
        val resolved = if (trackId == "auto") {
            val activeCat = _activeGame.value?.level?.category ?: com.example.data.model.PuzzleCategory.NATURE
            MusicCatalog.defaultTrackForCategory(activeCat)
        } else {
            MusicCatalog.getById(trackId) ?: MusicCatalog.tracks.first()
        }
        // Play immediately without waiting for DataStore persistence
        _currentMusicTrackId.value = resolved.id
        musicPlayer.setTrack(resolved)
        val currentVol = settings.value.musicVolumePercent
        val targetVol = if (currentVol == 0) lastNonZeroVolume.coerceAtLeast(45) else currentVol
        musicPlayer.setVolumePercent(targetVol)
        musicPlayer.start()
        viewModelScope.launch {
            settingsRepository.setSelectedMusicId(trackId)
            if (currentVol == 0) {
                settingsRepository.setMusicVolume(targetVol)
            }
        }
    }

    fun cycleNextMusicTrack() {
        val idx = MusicCatalog.tracks.indexOfFirst { it.id == _currentMusicTrackId.value }
        val next = MusicCatalog.tracks[(idx + 1) % MusicCatalog.tracks.size]
        selectMusicTrack(next.id)
    }

    private fun applyAutoTrackForCategory(category: com.example.data.model.PuzzleCategory) {
        if (settings.value.selectedMusicId == "auto") {
            val track = MusicCatalog.defaultTrackForCategory(category)
            musicPlayer.setTrack(track)
            _currentMusicTrackId.value = track.id
        }
    }

    fun pauseMusic() {
        musicPlayer.pause()
    }

    fun resumeMusic() {
        musicPlayer.resume()
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            puzzleRepository.clearAll()
            settingsRepository.resetCoins()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        feedback.release()
        musicPlayer.release()
        super.onCleared()
    }
}
