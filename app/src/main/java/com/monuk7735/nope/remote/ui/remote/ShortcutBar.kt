package com.monuk7735.nope.remote.ui.remote

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.monuk7735.nope.remote.integrated.AppShortcut
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.TvShortcut
import com.monuk7735.nope.remote.ui.Str

/** A tile of the bar. [iconKey] selects the brand; without one the label is shown as text. */
data class ShortcutTile(val id: String, val label: String, val iconKey: String?)

@Composable
fun AppShortcut.toTile() = ShortcutTile(
    id,
    RemoteI18n.localizedBoxPillLabel(iconKey, label, LocalAppLang.current),
    iconKey,
)

/** Keys that open an app look like the app, unless the user renamed them. */
@Composable
fun TvShortcut.toTile(): ShortcutTile {
    val label = RemoteI18n.localizedTvShortcutLabel(this, LocalAppLang.current)
    val brand = when (codeId) {
        "tv_youtube" -> "youtube"
        "tv_netflix" -> "netflix"
        else -> null
    }
    val isDefaultName = brand != null && label.contains(brand, ignoreCase = true)
    return ShortcutTile(id, label, brand.takeIf { isDefaultName })
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortcutBar(
    tiles: List<ShortcutTile>,
    isEditing: Boolean,
    onOpen: (String) -> Unit,
    onDetails: (String) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onRemove: (String) -> Unit,
    onAdd: () -> Unit,
    onToggleEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentTiles by rememberUpdatedState(tiles)
    val currentOnMove by rememberUpdatedState(onMove)
    var draggedId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    /** Swaps the dragged tile with a neighbour once it covers more than half of it. */
    fun onDrag(amount: Float) {
        val id = draggedId ?: return
        dragOffset += amount
        val index = currentTiles.indexOfFirst { it.id == id }
        val visible = listState.layoutInfo.visibleItemsInfo
        val dragged = visible.firstOrNull { it.key == id } ?: return
        val target = index + if (dragOffset > 0) 1 else -1
        val neighbour = visible.firstOrNull { it.key == currentTiles.getOrNull(target)?.id }
            ?: return
        val distance = neighbour.offset - dragged.offset
        if (kotlin.math.abs(dragOffset) > kotlin.math.abs(distance) * 0.6f) {
            currentOnMove(index, target)
            dragOffset -= distance
        }
    }

    val wobble = if (isEditing) rememberWobble() else null

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        userScrollEnabled = draggedId == null,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 20.dp),
    ) {
        itemsIndexed(tiles, key = { _, tile -> tile.id }) { index, tile ->
            val isDragged = tile.id == draggedId
            val lift by animateFloatAsState(if (isDragged) 1.08f else 1f, label = "lift")
            val removeLabel = Str.removeName(tile.label)
            val earlierLabel = Str.moveEarlier()
            val laterLabel = Str.moveLater()
            Box(
                Modifier
                    .then(if (isDragged) Modifier else Modifier.animateItem())
                    .zIndex(if (isDragged) 1f else 0f)
                    .graphicsLayer {
                        translationX = if (isDragged) dragOffset else 0f
                        // Neighbours lean the other way, like icons waiting to be moved.
                        val direction = if (index % 2 == 0) 1f else -1f
                        rotationZ = if (isDragged) 0f else (wobble?.value ?: 0f) * direction
                        scaleX = lift
                        scaleY = lift
                    }
                    .then(
                        if (!isEditing) {
                            Modifier
                        } else {
                            Modifier
                                .semantics {
                                    customActions = listOf(
                                        CustomAccessibilityAction(earlierLabel) {
                                            onMove(index, index - 1)
                                            true
                                        },
                                        CustomAccessibilityAction(laterLabel) {
                                            onMove(index, index + 1)
                                            true
                                        },
                                    )
                                }
                                .pointerInput(tile.id) {
                                    detectDragGestures(
                                        onDragStart = {
                                            draggedId = tile.id
                                            dragOffset = 0f
                                        },
                                        onDragEnd = { draggedId = null },
                                        onDragCancel = { draggedId = null },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            onDrag(amount.x)
                                        },
                                    )
                                }
                        },
                    ),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .height(44.dp)
                        .widthIn(min = 92.dp, max = 160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (isEditing) {
                                Modifier
                            } else {
                                Modifier.combinedClickable(
                                    role = Role.Button,
                                    onLongClickLabel = Str.details(),
                                    onLongClick = { onDetails(tile.id) },
                                    onClick = { onOpen(tile.id) },
                                )
                            },
                        ),
                ) {
                    if (tile.iconKey != null) {
                        BrandTile(
                            tile.iconKey,
                            tile.label,
                            Modifier
                                .height(44.dp)
                                .widthIn(min = 92.dp, max = 160.dp),
                        )
                    } else {
                        Box(
                            Modifier.padding(horizontal = 16.dp).height(44.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                tile.label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (isEditing) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 7.dp, y = (-5).dp)
                            .size(26.dp)
                            .background(MaterialTheme.colorScheme.background, CircleShape)
                            .padding(2.dp)
                            .background(MaterialTheme.colorScheme.error, CircleShape)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onRemove(tile.id) }
                            .semantics { contentDescription = removeLabel },
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
        item(key = "add") { TailButton(Icons.Rounded.Add, Str.addShortcut(), onAdd) }
        if (tiles.isNotEmpty() || isEditing) {
            item(key = "edit") {
                TailButton(
                    if (isEditing) Icons.Rounded.Check else Icons.Rounded.Edit,
                    if (isEditing) Str.done() else Str.editShortcuts(),
                    onToggleEditing,
                    isHighlighted = isEditing,
                )
            }
        }
    }
}

/** A slight swing in degrees that shows the shortcuts can be moved. */
@Composable
private fun rememberWobble(): State<Float> = rememberInfiniteTransition(label = "wobble")
    .animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(130), RepeatMode.Reverse),
        label = "wobble",
    )

@Composable
private fun TailButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    isHighlighted: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isHighlighted) colors.primary else colors.surfaceContainer,
        contentColor = if (isHighlighted) colors.onPrimary else colors.onSurfaceVariant,
        modifier = Modifier.size(44.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, label, modifier = Modifier.size(20.dp))
        }
    }
}
