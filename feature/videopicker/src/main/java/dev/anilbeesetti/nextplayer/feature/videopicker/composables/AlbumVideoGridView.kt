package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.anilbeesetti.nextplayer.core.model.ApplicationPreferences
import dev.anilbeesetti.nextplayer.core.model.Sort
import dev.anilbeesetti.nextplayer.core.model.Video
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.CancelButton
import dev.anilbeesetti.nextplayer.core.ui.components.DoneButton
import dev.anilbeesetti.nextplayer.core.ui.components.NextDialog
import dev.anilbeesetti.nextplayer.core.ui.components.TextIconToggleButton
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.extensions.plus
import dev.anilbeesetti.nextplayer.feature.videopicker.state.SelectionManager
import dev.anilbeesetti.nextplayer.feature.videopicker.state.rememberSelectionManager

@Composable
fun AlbumVideoGridView(
    videos: List<Video>,
    onVideoClick: (Video) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectionManager: SelectionManager = rememberSelectionManager(),
    lazyGridState: LazyGridState = rememberLazyGridState(),
) {
    val haptic = LocalHapticFeedback.current

    LazyVerticalGrid(
        modifier = modifier.fillMaxSize(),
        state = lazyGridState,
        columns = GridCells.Fixed(count = 3),
        contentPadding = contentPadding + PaddingValues(
            horizontal = 3.dp,
            vertical = 4.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        items(
            items = videos,
            key = { video -> video.uriString },
        ) { video ->
            val selected by remember(video.uriString) {
                derivedStateOf { selectionManager.isVideoSelected(video = video) }
            }
            AlbumVideoGridTile(
                video = video,
                selected = selected,
                inSelectionMode = selectionManager.isInSelectionMode,
                onClick = {
                    if (selectionManager.isInSelectionMode) {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        selectionManager.toggleVideoSelection(video = video)
                    } else {
                        onVideoClick(video)
                    }
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    selectionManager.toggleVideoSelection(video = video)
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlbumVideoGridTile(
    video: Video,
    selected: Boolean,
    inSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Icon(
            imageVector = NextIcons.Video,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.Center)
                .size(28.dp),
        )

        AsyncImage(
            model = ImageRequest.Builder(context = context)
                .data(video.uriString)
                .crossfade(enable = true)
                .build(),
            contentDescription = video.displayName,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            )
        }

        if (inSelectionMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Black.copy(alpha = 0.4f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) NextIcons.Check else NextIcons.CheckBoxOutline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        if (video.duration > 0 && video.formattedDuration.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = video.formattedDuration,
                    color = Color.White,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumSortDialog(
    applicationPreferences: ApplicationPreferences,
    onDismiss: () -> Unit,
    updatePreferences: (ApplicationPreferences) -> Unit,
) {
    var selectedSort by remember {
        mutableStateOf(
            Sort(
                by = applicationPreferences.sortBy,
                order = applicationPreferences.sortOrder,
            ),
        )
    }

    val sortOptions = remember {
        listOf(
            Sort.By.DATE,
            Sort.By.TITLE,
            Sort.By.LENGTH,
            Sort.By.SIZE,
        )
    }

    NextDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.sort)) },
        content = {
            HorizontalDivider()
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(state = rememberScrollState()),
                ) {
                    sortOptions.forEach { by ->
                        val (label, icon) = when (by) {
                            Sort.By.TITLE -> R.string.title to NextIcons.Title
                            Sort.By.LENGTH -> R.string.duration to NextIcons.Length
                            Sort.By.DATE -> R.string.date to NextIcons.Calendar
                            Sort.By.SIZE -> R.string.size to NextIcons.Size
                            Sort.By.PATH -> R.string.location to NextIcons.Location
                        }
                        TextIconToggleButton(
                            text = stringResource(id = label),
                            icon = icon,
                            isSelected = selectedSort.by == by,
                            onClick = { selectedSort = selectedSort.copy(by = by) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    Sort.Order.entries.forEachIndexed { index, order ->
                        SegmentedButton(
                            selected = selectedSort.order == order,
                            onClick = { selectedSort = selectedSort.copy(order = order) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = Sort.Order.entries.size,
                            ),
                            colors = SegmentedButtonDefaults.colors(
                                activeContentColor = MaterialTheme.colorScheme.primary,
                                activeBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                            icon = {
                                Icon(
                                    imageVector = if (order == Sort.Order.ASCENDING) {
                                        NextIcons.ArrowUpward
                                    } else {
                                        NextIcons.ArrowDownward
                                    },
                                    contentDescription = null,
                                )
                            },
                        ) {
                            val ascending = order == Sort.Order.ASCENDING
                            val label = when (selectedSort.by) {
                                Sort.By.TITLE, Sort.By.PATH -> if (ascending) R.string.a_z else R.string.z_a
                                Sort.By.LENGTH -> if (ascending) R.string.shortest else R.string.longest
                                Sort.By.SIZE -> if (ascending) R.string.smallest else R.string.largest
                                Sort.By.DATE -> if (ascending) R.string.oldest else R.string.newest
                            }
                            Text(text = stringResource(id = label))
                        }
                    }
                }
            }
        },
        confirmButton = {
            DoneButton(
                onClick = {
                    updatePreferences(
                        applicationPreferences.copy(
                            sortBy = selectedSort.by,
                            sortOrder = selectedSort.order,
                        ),
                    )
                    onDismiss()
                },
            )
        },
        dismissButton = { CancelButton(onClick = onDismiss) },
    )
}
