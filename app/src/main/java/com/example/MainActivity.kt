package com.example

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.catalog.LevelCatalog
import com.example.data.model.PuzzleLevel
import com.example.ui.AppTab
import com.example.ui.PuzzleAppViewModel
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PazlOlamiTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureFullscreenIfTv()
        setContent {
            val viewModel: PuzzleAppViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            PazlOlamiTheme(darkTheme = settings.darkTheme) {
                PazlOlamiApp(viewModel = viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) configureFullscreenIfTv()
    }

    private fun configureFullscreenIfTv() {
        val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val isTv = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        val isLandscape = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (isTv || isLandscape) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

@Composable
private fun PazlOlamiApp(viewModel: PuzzleAppViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val pendingCustomUri by viewModel.customPickerUri.collectAsStateWithLifecycle()
    val currentMusicTrackId by viewModel.currentMusicTrackId.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.pauseMusic()
                Lifecycle.Event.ON_RESUME -> viewModel.resumeMusic()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lockedMessage = stringResource(R.string.label_level_locked)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setPendingCustomUri(uri)
        }
    }

    val handleLevelClick: (PuzzleLevel) -> Unit = { level ->
        if (viewModel.isLevelUnlocked(level.id, progressMap, settings)) {
            viewModel.startLevel(level)
        } else {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(lockedMessage)
            }
        }
    }

    val game = activeGame
    if (game != null) {
        GameScreen(
            state = game,
            coins = settings.coins,
            musicMuted = settings.musicVolumePercent == 0,
            onToggleMusicMute = { viewModel.toggleMusicMute() },
            onBack = { viewModel.exitGame() },
            onSpawnFromTray = { viewModel.spawnFromTrayToBoard(it) },
            onMovePiece = { id, x, y, dropped, fromTray ->
                viewModel.movePieceOnBoard(id, x, y, dropped, fromTray)
            },
            onRotatePiece = { viewModel.rotatePiece(it) },
            onReturnToTray = { viewModel.returnPieceToTray(it) },
            onToggleEdges = { viewModel.toggleEdgesOnly() },
            onToggleGhost = { viewModel.toggleGhost() },
            onSetPreviewOverlay = { viewModel.setPreviewOverlay(it) },
            onShuffleTray = { viewModel.shuffleTray() },
            onUseHint = { viewModel.useHint() },
            onClearHintMessage = { viewModel.clearHintMessage() },
            onNextLevel = {
                val nextId = (game.level.id + 1).coerceAtMost(100)
                viewModel.startLevel(LevelCatalog.getLevel(nextId), forceFresh = false)
            },
            onReplay = {
                if (game.isCustomPhoto) {
                    viewModel.exitGame()
                } else {
                    viewModel.startLevel(game.level, forceFresh = true)
                }
            },
            onRetryLoad = {
                if (game.isCustomPhoto) {
                    viewModel.exitGame()
                } else {
                    viewModel.startLevel(game.level, forceFresh = false)
                }
            },
        )
        return
    }

    // Back from secondary tabs returns to Home
    if (currentTab != AppTab.HOME) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp || maxWidth > maxHeight

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab)),
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = stringResource(tabLabelRes(tab)),
                                    )
                                },
                                label = { Text(stringResource(tabLabelRes(tab))) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                allLevels = viewModel.allLevels,
                                progressMap = progressMap,
                                settings = settings,
                                artworkCache = viewModel.artworkCache,
                                isUnlocked = { id -> viewModel.isLevelUnlocked(id, progressMap, settings) },
                                onPlayLevel = handleLevelClick,
                                onOpenCategory = { cat -> viewModel.openCategoryInLevels(cat) },
                                onOpenLevelsTab = { viewModel.selectTab(AppTab.LEVELS) },
                                onPickCustomPhoto = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            )

                            AppTab.LEVELS -> LevelsScreen(
                                allLevels = viewModel.allLevels,
                                selectedCategory = selectedCategory,
                                progressMap = progressMap,
                                artworkCache = viewModel.artworkCache,
                                isUnlocked = { id -> viewModel.isLevelUnlocked(id, progressMap, settings) },
                                onSelectCategory = { viewModel.selectCategory(it) },
                                onLevelClick = handleLevelClick,
                            )

                            AppTab.COLLECTION -> CollectionScreen(
                                allLevels = viewModel.allLevels,
                                progressMap = progressMap,
                                artworkCache = viewModel.artworkCache,
                                onReplayLevel = { lvl -> viewModel.startLevel(lvl, forceFresh = true) },
                                onGoToLevels = { viewModel.selectTab(AppTab.LEVELS) },
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                musicTracks = viewModel.musicTracks,
                                currentMusicTrackId = currentMusicTrackId,
                                onMusicVolumeChange = { viewModel.setMusicVolume(it) },
                                onToggleMusicMute = { viewModel.toggleMusicMute() },
                                onSelectMusicTrack = { viewModel.selectMusicTrack(it) },
                                onToggleHaptics = { viewModel.setHaptics(it) },
                                onToggleSound = { viewModel.setSound(it) },
                                onToggleGhost = { viewModel.setGhostPreview(it) },
                                onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                                onToggleUnlockAll = { viewModel.setUnlockAll(it) },
                                onResetProgress = { viewModel.resetAllProgress() },
                            )
                        }
                    }
                }
            }
        }
    }

    pendingCustomUri?.let { uri ->
        CustomPhotoDifficultyDialog(
            onDismiss = { viewModel.setPendingCustomUri(null) },
            onStart = { gridSize, rotate ->
                viewModel.startCustomPhotoPuzzle(uri, gridSize, gridSize, rotate)
            },
        )
    }
}

@Composable
private fun CustomPhotoDifficultyDialog(
    onDismiss: () -> Unit,
    onStart: (gridSize: Int, rotation: Boolean) -> Unit,
) {
    var selectedGrid by remember { mutableIntStateOf(4) }
    var rotation by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.label_custom_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.label_custom_difficulty),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(3, 4, 5, 6).forEach { size ->
                        FilterChip(
                            selected = selectedGrid == size,
                            onClick = { selectedGrid = size },
                            label = { Text("${size}×$size") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.label_rotation_active),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Switch(checked = rotation, onCheckedChange = { rotation = it })
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(selectedGrid, rotation) },
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(stringResource(R.string.btn_play))
            }
        },
    )
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.LEVELS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    AppTab.COLLECTION -> if (selected) Icons.Rounded.Collections else Icons.Outlined.Collections
    AppTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}

private fun tabLabelRes(tab: AppTab): Int = when (tab) {
    AppTab.HOME -> R.string.nav_home
    AppTab.LEVELS -> R.string.nav_levels
    AppTab.COLLECTION -> R.string.nav_collection
    AppTab.SETTINGS -> R.string.nav_settings
}
