package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.GiiCardElevated
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiFocusRing
import com.example.ui.theme.GiiInkSolid
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.TvDimens

/**
 * 10-foot D-pad + touch focus modifier:
 * scales 1.07–1.09× over 160ms with a crisp white ring and elevation, while supporting
 * mouse hover, ripples, Enter/DPAD_CENTER activation, and focus callbacks.
 */
fun Modifier.tvFocusable(
    shape: Shape = RoundedCornerShape(TvDimens.CardRadius),
    scaleOnFocus: Float = 1.07f,
    ringColor: Color = GiiFocusRing,
    ringWidth: Dp = TvDimens.FocusBorderWidth,
    unfocusedBorder: BorderStroke? = null,
    onFocusedChange: ((Boolean) -> Unit)? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val active = (isFocused || isHovered) && enabled

    val scale by animateFloatAsState(
        targetValue = if (active) scaleOnFocus else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "tv_focus_scale"
    )

    val borderModifier = when {
        active -> Modifier.border(ringWidth, ringColor, shape)
        unfocusedBorder != null -> Modifier.border(unfocusedBorder, shape)
        else -> Modifier
    }

    this
        .zIndex(if (active) 2f else 0f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (active) {
                Modifier.shadow(
                    elevation = 14.dp,
                    shape = shape,
                    ambientColor = GiiPeriwinkle.copy(alpha = 0.45f),
                    spotColor = GiiPeriwinkle.copy(alpha = 0.5f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .then(borderModifier)
        .onFocusChanged { state -> onFocusedChange?.invoke(state.isFocused) }
        .onKeyEvent { event ->
            if (!enabled) return@onKeyEvent false
            if (event.type == KeyEventType.KeyUp &&
                (event.key == Key.DirectionCenter || event.key == Key.Enter || event.key == Key.NumPadEnter)
            ) {
                onClick()
                true
            } else {
                false
            }
        }
        .focusable(enabled = enabled, interactionSource = interactionSource)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = ringColor.copy(alpha = 0.3f)),
            onClick = onClick
        )
}

@Composable
fun cardScrimBrush(): Brush = remember {
    Brush.verticalGradient(
        0.0f to Color.Transparent,
        0.42f to Color(0x28090D18),
        0.72f to Color(0xB8090D18),
        1.0f to Color(0xF5090D18)
    )
}

@Composable
fun heroScrimBrush(): Brush = remember {
    Brush.horizontalGradient(
        0.0f to Color(0xF0090D18),
        0.45f to Color(0xAA090D18),
        0.78f to Color(0x45090D18),
        1.0f to Color(0x22090D18)
    )
}

@Composable
fun heroBottomScrimBrush(): Brush = remember {
    Brush.verticalGradient(
        0.0f to Color.Transparent,
        0.55f to Color(0x300C0E16),
        1.0f to GiiInkSolid.copy(alpha = 0.94f)
    )
}

fun Modifier.shimmerBackground(shape: Shape = RoundedCornerShape(TvDimens.CardRadius)): Modifier =
    composed {
        val transition = rememberInfiniteTransition(label = "shimmer_transition")
        val shift by transition.animateFloat(
            initialValue = -300f,
            targetValue = 900f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_shift"
        )
        val brush = Brush.linearGradient(
            colors = listOf(
                GiiCardSurface,
                GiiCardElevated,
                GiiCardSurface
            ),
            start = Offset(shift, 0f),
            end = Offset(shift + 320f, 180f)
        )
        this
            .clip(shape)
            .background(brush)
    }
