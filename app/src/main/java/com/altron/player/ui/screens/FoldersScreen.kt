package com.altron.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.altron.player.core.model.VideoFolder
import com.altron.player.ui.theme.AltronColors
import com.altron.player.ui.theme.lightGlassSurface

@Composable
fun FoldersScreen(
    folders: List<VideoFolder>,
    onFolderClick: (VideoFolder) -> Unit,
    onSearchClick: () -> Unit,
    onCreatePlaylistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videoImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }

    var selectedSegment by remember { mutableIntStateOf(0) }
    val maxFolderBytes = remember(folders) {
        folders.maxOfOrNull { it.totalSizeBytes }?.coerceAtLeast(1L) ?: 1L
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AltronColors.ScreenBackgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedSegment == 0) "Folders" else "Playlists",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .size(40.dp)
                        .lightGlassSurface(
                            shape = CircleShape,
                            backgroundColor = Color(0xF2FFFFFF),
                            elevation = 4.dp
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search folders",
                        tint = AltronColors.PrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SegmentedGlassToggle(
                options = listOf("Folders", "Playlists"),
                selectedIndex = selectedSegment,
                onOptionSelected = { selectedSegment = it },
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (selectedSegment == 0) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 112.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(folders, key = { _, folder -> folder.id }) { index, folder ->
                        val pastelColor = AltronColors.FolderPastels[index % AltronColors.FolderPastels.size]
                        val sizeFraction = (folder.totalSizeBytes.toFloat() / maxFolderBytes.toFloat())
                            .coerceIn(0.15f, 1f)

                        PastelFolderCard(
                            folder = folder,
                            pastelColor = pastelColor,
                            sizeFraction = sizeFraction,
                            imageLoader = videoImageLoader,
                            onClick = { onFolderClick(folder) }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tap + to create your first playlist",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onCreatePlaylistClick,
            shape = CircleShape,
            containerColor = AltronColors.AccentPurple,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 98.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape, ambientColor = AltronColors.AccentPurple)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Create playlist",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun SegmentedGlassToggle(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE2E6F5))
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .then(
                        if (selected) {
                            Modifier
                                .shadow(4.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                        } else {
                            Modifier.clip(RoundedCornerShape(12.dp))
                        }
                    )
                    .clickable { onOptionSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) AltronColors.PrimaryText else AltronColors.SecondaryText,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun PastelFolderCard(
    folder: VideoFolder,
    pastelColor: Color,
    sizeFraction: Float,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(end = 20.dp)
                    .fillMaxWidth()
                    .height(66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF475569))
                    .border(1.dp, Color.White, RoundedCornerShape(14.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp, start = 8.dp, end = 10.dp)
                    .fillMaxWidth()
                    .height(70.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF334155))
                    .border(1.dp, Color.White, RoundedCornerShape(14.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(start = 16.dp)
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF3B4D73))
                        )
                    )
                    .border(1.5.dp, Color.White, RoundedCornerShape(14.dp))
            ) {
                if (folder.latestVideoUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(folder.latestVideoUri)
                            .videoFrameMillis(1000L)
                            .crossfade(true)
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = folder.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-14).dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .lightGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        backgroundColor = pastelColor,
                        borderColor = Color(0xCCFFFFFF),
                        elevation = 6.dp
                    )
                    .padding(start = 14.dp, end = 14.dp, top = 22.dp, bottom = 14.dp)
            ) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${folder.videoCount} Videos",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatFileSize(folder.totalSizeBytes),
                        color = AltronColors.PrimaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color(0x66FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(sizeFraction)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(AltronColors.AccentIndigo)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(34.dp)
                    .lightGlassSurface(
                        shape = CircleShape,
                        backgroundColor = Color.White,
                        elevation = 4.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = folder.name,
                    tint = AltronColors.PrimaryText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
