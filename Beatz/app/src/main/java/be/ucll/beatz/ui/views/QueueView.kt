package be.ucll.beatz.ui.views

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.graphics.toColorInt
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.ui.components.MiniPlayer
import be.ucll.beatz.ui.components.ClickableText
import be.ucll.beatz.viewmodels.QueueViewModel
import coil.compose.rememberAsyncImagePainter

@Composable
fun QueueView(
    viewModel: QueueViewModel,
    onBackClick: () -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val queue by viewModel.queue.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val playbackPosition by PlaybackManager.positionMs.collectAsState()
    val duration = currentSong?.duration?.times(1000L) ?: 1L
    val progress = (playbackPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val isPlaying = PlaybackManager.isPlaying()
    
    val songColor = Color(
        currentSong?.color?.toColorInt() ?: 0xFFFFFFFF.toInt()
    )

    var draggedItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggedOffset by remember { mutableFloatStateOf(0f) }
    var accumulatedOffset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(songColor)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Back button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            // MiniPlayer at top
            MiniPlayer(
                currentSong = currentSong,
                progress = progress,
                isPlaying = isPlaying,
                onMiniPlayerClick = onMiniPlayerClick,
                onPlayPauseClick = {
                    if (isPlaying) PlaybackManager.pause()
                    else PlaybackManager.resume()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Queue header with Clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (queue.isNotEmpty()) "Up Next (${queue.size})" else "Up Next",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(8.dp)
                )
                ClickableText(text = "Clear", onClick = { viewModel.clearQueue() })
            }

            Text(
                text = "Long press and drag to reorder",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Draggable queue list or empty state
            if (queue.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Queue is empty",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add songs using the + button",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(queue, key = { _, song -> song.id }) { index, song ->
                        val isDragging = draggedItemIndex == index
                        val elevation by animateDpAsState(
                            targetValue = if (isDragging) 8.dp else 0.dp,
                            label = "drag_elevation"
                        )

                        DraggableSongItem(
                            song = song,
                            isDragging = isDragging,
                            elevation = elevation,
                            dragOffset = if (isDragging) draggedOffset else 0f,
                            onDragStart = {
                                draggedItemIndex = index
                                accumulatedOffset = 0f
                            },
                            onDrag = { delta ->
                                accumulatedOffset += delta
                                draggedOffset = accumulatedOffset

                                // Calculate target index based on accumulated drag position
                                val itemHeight = 80f // Approximate height in pixels
                                val movement = (accumulatedOffset / itemHeight).toInt()
                                val currentDraggedIndex = draggedItemIndex ?: return@DraggableSongItem
                                val targetIndex = (currentDraggedIndex + movement).coerceIn(0, queue.size - 1)

                                if (targetIndex != currentDraggedIndex) {
                                    viewModel.reorderQueue(currentDraggedIndex, targetIndex)
                                    draggedItemIndex = targetIndex
                                    // Reset accumulated offset after reorder to prevent over-scrolling
                                    accumulatedOffset = 0f
                                    draggedOffset = 0f
                                }
                            },
                            onDragEnd = {
                                draggedItemIndex = null
                                draggedOffset = 0f
                                accumulatedOffset = 0f
                            },
                            onSongClick = { viewModel.selectSong(song) },
                            onDeleteClick = { viewModel.removeSongFromQueue(song) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DraggableSongItem(
    song: Song,
    isDragging: Boolean,
    elevation: androidx.compose.ui.unit.Dp,
    dragOffset: Float,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onSongClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer {
                translationY = if (isDragging) dragOffset else 0f
            }
            .zIndex(if (isDragging) 1f else 0f)
            .shadow(elevation, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { onDragStart() },
                    onDrag = { change, offset ->
                        change.consume()
                        onDrag(offset.y)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
            else
                Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Drag handle
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag to reorder",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.padding(end = 8.dp)
            )

            // Album art
            Image(
                painter = rememberAsyncImagePainter(song.image),
                contentDescription = "Album Art",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Song info
            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artists?.joinToString(", ") ?: "Unknown Artist",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Delete button
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove from queue",
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}
