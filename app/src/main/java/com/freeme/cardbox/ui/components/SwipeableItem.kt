package com.freeme.cardbox.ui.components

import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class SwipeState {
    COLLAPSED,
    REVEALED,
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableItem(
    modifier: Modifier = Modifier,
    swipeEnabled: Boolean = true,
    isRevealed: Boolean = false,
    onReveal: () -> Unit = {},
    onCollapse: () -> Unit = {},
    actionWidth: Dp = 80.dp,
    actions: @Composable BoxScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val actionWidthPx = with(density) { actionWidth.toPx() }

    // Remember updated callbacks to avoid stale closures
    val currentOnReveal by rememberUpdatedState(onReveal)
    val currentOnCollapse by rememberUpdatedState(onCollapse)

    val anchors =
        DraggableAnchors {
            SwipeState.COLLAPSED at 0f
            SwipeState.REVEALED at -actionWidthPx
        }

    val decayAnimationSpec: DecayAnimationSpec<Float> = exponentialDecay()

    val state =
        remember {
            AnchoredDraggableState(
                initialValue = if (isRevealed) SwipeState.REVEALED else SwipeState.COLLAPSED,
                anchors = anchors,
                positionalThreshold = { distance -> distance * 0.5f },
                velocityThreshold = { with(density) { 100.dp.toPx() } },
                snapAnimationSpec = tween(),
                decayAnimationSpec = decayAnimationSpec,
            )
        }

    // Sync external state to internal state
    androidx.compose.runtime.LaunchedEffect(isRevealed) {
        val target = if (isRevealed) SwipeState.REVEALED else SwipeState.COLLAPSED
        if (state.currentValue != target) {
            state.animateTo(target)
        }
    }

    // Sync internal state changes to external callbacks
    androidx.compose.runtime.LaunchedEffect(state) {
        androidx.compose.runtime
            .snapshotFlow { state.currentValue }
            .collect { value ->
                if (value == SwipeState.REVEALED) {
                    currentOnReveal()
                } else {
                    currentOnCollapse()
                }
            }
    }

    // Ensure anchors are updated if actionWidth changes (though density change usually triggers recompose)
    SideEffect {
        if (state.anchors != anchors) {
            state.updateAnchors(anchors)
        }
    }

    Box(
        modifier = modifier,
    ) {
        // Actions (Background)
        // Only visible when swiped
        Box(
            modifier =
                Modifier
                    .matchParentSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            actions()
        }

        // Content (Foreground)
        Box(
            modifier =
                Modifier
                    .offset {
                        IntOffset(
                            x = state.requireOffset().roundToInt(),
                            y = 0,
                        )
                    }.anchoredDraggable(
                        state = state,
                        orientation = Orientation.Horizontal,
                        enabled = swipeEnabled,
                    ),
        ) {
            content()
        }
    }
}
