package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.model.JigsawPiece
import com.example.engine.JigsawPieceSlicer
import com.example.ui.ActiveGameState
import com.example.ui.components.formatTimeSeconds
import com.example.ui.theme.LocalStudioColors
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    state: ActiveGameState,
    coins: Int,
    musicMuted: Boolean,
    onToggleMusicMute: () -> Unit,
    onBack: () -> Unit,
    onSpawnFromTray: (Int) -> Unit,
    onMovePiece: (pieceId: Int, normX: Float, normY: Float, dropped: Boolean, fromTray: Boolean) -> Unit,
    onRotatePiece: (Int) -> Unit,
    onReturnToTray: (Int) -> Unit,
    onToggleEdges: () -> Unit,
    onToggleGhost: () -> Unit,
    onSetPreviewOverlay: (Boolean) -> Unit,
    onShuffleTray: () -> Unit,
    onUseHint: () -> Unit,
    onClearHintMessage: () -> Unit,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(state.hintMessage) {
        if (state.hintMessage != null) {
            delay(2200L)
            onClearHintMessage()
        }
    }

    val trayPieces = remember(state.pieces, state.edgesOnly) {
        state.pieces
            .filter { !it.isPlaced && it.isInTray && (!state.edgesOnly || it.isEdgePiece) }
            .sortedBy { it.zOrder }
    }

    val boardFloatingPieces = remember(state.pieces) {
        state.pieces
            .filter { !it.isPlaced && !it.isInTray }
            .sortedBy { it.zOrder }
    }

    val placedPieces = remember(state.pieces) {
        state.pieces.filter { it.isPlaced }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        val isWidescreen = maxWidth > maxHeight && maxWidth >= 560.dp

        if (isWidescreen) {
            // 16:9 Android TV / Landscape Two-Pane Studio Layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // LEFT: Giant Full-Height Jigsaw Board
                Box(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    JigsawBoardPane(
                        state = state,
                        placedPieces = placedPieces,
                        boardFloatingPieces = boardFloatingPieces,
                        onMovePiece = onMovePiece,
                        onRotatePiece = onRotatePiece,
                        onSetPreviewOverlay = onSetPreviewOverlay,
                        modifier = Modifier.fillMaxSize(),
                    )
                    state.hintMessage?.let { msg ->
                        Snackbar(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp),
                        ) {
                            Text(msg)
                        }
                    }
                }

                // RIGHT: Spacious Mouse-Friendly Sidebar with Controls & Piece Grid
                Surface(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        GameHeaderRow(
                            state = state,
                            coins = coins,
                            musicMuted = musicMuted,
                            onToggleMusicMute = onToggleMusicMute,
                            onBack = onBack,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        // 2 rows of crisp big mouse-friendly buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ToolChip(
                                icon = Icons.Rounded.Visibility,
                                label = stringResource(R.string.btn_preview),
                                active = state.showPreviewOverlay,
                                onClick = { onSetPreviewOverlay(!state.showPreviewOverlay) },
                                testTag = "tool_preview",
                                modifier = Modifier.weight(1f),
                            )
                            ToolChip(
                                icon = Icons.Rounded.Opacity,
                                label = "Fonda",
                                active = state.showGhost,
                                onClick = onToggleGhost,
                                testTag = "tool_ghost",
                                modifier = Modifier.weight(1f),
                            )
                            ToolChip(
                                icon = Icons.Rounded.FilterNone,
                                label = stringResource(R.string.btn_edges),
                                active = state.edgesOnly,
                                onClick = onToggleEdges,
                                testTag = "tool_edges",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ToolChip(
                                icon = Icons.Rounded.Shuffle,
                                label = stringResource(R.string.btn_shuffle),
                                active = false,
                                onClick = onShuffleTray,
                                testTag = "tool_shuffle",
                                modifier = Modifier.weight(1f),
                            )
                            ToolChip(
                                icon = Icons.Rounded.Lightbulb,
                                label = "Maslahat (20)",
                                active = false,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = onUseHint,
                                testTag = "tool_hint",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        SelectedPieceBar(
                            state = state,
                            onRotatePiece = onRotatePiece,
                            onReturnToTray = onReturnToTray,
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (state.edgesOnly) "Chet bo'laklari (${trayPieces.size})" else "Bo'laklar (${trayPieces.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Bosing → doskaga",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        if (trayPieces.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (state.edgesOnly) {
                                        "Barcha chet bo'laklari chiqarildi!"
                                    } else {
                                        "Hamma bo'laklar doskada!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 78.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(items = trayPieces, key = { it.id }) { piece ->
                                    val bmp = state.pieceBitmaps[piece.id]
                                    if (bmp != null) {
                                        TrayPieceTile(
                                            piece = piece,
                                            bitmap = bmp,
                                            onTap = { onSpawnFromTray(piece.id) },
                                            modifier = Modifier.aspectRatio(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Portrait Phone Layout
            Column(modifier = Modifier.fillMaxSize()) {
                GameHeaderRow(
                    state = state,
                    coins = coins,
                    musicMuted = musicMuted,
                    onToggleMusicMute = onToggleMusicMute,
                    onBack = onBack,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ToolChip(
                        icon = Icons.Rounded.Visibility,
                        label = stringResource(R.string.btn_preview),
                        active = state.showPreviewOverlay,
                        onClick = { onSetPreviewOverlay(!state.showPreviewOverlay) },
                        testTag = "tool_preview",
                        modifier = Modifier.weight(1f),
                    )
                    ToolChip(
                        icon = Icons.Rounded.Opacity,
                        label = "Fonda",
                        active = state.showGhost,
                        onClick = onToggleGhost,
                        testTag = "tool_ghost",
                        modifier = Modifier.weight(1f),
                    )
                    ToolChip(
                        icon = Icons.Rounded.FilterNone,
                        label = stringResource(R.string.btn_edges),
                        active = state.edgesOnly,
                        onClick = onToggleEdges,
                        testTag = "tool_edges",
                        modifier = Modifier.weight(1f),
                    )
                    ToolChip(
                        icon = Icons.Rounded.Shuffle,
                        label = "Mix",
                        active = false,
                        onClick = onShuffleTray,
                        testTag = "tool_shuffle",
                        modifier = Modifier.weight(0.9f),
                    )
                    ToolChip(
                        icon = Icons.Rounded.Lightbulb,
                        label = "20",
                        active = false,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = onUseHint,
                        testTag = "tool_hint",
                        modifier = Modifier.weight(0.9f),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JigsawBoardPane(
                        state = state,
                        placedPieces = placedPieces,
                        boardFloatingPieces = boardFloatingPieces,
                        onMovePiece = onMovePiece,
                        onRotatePiece = onRotatePiece,
                        onSetPreviewOverlay = onSetPreviewOverlay,
                        modifier = Modifier.fillMaxSize(),
                    )
                    state.hintMessage?.let { msg ->
                        Snackbar(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp),
                        ) {
                            Text(msg)
                        }
                    }
                }

                SelectedPieceBar(
                    state = state,
                    onRotatePiece = onRotatePiece,
                    onReturnToTray = onReturnToTray,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (state.edgesOnly) "Chet bo'laklari (${trayPieces.size})" else "Bo'laklar (${trayPieces.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Doskaga chiqarish uchun bosing",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        if (trayPieces.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(88.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (state.edgesOnly) {
                                        "Barcha chet bo'laklari chiqarildi!"
                                    } else {
                                        "Hamma bo'laklar doskada!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                            ) {
                                items(items = trayPieces, key = { it.id }) { piece ->
                                    val bmp = state.pieceBitmaps[piece.id]
                                    if (bmp != null) {
                                        TrayPieceTile(
                                            piece = piece,
                                            bitmap = bmp,
                                            onTap = { onSpawnFromTray(piece.id) },
                                            modifier = Modifier.size(84.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isCompleted && state.sourceBitmap != null) {
        CompletionDialog(
            state = state,
            onNextLevel = onNextLevel,
            onReplay = onReplay,
            onHome = onBack,
        )
    }
}

@Composable
private fun GameHeaderRow(
    state: ActiveGameState,
    coins: Int,
    musicMuted: Boolean,
    onToggleMusicMute: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .pointerHoverIcon(PointerIcon.Hand)
                .testTag("game_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.btn_home),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (state.isCustomPhoto) state.level.title else "#${state.level.id} ${state.level.title}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${state.placedCount}/${state.totalCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatTimeSeconds(state.elapsedSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.level.rotationEnabled) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                        contentDescription = stringResource(R.string.label_rotation_active),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        IconButton(
            onClick = onToggleMusicMute,
            modifier = Modifier
                .pointerHoverIcon(PointerIcon.Hand)
                .testTag("game_music_toggle"),
        ) {
            Icon(
                imageVector = if (musicMuted) Icons.Rounded.MusicOff else Icons.Rounded.MusicNote,
                contentDescription = stringResource(R.string.label_music_volume),
                tint = if (musicMuted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
            )
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = coins.toString(),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun SelectedPieceBar(
    state: ActiveGameState,
    onRotatePiece: (Int) -> Unit,
    onReturnToTray: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(visible = state.selectedPieceId != null && !state.isCompleted) {
        val selId = state.selectedPieceId
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (state.level.rotationEnabled) {
                        "Suring yoki burish tugmasini bosing"
                    } else {
                        "Mos katakka olib boring"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                if (selId != null) {
                    if (state.level.rotationEnabled) {
                        IconButton(
                            onClick = { onRotatePiece(selId) },
                            modifier = Modifier
                                .pointerHoverIcon(PointerIcon.Hand)
                                .testTag("selected_rotate_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                                contentDescription = stringResource(R.string.btn_rotate),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onReturnToTray(selId) },
                        modifier = Modifier
                            .pointerHoverIcon(PointerIcon.Hand)
                            .testTag("selected_undo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "Stolga qaytarish",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JigsawBoardPane(
    state: ActiveGameState,
    placedPieces: List<JigsawPiece>,
    boardFloatingPieces: List<JigsawPiece>,
    onMovePiece: (pieceId: Int, normX: Float, normY: Float, dropped: Boolean, fromTray: Boolean) -> Unit,
    onRotatePiece: (Int) -> Unit,
    onSetPreviewOverlay: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val studioColors = LocalStudioColors.current

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (state.isLoading || state.sourceBitmap == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pazl tayyorlanmoqda...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            val density = LocalDensity.current
            val boardDp = min(maxWidth.value, maxHeight.value).dp
            val boardPx = with(density) { boardDp.toPx() }
            val rows = state.level.rows
            val cols = state.level.cols
            val cellW = boardPx / cols
            val cellH = boardPx / rows
            val padX = cellW * JigsawPieceSlicer.TAB_MARGIN_RATIO
            val padY = cellH * JigsawPieceSlicer.TAB_MARGIN_RATIO
            val pieceW = cellW + padX * 2
            val pieceH = cellH + padY * 2
            val pieceWDp = with(density) { pieceW.toDp() }
            val pieceHDp = with(density) { pieceH.toDp() }

            val sourceImageBitmap = remember(state.sourceBitmap) { state.sourceBitmap.asImageBitmap() }

            Box(
                modifier = Modifier
                    .size(boardDp)
                    .shadow(10.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(studioColors.boardFelt)
                    .border(3.dp, studioColors.boardBorder, RoundedCornerShape(16.dp))
                    .testTag("jigsaw_board"),
            ) {
                if (state.showGhost) {
                    Image(
                        bitmap = sourceImageBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.22f),
                    )
                }

                val gridLineColor = studioColors.boardBorder.copy(alpha = 0.55f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (c in 1 until cols) {
                        val x = size.width * c / cols
                        drawLine(gridLineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                    }
                    for (r in 1 until rows) {
                        val y = size.height * r / rows
                        drawLine(gridLineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                    }
                }

                placedPieces.forEach { piece ->
                    val bmp = state.pieceBitmaps[piece.id]
                    if (bmp != null) {
                        val img = remember(bmp) { bmp.asImageBitmap() }
                        val pxX = (piece.col * cellW - padX).roundToInt()
                        val pxY = (piece.row * cellH - padY).roundToInt()
                        Image(
                            bitmap = img,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset { IntOffset(pxX, pxY) }
                                .size(pieceWDp, pieceHDp),
                        )
                    }
                }

                state.lastSnappedPieceId?.let { snappedId ->
                    val snapped = state.pieces.firstOrNull { it.id == snappedId && it.isPlaced }
                    if (snapped != null) {
                        val flashAlpha by animateFloatAsState(
                            targetValue = 0f,
                            animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
                            label = "snap_glow",
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                color = studioColors.starGold.copy(alpha = 0.35f + flashAlpha * 0.25f),
                                topLeft = Offset(snapped.col * cellW, snapped.row * cellH),
                                size = androidx.compose.ui.geometry.Size(cellW, cellH),
                                style = Stroke(width = 4f),
                            )
                        }
                    }
                }

                boardFloatingPieces.forEach { piece ->
                    val bmp = state.pieceBitmaps[piece.id]
                    if (bmp != null) {
                        key(piece.id) {
                            val img = remember(bmp) { bmp.asImageBitmap() }
                            var dragOffsetX by remember(piece.boardX, piece.boardY) { mutableStateOf(0f) }
                            var dragOffsetY by remember(piece.boardX, piece.boardY) { mutableStateOf(0f) }
                            var isDragging by remember { mutableStateOf(false) }

                            val currentPxX = piece.boardX * boardPx + dragOffsetX
                            val currentPxY = piece.boardY * boardPx + dragOffsetY
                            val targetX = piece.col.toFloat() / cols
                            val targetY = piece.row.toFloat() / rows
                            val nearSnap = isDragging &&
                                piece.rotationQuarter == 0 &&
                                hypot(currentPxX / boardPx - targetX, currentPxY / boardPx - targetY) <=
                                (0.42f / maxOf(rows, cols)).coerceIn(0.055f, 0.13f)

                            val scale by animateFloatAsState(
                                targetValue = if (isDragging) 1.10f else 1.0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                                label = "drag_scale_${piece.id}",
                            )
                            val rotDeg by animateFloatAsState(
                                targetValue = piece.rotationQuarter * 90f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "rot_${piece.id}",
                            )

                            if (nearSnap) {
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset((targetX * boardPx).roundToInt(), (targetY * boardPx).roundToInt()) }
                                        .size(with(density) { cellW.toDp() }, with(density) { cellH.toDp() })
                                        .border(3.dp, Color(0xFF2ED573), RoundedCornerShape(4.dp))
                                        .background(Color(0xFF2ED573).copy(alpha = 0.22f)),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .zIndex(if (isDragging) 9999f else piece.zOrder.toFloat())
                                    .offset {
                                        IntOffset(
                                            (currentPxX - padX).roundToInt(),
                                            (currentPxY - padY).roundToInt(),
                                        )
                                    }
                                    .size(pieceWDp, pieceHDp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        rotationZ = rotDeg
                                        shadowElevation = if (isDragging) 18f else 6f
                                    }
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .pointerInput(piece.id, state.level.rotationEnabled) {
                                        detectTapGestures {
                                            if (state.level.rotationEnabled) {
                                                onRotatePiece(piece.id)
                                            }
                                        }
                                    }
                                    .pointerInput(piece.id, boardPx) {
                                        detectDragGestures(
                                            onDragStart = {
                                                isDragging = true
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetX += dragAmount.x
                                                dragOffsetY += dragAmount.y
                                            },
                                            onDragEnd = {
                                                val newNormX = (piece.boardX * boardPx + dragOffsetX) / boardPx
                                                val newNormY = (piece.boardY * boardPx + dragOffsetY) / boardPx
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                                isDragging = false
                                                onMovePiece(piece.id, newNormX, newNormY, true, false)
                                            },
                                            onDragCancel = {
                                                dragOffsetX = 0f
                                                dragOffsetY = 0f
                                                isDragging = false
                                            },
                                        )
                                    },
                            ) {
                                Image(
                                    bitmap = img,
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = state.showPreviewOverlay,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize().zIndex(10000f),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable { onSetPreviewOverlay(false) },
                    ) {
                        Image(
                            bitmap = sourceImageBitmap,
                            contentDescription = state.level.title,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrayPieceTile(
    piece: JigsawPiece,
    bitmap: Bitmap,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val img = remember(bitmap) { bitmap.asImageBitmap() }
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .testTag("tray_piece_${piece.id}")
            .clickable(onClick = onTap),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = img,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = piece.rotationQuarter * 90f },
            )
            if (piece.isEdgePiece) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

@Composable
private fun ToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
) {
    val bgColor = when {
        active -> MaterialTheme.colorScheme.primary
        accentColor != null -> accentColor.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }
    val contentColor = when {
        active -> MaterialTheme.colorScheme.onPrimary
        accentColor != null -> accentColor
        else -> MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .pointerHoverIcon(PointerIcon.Hand)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        tonalElevation = if (active) 4.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CompletionDialog(
    state: ActiveGameState,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit,
) {
    val studioColors = LocalStudioColors.current
    val img = remember(state.sourceBitmap) { state.sourceBitmap?.asImageBitmap() }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        AnimatedVisibility(visible = true, enter = scaleIn() + fadeIn()) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.label_level_completed),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (s in 1..3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (s <= state.earnedStars) studioColors.starGold else MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (img != null) {
                        Image(
                            bitmap = img,
                            contentDescription = state.level.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(2.dp, studioColors.starGold, RoundedCornerShape(18.dp)),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatBadge(stringResource(R.string.label_time), formatTimeSeconds(state.elapsedSeconds))
                        StatBadge(stringResource(R.string.label_moves), state.moves.toString())
                        StatBadge(stringResource(R.string.label_coins), "+${state.earnedCoins}")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (!state.isCustomPhoto && state.level.id < 100) {
                        Button(
                            onClick = onNextLevel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .testTag("complete_next_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        ) {
                            Text(stringResource(R.string.btn_next_level), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onReplay,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .testTag("complete_replay_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text(stringResource(R.string.btn_replay))
                        }
                        TextButton(
                            onClick = onHome,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .pointerHoverIcon(PointerIcon.Hand)
                                .testTag("complete_home_button"),
                        ) {
                            Text(stringResource(R.string.btn_home))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
