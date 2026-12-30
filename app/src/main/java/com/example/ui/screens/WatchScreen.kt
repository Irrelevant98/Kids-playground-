package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.VideoItem
import com.example.ui.components.AssetDrawables
import com.example.ui.components.EmptyStatePanel
import com.example.viewmodel.PlaygroundViewModel
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun WatchScreen(
    viewModel: PlaygroundViewModel,
    onOpenAdultGate: () -> Unit,
) {
    val allApproved by viewModel.approvedVideos.collectAsStateWithLifecycle()
    val categories = remember(allApproved) {
        listOf("All", "Saved") + allApproved.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }

    val videos = remember(allApproved, selectedCategory) {
        when (selectedCategory) {
            "All" -> allApproved
            "Saved" -> allApproved.filter { it.isSaved || it.isFavorite }
            else -> allApproved.filter { it.category == selectedCategory }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C0F1D)),
    ) {
        if (videos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyStatePanel(
                    icon = Icons.Filled.PlayCircle,
                    title = "No videos in $selectedCategory",
                    subtitle = "Save a video with the bookmark icon or ask a grown-up to approve more clips.",
                    actionLabel = "Show All",
                    onAction = { selectedCategory = "All" },
                )
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { videos.size })
            LaunchedEffect(selectedCategory) {
                pagerState.scrollToPage(0)
            }
            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("watch_vertical_pager"),
            ) { page ->
                val video = videos[page]
                VideoFeedPage(
                    video = video,
                    isActivePage = pagerState.currentPage == page,
                    pageIndex = page,
                    totalCount = videos.size,
                    onToggleFavorite = { viewModel.toggleVideoFavorite(video) },
                    onToggleSaved = { viewModel.toggleVideoSaved(video) },
                    onOpenExternal = { url -> viewModel.openUrlInExplore(url) },
                )
            }
        }

        // Top Floating Header & Category Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                    ),
                )
                .padding(top = 12.dp, bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Watch",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = Color(0xFF4FFFD4),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Ad-Free",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onOpenAdultGate,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .testTag("watch_adult_lock_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Adult Controls",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                cat,
                                color = if (selected) Color(0xFF0E1328) else Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White.copy(alpha = 0.15f),
                            selectedContainerColor = Color.White,
                        ),
                        border = null,
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoFeedPage(
    video: VideoItem,
    isActivePage: Boolean,
    pageIndex: Int,
    totalCount: Int,
    onToggleFavorite: () -> Unit,
    onToggleSaved: () -> Unit,
    onOpenExternal: (String) -> Unit,
) {
    var isPlaying by remember(video.id) { mutableStateOf(true) }
    var progress by remember(video.id) { mutableFloatStateOf(0.15f) }

    LaunchedEffect(isActivePage, isPlaying, video.id) {
        if (!isActivePage || !isPlaying || video.sourceType == "LOCAL_RECORDED") return@LaunchedEffect
        while (true) {
            delay(150L)
            progress = (progress + 0.008f).let { if (it > 1f) 0f else it }
        }
    }

    val drawableRes = AssetDrawables.byKey(video.artworkKey)
    val startColor = Color(video.gradientStartHex)
    val endColor = Color(video.gradientEndHex)

    val infiniteTransition = rememberInfiniteTransition(label = "video_bg_motion")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { isPlaying = !isPlaying },
    ) {
        // Video background: real VideoView for recorded local MP4, else rich animated visual card
        val localFileExists = !video.localPath.isNullOrBlank() && File(video.localPath).exists()
        if (video.sourceType == "LOCAL_RECORDED" && localFileExists && isActivePage) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.fromFile(File(video.localPath!!)))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            if (isPlaying) start()
                        }
                    }
                },
                update = { vv ->
                    if (isPlaying && !vv.isPlaying) vv.start()
                    if (!isPlaying && vv.isPlaying) vv.pause()
                },
                modifier = Modifier.fillMaxSize(),
            )
        } else if (drawableRes != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
            AsyncImage(
                model = drawableRes,
                contentDescription = video.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                startColor.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.82f),
                            ),
                        ),
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(startColor, endColor))),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.12f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * (0.2f + drift * 0.2f), size.height * 0.3f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.1f),
                        radius = size.minDimension * 0.3f,
                        center = Offset(size.width * (0.85f - drift * 0.18f), size.height * 0.52f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)),
                            ),
                        ),
                )
            }
        }

        // Subtle center play/pause indicator when paused
        if (!isPlaying) {
            Surface(
                color = Color.Black.copy(alpha = 0.5f),
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Paused, tap to play",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }

        // Right-side vertical action rail (TikTok-inspired, NO comments / NO share to strangers)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 84.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RailActionCircle(
                icon = if (video.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = if (video.isFavorite) "Loved" else "Like",
                tint = if (video.isFavorite) Color(0xFFFF5D73) else Color.White,
                testTag = "video_fav_button",
                onClick = onToggleFavorite,
            )
            RailActionCircle(
                icon = if (video.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                label = if (video.isSaved) "Saved" else "Save",
                tint = if (video.isSaved) Color(0xFFFFB020) else Color.White,
                testTag = "video_save_button",
                onClick = onToggleSaved,
            )
            RailActionCircle(
                icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                label = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                testTag = "video_play_toggle",
                onClick = { isPlaying = !isPlaying },
            )
            Surface(
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = "${pageIndex + 1}/$totalCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        // Bottom info overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 18.dp, end = 88.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = Color(0xFF14B894).copy(alpha = 0.9f),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = if (video.sourceType == "LOCAL_RECORDED") "Saved on Device" else "Adult Approved",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
                Surface(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "${video.category} • ${video.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = video.creator,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.88f),
            )
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            if (video.sourceType == "YOUTUBE_KIDS_LINK" && !video.externalUrl.isNullOrBlank()) {
                Button(
                    onClick = { onOpenExternal(video.externalUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF14182B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open in Safe Browser")
                }
            }

            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.28f),
            )
        }
    }
}

@Composable
private fun RailActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.36f))
                .testTag(testTag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
        )
    }
}
