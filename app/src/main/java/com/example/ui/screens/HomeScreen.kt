package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.art.PuzzleArtworkCache
import com.example.data.catalog.LevelCatalog
import com.example.data.model.AppSettings
import com.example.data.model.LevelProgress
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleLevel
import com.example.ui.components.LevelArtworkImage
import com.example.ui.components.PuzzleLevelCard
import com.example.ui.theme.LocalStudioColors

@Composable
fun HomeScreen(
    allLevels: List<PuzzleLevel>,
    progressMap: Map<Int, LevelProgress>,
    settings: AppSettings,
    artworkCache: PuzzleArtworkCache,
    isUnlocked: (Int) -> Boolean,
    onPlayLevel: (PuzzleLevel) -> Unit,
    onOpenCategory: (PuzzleCategory) -> Unit,
    onOpenLevelsTab: () -> Unit,
    onPickCustomPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val studioColors = LocalStudioColors.current
    val completedCount = remember(progressMap) { progressMap.values.count { it.isCompleted } }
    val totalStars = remember(progressMap) { progressMap.values.sumOf { it.stars } }

    val featuredLevel = remember(progressMap, allLevels) {
        val activeSave = progressMap.values
            .filter { it.hasActiveSave && !it.isCompleted }
            .maxByOrNull { it.levelId }
        if (activeSave != null) LevelCatalog.getLevel(activeSave.levelId)
        else allLevels.firstOrNull { progressMap[it.id]?.isCompleted != true } ?: allLevels.first()
    }
    val featuredProgress = progressMap[featuredLevel.id]

    val showcaseLevels = remember {
        listOf(1, 2, 3, 4, 5, 25, 56, 100).mapNotNull { id -> allLevels.firstOrNull { it.id == id } }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1360.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Branded Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.label_progress_format, completedCount) + " • 100 xil rasm",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatPill(
                            icon = Icons.Rounded.Star,
                            tint = studioColors.starGold,
                            value = totalStars.toString(),
                        )
                        StatPill(
                            icon = Icons.Rounded.MonetizationOn,
                            tint = MaterialTheme.colorScheme.secondary,
                            value = settings.coins.toString(),
                        )
                    }
                }
            }

            // Hero Featured Level Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(238.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .testTag("hero_play_card")
                        .clickable { onPlayLevel(featuredLevel) },
                ) {
                    LevelArtworkImage(
                        level = featuredLevel,
                        artworkCache = artworkCache,
                        modifier = Modifier.fillMaxSize(),
                        sizePx = 560,
                    )
                    // Dramatic gradient scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.20f),
                                    0.45f to Color.Black.copy(alpha = 0.32f),
                                    1f to Color.Black.copy(alpha = 0.84f),
                                )
                            )
                    )

                    // Top pills
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.label_level_format, featuredLevel.id),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.label_pieces_format, featuredLevel.pieceCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                        if (featuredLevel.rotationEnabled) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE68A1E))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                                    contentDescription = stringResource(R.string.label_rotation_active),
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }

                    // Bottom title + CTA button
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Text(
                            text = if (featuredProgress?.hasActiveSave == true) {
                                stringResource(R.string.label_continue_card)
                            } else {
                                stringResource(featuredLevel.category.labelRes) + " • " +
                                    stringResource(featuredLevel.difficulty.labelRes)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFFD166),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = featuredLevel.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (featuredProgress?.hasActiveSave == true && featuredProgress.savedPieceCount > 0) {
                            LinearProgressIndicator(
                                progress = {
                                    featuredProgress.savedPlacedCount.toFloat() / featuredProgress.savedPieceCount
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = Color(0xFFFFD166),
                                trackColor = Color.White.copy(alpha = 0.25f),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onPlayLevel(featuredLevel) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_play_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (featuredProgress?.hasActiveSave == true) R.string.btn_continue else R.string.btn_play
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("open_all_levels_button")
                                    .clickable { onOpenLevelsTab() },
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Extension,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "100 lvl",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Categories Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_categories),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenLevelsTab() }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.cat_all),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(PuzzleCategory.entries) { cat ->
                            val sampleLevel = remember(cat) {
                                allLevels.first { it.category == cat }
                            }
                            val catCompleted = remember(progressMap, cat) {
                                allLevels.count { it.category == cat && progressMap[it.id]?.isCompleted == true }
                            }
                            CategoryCard(
                                category = cat,
                                sampleLevel = sampleLevel,
                                completed = catCompleted,
                                artworkCache = artworkCache,
                                onClick = { onOpenCategory(cat) },
                            )
                        }
                    }
                }
            }

            // Play Your Own Photo CTA (Android Zero-Permission Photo Picker)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("custom_photo_card")
                        .clickable { onPickCustomPhoto() },
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.btn_custom_photo),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "Galereyadan istalgan rasmni pazl qiling",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Featured Showcase Section Header
            item {
                Text(
                    text = stringResource(R.string.label_daily_featured),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            // 2-Column Showcase Rows
            items(showcaseLevels.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { lvl ->
                        PuzzleLevelCard(
                            level = lvl,
                            progress = progressMap[lvl.id],
                            isUnlocked = isUnlocked(lvl.id),
                            artworkCache = artworkCache,
                            onClick = { onPlayLevel(lvl) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: PuzzleCategory,
    sampleLevel: PuzzleLevel,
    completed: Int,
    artworkCache: PuzzleArtworkCache,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag("category_card_${category.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp,
    ) {
        Box(modifier = Modifier.aspectRatio(0.92f)) {
            LevelArtworkImage(
                level = sampleLevel,
                artworkCache = artworkCache,
                modifier = Modifier.fillMaxSize(),
                sizePx = 280,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.35f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.78f),
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
            ) {
                Text(
                    text = stringResource(category.labelRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = "$completed / 20",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFD166),
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
