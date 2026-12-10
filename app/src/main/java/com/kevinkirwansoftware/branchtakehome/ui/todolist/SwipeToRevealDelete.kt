package com.kevinkirwansoftware.branchtakehome.ui.todolist

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kevinkirwansoftware.branchtakehome.R
import kotlin.math.roundToInt

private enum class SwipeState { Closed, Open }

private val DeleteActionWidth = 72.dp

@Composable
internal fun SwipeToRevealDelete(
    onDeleteClick: () -> Unit,
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val deleteLabel = stringResource(R.string.todo_list_delete_item)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val openOffset = with(LocalDensity.current) { DeleteActionWidth.toPx() } * if (isRtl) 1f else -1f
    val state = remember(openOffset) {
        AnchoredDraggableState(
            initialValue = SwipeState.Closed,
            anchors = DraggableAnchors {
                SwipeState.Closed at 0f
                SwipeState.Open at openOffset
            },
        )
    }
    val offset = state.offset.takeUnless { it.isNaN() } ?: 0f

    Box(
        modifier = modifier
            .height(IntrinsicSize.Min)
            .clip(shape)
            .semantics {
                customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDeleteClick(); true })
            },
    ) {
        if (offset != 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(DeleteActionWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete),
                        contentDescription = deleteLabel,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offset.roundToInt(), 0) }
                .anchoredDraggable(state, Orientation.Horizontal)
                .background(containerColor),
        ) {
            content()
        }
    }
}
