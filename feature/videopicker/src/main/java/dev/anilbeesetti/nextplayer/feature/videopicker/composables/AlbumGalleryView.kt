package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.extensions.plus
import dev.anilbeesetti.nextplayer.feature.videopicker.model.AlbumGalleryData
import dev.anilbeesetti.nextplayer.feature.videopicker.model.VideoAlbum

@Composable
fun AlbumGalleryView(
    galleryData: AlbumGalleryData,
    onAlbumClick: (VideoAlbum) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    lazyGridState: LazyGridState = rememberLazyGridState(),
) {
    var commonExpanded by rememberSaveable { mutableStateOf(true) }
    var moreExpanded by rememberSaveable { mutableStateOf(true) }

    LazyVerticalGrid(
        modifier = modifier.fillMaxSize(),
        state = lazyGridState,
        columns = GridCells.Fixed(count = 3),
        contentPadding = contentPadding + PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (galleryData.commonAlbums.isNotEmpty()) {
            item(
                key = "header_common",
                span = { GridItemSpan(currentLineSpan = maxLineSpan) },
            ) {
                AlbumSectionHeader(
                    title = "常用",
                    expanded = commonExpanded,
                    onToggle = { commonExpanded = !commonExpanded },
                )
            }

            if (commonExpanded) {
                items(
                    items = galleryData.commonAlbums,
                    key = { album -> "common_${album.id}" },
                ) { album ->
                    AlbumCoverCard(
                        album = album,
                        onClick = { onAlbumClick(album) },
                    )
                }
            }
        }

        if (galleryData.moreAlbums.isNotEmpty()) {
            if (galleryData.commonAlbums.isNotEmpty()) {
                item(
                    key = "spacer_sections",
                    span = { GridItemSpan(currentLineSpan = maxLineSpan) },
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            item(
                key = "header_more",
                span = { GridItemSpan(currentLineSpan = maxLineSpan) },
            ) {
                AlbumSectionHeader(
                    title = "更多相册",
                    expanded = moreExpanded,
                    onToggle = { moreExpanded = !moreExpanded },
                )
            }

            if (moreExpanded) {
                items(
                    items = galleryData.moreAlbums,
                    key = { album -> "more_${album.id}" },
                ) { album ->
                    AlbumCoverCard(
                        album = album,
                        onClick = { onAlbumClick(album) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumSectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 0f else 180f,
        label = "album_section_arrow",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(arrowRotation),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AlbumCoverCard(
    album: VideoAlbum,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cardShape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp))
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = NextIcons.Video,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.Center)
                .size(36.dp),
        )

        AsyncImage(
            model = ImageRequest.Builder(context = context)
                .data(album.coverUri)
                .crossfade(enable = true)
                .build(),
            contentDescription = album.name,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        0.40f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.68f),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = album.videoCount.toString(),
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                lineHeight = 14.sp,
                maxLines = 1,
            )
            Text(
                text = album.name,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
