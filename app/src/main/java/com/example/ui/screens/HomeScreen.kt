package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.JuzCatalog
import com.example.data.model.JuzInfo
import com.example.ui.JuzPreviewState
import com.example.ui.components.ManuscriptDivider
import com.example.ui.components.ReferenceBadge
import com.example.ui.components.RubElHizbMedallion
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.ArabicTitle
import com.example.ui.theme.ArabicVerseMedium
import com.example.ui.theme.HeroDarkOverlay

private data class JuzPreset(val label: String, val numbers: Set<Int>)

private val juzPresets = listOf(
    JuzPreset("Juz Amma (30)", setOf(30)),
    JuzPreset("Last 3 (28–30)", setOf(28, 29, 30)),
    JuzPreset("Last 5 (26–30)", (26..30).toSet()),
    JuzPreset("First 5 (1–5)", (1..5).toSet()),
    JuzPreset("First Half (1–15)", (1..15).toSet()),
    JuzPreset("All 30", (1..30).toSet()),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    selectedJuz: Set<Int>,
    cachedJuzNumbers: Set<Int>,
    downloadingJuz: Set<Int>,
    searchQuery: String,
    previewState: JuzPreviewState?,
    onSearchQueryChange: (String) -> Unit,
    onToggleJuz: (Int) -> Unit,
    onApplyPreset: (Set<Int>) -> Unit,
    onClearSelection: () -> Unit,
    onOpenPreview: (Int) -> Unit,
    onDismissPreview: () -> Unit,
    onDownloadOffline: (Int) -> Unit,
    onRemoveOffline: (Int) -> Unit,
    onConfigureTest: () -> Unit,
    onQuickStartTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredJuz = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            JuzCatalog.all
        } else {
            JuzCatalog.all.filter { info ->
                info.number.toString() == q ||
                    "juz ${info.number}".contains(q) ||
                    info.transliteration.lowercase().contains(q) ||
                    info.arabicName.contains(q) ||
                    info.startRef.lowercase().contains(q) ||
                    info.endRef.lowercase().contains(q) ||
                    info.surahs.any { it.lowercase().contains(q) }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (selectedJuz.isNotEmpty()) 112.dp else 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("juz_grid"),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroBannerCard(
                    selectedCount = selectedJuz.size,
                    cachedCount = cachedJuzNumbers.size,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.hint_search_juz),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.testTag("clear_search_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.content_desc_clear_search),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_juz_input"),
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(juzPresets) { preset ->
                            val isActive = selectedJuz == preset.numbers
                            FilterChip(
                                selected = isActive,
                                onClick = { onApplyPreset(preset.numbers) },
                                label = {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isActive,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = AntiqueGoldAccent,
                                ),
                                modifier = Modifier.testTag("preset_${preset.label.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (selectedJuz.isEmpty()) {
                                "Choose Juz to test (${filteredJuz.size})"
                            } else {
                                "Selected: ${JuzCatalog.formatJuzSelection(selectedJuz)}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (selectedJuz.isNotEmpty()) {
                            TextButton(
                                onClick = onClearSelection,
                                modifier = Modifier.testTag("clear_selection_button"),
                            ) {
                                Text(text = stringResource(R.string.action_clear))
                            }
                        }
                    }
                }
            }

            if (filteredJuz.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No matching Juz found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try searching a Juz number (1–30) or Surah name like Yasin or Mulk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                items(items = filteredJuz, key = { it.number }) { info ->
                    JuzGridCard(
                        info = info,
                        selected = info.number in selectedJuz,
                        isCached = info.number in cachedJuzNumbers,
                        isDownloading = info.number in downloadingJuz,
                        onToggle = { onToggleJuz(info.number) },
                        onPreview = { onOpenPreview(info.number) },
                    )
                }
            }
        }

        // Docked selection action bar when at least one Juz is picked
        AnimatedVisibility(
            visible = selectedJuz.isNotEmpty(),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 8.dp,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_selected_count, selectedJuz.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = AntiqueGoldAccent,
                        )
                        Text(
                            text = JuzCatalog.formatJuzSelection(selectedJuz),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onConfigureTest,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .testTag("configure_test_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.action_configure_test),
                            tint = Color.White,
                        )
                    }
                    Button(
                        onClick = onQuickStartTest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGoldAccent,
                            contentColor = HeroDarkOverlay,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("start_test_fab"),
                    ) {
                        Text(
                            text = "Test",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    if (previewState != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val isCached = previewState.juzInfo.number in cachedJuzNumbers
        val isDownloading = previewState.juzInfo.number in downloadingJuz
        val isSelected = previewState.juzInfo.number in selectedJuz

        ModalBottomSheet(
            onDismissRequest = onDismissPreview,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            JuzPreviewSheetContent(
                state = previewState,
                isCached = isCached,
                isDownloading = isDownloading,
                isSelected = isSelected,
                onToggleSelect = { onToggleJuz(previewState.juzInfo.number) },
                onDownload = { onDownloadOffline(previewState.juzInfo.number) },
                onRemoveOffline = { onRemoveOffline(previewState.juzInfo.number) },
                onClose = onDismissPreview,
            )
        }
    }
}

@Composable
private fun HeroBannerCard(
    selectedCount: Int,
    cachedCount: Int,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = HeroDarkOverlay,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, AntiqueGoldAccent.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8.2f),
        ) {
            AsyncImage(
                model = R.drawable.img_hero_banner,
                contentDescription = stringResource(R.string.content_desc_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                HeroDarkOverlay.copy(alpha = 0.88f),
                                HeroDarkOverlay.copy(alpha = 0.52f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReferenceBadge(
                        text = stringResource(R.string.hero_subtitle),
                        containerColor = Color.Black.copy(alpha = 0.30f),
                        contentColor = AntiqueGoldAccent,
                        borderColor = AntiqueGoldAccent.copy(alpha = 0.55f),
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(0.76f),
                ) {
                    Text(
                        text = stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$selectedCount chosen · $cachedCount/30 saved offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun JuzGridCard(
    info: JuzInfo,
    selected: Boolean,
    isCached: Boolean,
    isDownloading: Boolean,
    onToggle: () -> Unit,
    onPreview: () -> Unit,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
    }
    val borderWidth = if (selected) 2.dp else 1.dp

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        tonalElevation = if (selected) 4.dp else 1.dp,
        shadowElevation = if (selected) 3.dp else 0.dp,
        border = BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle)
            .testTag("juz_card_${info.number}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                RubElHizbMedallion(
                    number = info.number,
                    selected = selected,
                    size = 44.dp,
                )
                Spacer(modifier = Modifier.weight(1f))
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                } else if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = stringResource(R.string.content_desc_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = onPreview,
                    modifier = Modifier.testTag("juz_preview_${info.number}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = stringResource(R.string.content_desc_juz_info),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Column(modifier = Modifier.padding(end = 8.dp)) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = info.arabicName,
                        style = ArabicTitle,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Text(
                    text = "Juz ${info.number} · ${info.transliteration}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = info.startRef,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.label_ayah_count, info.ayahCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (isCached) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = stringResource(R.string.label_saved_offline),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JuzPreviewSheetContent(
    state: JuzPreviewState,
    isCached: Boolean,
    isDownloading: Boolean,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onDownload: () -> Unit,
    onRemoveOffline: () -> Unit,
    onClose: () -> Unit,
) {
    val info = state.juzInfo

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            RubElHizbMedallion(number = info.number, selected = isSelected, size = 56.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Juz ${info.number} · ${info.transliteration}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${info.startRef}  —  ${info.endRef}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = info.arabicName,
                    style = ArabicTitle,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Button(
                onClick = onToggleSelect,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sheet_toggle_select_juz"),
            ) {
                Text(if (isSelected) "Remove from Test" else "Add to Test")
            }

            if (isCached) {
                OutlinedButton(
                    onClick = onRemoveOffline,
                    modifier = Modifier.testTag("sheet_remove_offline"),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Saved")
                }
            } else {
                OutlinedButton(
                    onClick = onDownload,
                    enabled = !isDownloading,
                    modifier = Modifier.testTag("sheet_download_offline"),
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_download_offline))
                }
            }
        }

        ManuscriptDivider()

        Text(
            text = "Surahs in this Juz (${info.surahs.size})",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            info.surahs.forEach { surah ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text = surah,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        ManuscriptDivider()

        Text(
            text = "Opening Verses",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        when {
            state.isLoading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 12.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Loading authentic verses…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            state.errorMessage != null -> {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            state.previewAyahs.isNotEmpty() -> {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.previewAyahs.forEach { ayah ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ReferenceBadge(
                                    text = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah}",
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.textArabic,
                                        style = ArabicVerseMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                Text(
                                    text = ayah.textEnglish,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        TextButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.End),
        ) {
            Text("Done")
        }
    }
}
