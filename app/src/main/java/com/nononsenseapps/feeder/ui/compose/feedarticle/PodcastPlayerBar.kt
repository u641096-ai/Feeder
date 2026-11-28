package com.nononsenseapps.feeder.ui.compose.feedarticle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nononsenseapps.feeder.R
import com.nononsenseapps.feeder.model.PodcastPlayerState
import com.nononsenseapps.feeder.ui.compose.feed.PlainTooltipBox

@Composable
fun HideablePodcastPlayer(
    visibleState: MutableTransitionState<Boolean>,
    viewState: PodcastPlayerState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekTo: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        modifier = modifier,
        visibleState = visibleState,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(256)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(256)),
    ) {
        PodcastPlayerBar(
            viewState = viewState,
            onPlay = onPlay,
            onPause = onPause,
            onStop = onStop,
            onSeekBack = onSeekBack,
            onSeekForward = onSeekForward,
            onSeekTo = onSeekTo,
        )
    }
}

// [E-ink 개조] 시간 상단 초슬림 + 하단 [버튼 4개 + 긴 재생바] 1줄 통합 (20261128)
@Composable
fun PodcastPlayerBar(
    viewState: PodcastPlayerState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekTo: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sliderPosition by remember(viewState.audioUrl) { mutableFloatStateOf(0f) }
    var isDragging by remember(viewState.audioUrl) { mutableStateOf(false) }
    val containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)

    LaunchedEffect(viewState.positionMillis, viewState.audioUrl, isDragging) {
        if (!isDragging) {
            sliderPosition = viewState.positionMillis.toFloat()
        }
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            if (viewState.isLoading || viewState.isBuffering) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (viewState.errorMessage == null) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 160.dp, end = 12.dp, top = 2.dp),
                ) {
                    Text(
                        text = formatPodcastDuration(viewState.positionMillis),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = formatPodcastDuration(viewState.durationMillis),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 12.dp, bottom = 2.dp),
                ) {
                    PlainTooltipBox(tooltip = { Text(stringResource(R.string.stop_audio)) }) {
                        IconButton(
                            onClick = onStop,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                Icons.Default.Stop,
                                contentDescription = stringResource(R.string.stop_audio),
                            )
                        }
                    }





                                        Crossfade(targetState = viewState.isPlaying) { playing ->
                        if (playing) {
                            PlainTooltipBox(tooltip = { Text(stringResource(R.string.pause_audio)) }) {
                                IconButton(
                                    onClick = onPause,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Pause,
                                        contentDescription = stringResource(R.string.pause_audio),
                                    )
                                }
                            }
                        } else {
                            PlainTooltipBox(tooltip = { Text(stringResource(R.string.play_audio)) }) {
                                IconButton(
                                    onClick = onPlay,
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = stringResource(R.string.play_audio),
                                    )
                                }
                            }
                        }
                    }
                    PlainTooltipBox(tooltip = { Text(stringResource(R.string.seek_back_10_seconds)) }) {
                        IconButton(
                            onClick = onSeekBack,
                            enabled = viewState.canSeek,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                Icons.Default.Replay10,
                                contentDescription = stringResource(R.string.seek_back_10_seconds),
                            )
                        }
                    }
                    PlainTooltipBox(tooltip = { Text(stringResource(R.string.seek_forward_10_seconds)) }) {
                        IconButton(
                            onClick = onSeekForward,
                            enabled = viewState.canSeek,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                Icons.Default.Forward10,
                                contentDescription = stringResource(R.string.seek_forward_10_seconds),
                            )
                        }
                    }

                    Slider(
                        value = sliderPosition.coerceIn(0f, viewState.durationMillis.toFloat().coerceAtLeast(0f)),
                        onValueChange = {
                            isDragging = true
                            sliderPosition = it
                        },
                        onValueChangeFinished = {
                            isDragging = false
                            onSeekTo(sliderPosition.toInt())
                        },
                        valueRange = 0f..viewState.durationMillis.toFloat().coerceAtLeast(0f),
                        enabled = viewState.canSeek,
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(32.dp)
                                .padding(start = 8.dp),
                    )
                }
            } else {
                Text(
                    text = viewState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}

private fun formatPodcastDuration(totalMillis: Int): String {
    val totalSeconds = (totalMillis / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
