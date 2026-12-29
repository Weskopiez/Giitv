package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.MediaItem
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiGold
import com.example.ui.theme.GiiInkSolid
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.theme.GiiVoid
import com.example.ui.tvFocusable
import kotlinx.coroutines.delay

/**
 * Fullscreen playback integration surface ready for Media3/ExoPlayer.
 * Displays artwork backdrop, interactive transport controls, scrubber, and audio/subtitles picker.
 */
@Composable
fun PlayerOverlay(
    item: MediaItem,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    var isPlaying by remember { mutableStateOf(true) }
    var progressSeconds by remember { mutableFloatStateOf(134f) }
    val totalSeconds = 7680f // 2h 08m showcase timeline
    var showTracksDialog by remember { mutableStateOf(false) }
    var selectedAudio by remember { mutableStateOf("English (Dolby Atmos)") }
    var selectedSubtitle by remember { mutableStateOf("Off") }

    LaunchedEffect(isPlaying) {
        while (isPlaying && progressSeconds < totalSeconds) {
            delay(1000L)
            progressSeconds = (progressSeconds + 1f).coerceAtMost(totalSeconds)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GiiVoid)
            .testTag("player_overlay")
    ) {
        MediaArtwork(
            item = item,
            useBackdrop = true,
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.5f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to GiiVoid.copy(alpha = 0.85f),
                        0.45f to Color.Transparent,
                        1.0f to GiiVoid.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Back + title + preview badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .tvFocusable(
                            shape = CircleShape,
                            scaleOnFocus = 1.08f,
                            ringWidth = 2.dp,
                            onClick = onClose
                        )
                        .background(GiiPillSurface.copy(alpha = 0.85f))
                        .testTag("player_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_cd),
                        tint = GiiTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = GiiTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.releaseYear} • ${stringResource(R.string.player_quality_label)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GiiTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(GiiGold.copy(alpha = 0.16f))
                        .border(1.dp, GiiGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "PREVIEW SHELL",
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiGold
                    )
                }
            }

            // Center transport info card
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GiiInkSolid.copy(alpha = 0.72f))
                        .border(1.dp, GiiStrokeSubtle, RoundedCornerShape(20.dp))
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.player_demo_banner),
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiPeriwinkle
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.player_demo_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = GiiTextSecondary
                    )
                }
            }

            // Bottom scrubber + transport controls
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progressSeconds,
                    onValueChange = { progressSeconds = it },
                    valueRange = 0f..totalSeconds,
                    colors = SliderDefaults.colors(
                        thumbColor = GiiPeriwinkle,
                        activeTrackColor = GiiPeriwinkle,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(progressSeconds.toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiTextSecondary
                    )
                    Text(
                        text = "-${formatTime((totalSeconds - progressSeconds).toInt())}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GiiTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .tvFocusable(
                                shape = CircleShape,
                                scaleOnFocus = 1.1f,
                                onClick = { progressSeconds = (progressSeconds - 10f).coerceAtLeast(0f) }
                            )
                            .background(GiiPillSurface.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = stringResource(R.string.player_rewind_cd),
                            tint = GiiTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .tvFocusable(
                                shape = CircleShape,
                                scaleOnFocus = 1.1f,
                                onClick = { isPlaying = !isPlaying }
                            )
                            .background(GiiTextPrimary)
                            .testTag("player_play_pause_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(
                                if (isPlaying) R.string.player_pause_cd else R.string.player_play_cd
                            ),
                            tint = GiiVoid,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .tvFocusable(
                                shape = CircleShape,
                                scaleOnFocus = 1.1f,
                                onClick = { progressSeconds = (progressSeconds + 10f).coerceAtMost(totalSeconds) }
                            )
                            .background(GiiPillSurface.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = stringResource(R.string.player_forward_cd),
                            tint = GiiTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .tvFocusable(
                                shape = RoundedCornerShape(24.dp),
                                scaleOnFocus = 1.06f,
                                unfocusedBorder = BorderStroke(1.dp, GiiStrokeStrong),
                                onClick = { showTracksDialog = true }
                            )
                            .background(GiiPillSurface.copy(alpha = 0.85f))
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ClosedCaption,
                            contentDescription = null,
                            tint = GiiPeriwinkle,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedSubtitle.takeIf { it != "Off" } ?: stringResource(R.string.player_audio_subtitles),
                            style = MaterialTheme.typography.labelLarge,
                            color = GiiTextPrimary
                        )
                    }
                }
            }
        }
    }

    if (showTracksDialog) {
        TracksPickerDialog(
            selectedAudio = selectedAudio,
            selectedSubtitle = selectedSubtitle,
            onSelectAudio = { selectedAudio = it },
            onSelectSubtitle = { selectedSubtitle = it },
            onDismiss = { showTracksDialog = false }
        )
    }
}

@Composable
private fun TracksPickerDialog(
    selectedAudio: String,
    selectedSubtitle: String,
    onSelectAudio: (String) -> Unit,
    onSelectSubtitle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val audioTracks = listOf("English (Dolby Atmos)", "English (Stereo)", "French (5.1)")
    val subtitles = listOf("Off", "English [CC]", "Spanish", "French")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = GiiInkSolid,
            border = BorderStroke(1.dp, GiiStrokeStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.player_audio_subtitles),
                    style = MaterialTheme.typography.titleLarge,
                    color = GiiTextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text("Audio", style = MaterialTheme.typography.labelMedium, color = GiiPeriwinkle)
                Spacer(modifier = Modifier.height(8.dp))
                audioTracks.forEach { track ->
                    TrackOptionRow(
                        label = track,
                        selected = track == selectedAudio,
                        onClick = { onSelectAudio(track) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Subtitles", style = MaterialTheme.typography.labelMedium, color = GiiPeriwinkle)
                Spacer(modifier = Modifier.height(8.dp))
                subtitles.forEach { sub ->
                    TrackOptionRow(
                        label = sub,
                        selected = sub == selectedSubtitle,
                        onClick = { onSelectSubtitle(sub) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(14.dp),
                            onClick = onDismiss
                        )
                        .background(GiiPeriwinkle),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = GiiVoid
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackOptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .tvFocusable(
                shape = RoundedCornerShape(12.dp),
                scaleOnFocus = 1.03f,
                unfocusedBorder = BorderStroke(1.dp, if (selected) GiiPeriwinkle else GiiStrokeSubtle),
                onClick = onClick
            )
            .background(if (selected) GiiPeriwinkle.copy(alpha = 0.16f) else GiiCardSurface)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) GiiTextPrimary else GiiTextSecondary,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Text(
                text = "Active",
                style = MaterialTheme.typography.labelSmall,
                color = GiiPeriwinkle
            )
        }
    }
}

private fun formatTime(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) {
        String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s)
    } else {
        String.format(java.util.Locale.US, "%02d:%02d", m, s)
    }
}
