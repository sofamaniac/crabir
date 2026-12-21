package com.sofamaniac.crabir.ui.media.videoPlayer.controls

import androidx.annotation.OptIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.indicators.ProgressIndicator
import kotlinx.coroutines.CoroutineScope

@Composable
fun SeekProgressBar(
    player: Player, modifier: Modifier = Modifier,
    sliderColors: SliderColors = SliderDefaults.colors(),
) {
    ProgressSlider(player, modifier = modifier, colors = sliderColors)
}

/**
 * A Material3 [Slider] that displays the current position of the player.
 *
 * @param player The [Player] to get the progress from.
 * @param modifier The [Modifier] to be applied to the slider.
 * @param onValueChange An optional callback that is invoked continuously as the user drags the
 *   slider thumb. The lambda receives a `Float` representing the new progress value (from 0.0 to
 *   1.0). This can be used to display a preview of the seek position. You should not use this
 *   callback to update the slider's value, as this is handled internally.
 * @param onValueChangeFinished An optional callback that is invoked when the user has finished
 *   their interaction (by lifting their finger or tapping). The underlying `Player.seekTo`
 *   operation is performed internally just before this callback is invoked.
 * @param scope The [CoroutineScope] to use for listening to player progress updates.
 * @param colors [SliderColors] that will be used to resolve the colors used for this slider in
 *   different states. See [SliderDefaults.colors].
 * @param interactionSource the [MutableInteractionSource] representing the stream of
 *   [Interactions][androidx.compose.foundation.interaction.Interaction] for this slider. You can
 *   create and pass in your own `remember`ed instance to observe `Interactions` and customize the
 *   appearance / behavior of this slider in different states.
 */
@OptIn(UnstableApi::class)
@Composable
private fun ProgressSlider(
    player: Player?,
    modifier: Modifier = Modifier,
    onValueChange: ((Float) -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    scope: CoroutineScope = rememberCoroutineScope(),
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var sliderWidthPx by remember { mutableIntStateOf(0) }
    ProgressIndicator(player, totalTickCount = sliderWidthPx, scope) {
        var isDragging by remember { mutableStateOf(false) }
        var seekPosition by remember { mutableFloatStateOf(0f) }
        val state = rememberSliderState(
            value = if (isDragging) seekPosition else currentPositionProgress,
            steps = 0,
            trackRange = 0f..1f
        )
        LaunchedEffect(currentPositionProgress, seekPosition) {
            state.value = if (isDragging) seekPosition else currentPositionProgress
        }
        Slider(
            state = state,
            onValueChange = {
                isDragging = true
                seekPosition = it
                onValueChange?.invoke(it)
            },
            modifier = modifier.onSizeChanged { (w, _) -> sliderWidthPx = w },
            enabled = changingProgressEnabled,
            onValueChangeFinished = {
                updateCurrentPositionProgress(seekPosition)
                isDragging = false
                onValueChangeFinished?.invoke()
            },
            colors = colors,
            interactionSource = interactionSource,
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState,
                    drawStopIndicator = null,
                    modifier = modifier.height(4.dp)
                )
            },
            thumb = { _ ->
                SliderDefaults.Thumb(
                    interactionSource,
                    isVertical = false,
                    thumbSize = DpSize(height = 22.dp, width = 4.dp)
                )
            }
        )
    }
}
