package com.monuk7735.nope.remote.ui.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.KeySurface
import com.monuk7735.nope.remote.ui.components.isShortScreen

data class Cell(val col: Int, val row: Int)

/** A key as the grid sees it, no matter which kind of remote it belongs to. */
data class GridKey(
    val id: String,
    val label: String,
    val icon: ImageVector?,
    val text: String?,
    val digit: Int?,
    val tint: Color = Color.Unspecified,
    val isNavigation: Boolean = false,
)

private fun List<GridKey>.navigationIds(): Set<String> =
    filter { it.isNavigation }.map { it.id }.toSet()

/**
 * The size of a layout and the place of every key on it. The two bottom corners are reserved for
 * the number pad and the remaining keys. By construction no two keys share a cell.
 */
data class GridLayout(val cols: Int, val rows: Int, val cells: Map<String, Cell>) {

    private fun isUsable(cell: Cell) = cell.col in 0 until cols &&
        cell.row in 0 until rows &&
        !(cell.row == rows - 1 && (cell.col == 0 || cell.col == cols - 1))

    private fun firstFree(): Cell? {
        val taken = cells.values.toSet()
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val cell = Cell(col, row)
                if (isUsable(cell) && cell !in taken) return cell
            }
        }
        return null
    }

    val isFull: Boolean get() = firstFree() == null

    fun add(id: String): GridLayout =
        if (id in cells) this else firstFree()?.let { copy(cells = cells + (id to it)) } ?: this

    fun remove(id: String): GridLayout = copy(cells = cells - id)

    /** Swaps places with the key that is already there. */
    fun move(id: String, target: Cell): GridLayout {
        val source = cells[id] ?: return this
        if (!isUsable(target) || source == target) return this
        val other = cells.entries.firstOrNull { it.value == target }?.key
        val moved = cells + (id to target)
        return copy(cells = if (other == null) moved else moved + (other to source))
    }

    /** Keys that no longer fit leave the grid. They stay available among the other keys. */
    fun resize(cols: Int, rows: Int): GridLayout {
        val resized = copy(cols = cols, rows = rows)
        return resized.copy(cells = cells.filterValues(resized::isUsable))
    }

    companion object {
        val COLS = 2..12
        val ROWS = 2..20

        /** Drops stored positions that overlap or lie outside. */
        fun of(cols: Int, rows: Int, cells: List<Pair<String, Cell>>): GridLayout {
            val empty = GridLayout(cols.coerceIn(COLS), rows.coerceIn(ROWS), emptyMap())
            val seen = HashSet<Cell>()
            return empty.copy(
                cells = cells.filter { (_, cell) -> empty.isUsable(cell) && seen.add(cell) }
                    .toMap(),
            )
        }
    }
}

private val KEY_SHAPE = RoundedCornerShape(20.dp)

@Composable
fun GridKeyLabel(key: GridKey, textOnly: Boolean) {
    val icon = key.icon
    if (icon != null && !textOnly) {
        Icon(icon, null, modifier = Modifier.size(25.dp))
        return
    }
    Text(
        key.text ?: key.label,
        style = if ((key.text ?: key.label).length <= 3) {
            MaterialTheme.typography.titleMedium
        } else {
            MaterialTheme.typography.labelMedium
        },
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(4.dp),
    )
}

/** Icon and name together, for lists where there is room for both. */
@Composable
private fun NamedKeyLabel(key: GridKey, textOnly: Boolean) {
    if (key.icon == null || textOnly) {
        GridKeyLabel(key, textOnly = true)
        return
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 6.dp),
    ) {
        Icon(key.icon, null, modifier = Modifier.size(24.dp))
        Text(
            key.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GridKey.contentColor(): Color =
    if (tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else tint

/** A finished remote. Keys without a place are reachable through the two bottom corners. */
@Composable
fun KeyGrid(
    keys: List<GridKey>,
    layout: GridLayout,
    onPress: (id: String, isRepeat: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    textOnly: Boolean = false,
) {
    var openSheet by remember { mutableStateOf<List<GridKey>?>(null) }
    var isNumberPad by remember { mutableStateOf(false) }
    val digits = remember(keys) {
        keys.filter { it.digit != null }.distinctBy { it.digit }.sortedBy { it.digit }
            .takeIf { it.size == 10 }.orEmpty()
    }
    val others = remember(keys, layout, digits) {
        val onNumberPad = digits.map { it.id }.toSet()
        keys.filter { it.id !in layout.cells && it.id !in onNumberPad }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val area = DpSize(maxWidth, maxHeight)
        val geometry = remember(layout, area, keys) {
            GridGeometry.of(layout, area, GridGeometry.bestSplit(layout, keys.navigationIds()))
        }
        val size = geometry.keySize

        @Composable
        fun Place(cell: Cell, content: @Composable () -> Unit) = Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(geometry.positionOf(cell).x, geometry.positionOf(cell).y)
                .size(geometry.cell),
        ) { content() }

        for (entry in keys) {
            val cell = layout.cells[entry.id] ?: continue
            key(entry.id) {
                Place(cell) {
                    KeySurface(
                        entry.label,
                        onPress = { onPress(entry.id, it) },
                        shape = KEY_SHAPE,
                        contentColor = entry.contentColor(),
                        modifier = Modifier.size(size),
                    ) { GridKeyLabel(entry, textOnly) }
                }
            }
        }
        if (digits.isNotEmpty()) {
            Place(Cell(0, layout.rows - 1)) {
                CornerButton(Icons.Rounded.Dialpad, Str.numbers(), size) {
                    isNumberPad = true
                    openSheet = digits
                }
            }
        }
        if (others.isNotEmpty()) {
            Place(Cell(layout.cols - 1, layout.rows - 1)) {
                CornerButton(Icons.Rounded.MoreHoriz, Str.otherKeys(), size) {
                    isNumberPad = false
                    openSheet = others
                }
            }
        }
    }

    openSheet?.let { shown ->
        KeyListSheet(shown, isNumberPad, textOnly, onPress) { openSheet = null }
    }
}

@Composable
private fun CornerButton(icon: ImageVector, label: String, size: DpSize, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.primary,
        contentColor = colors.onPrimary,
        modifier = Modifier.size(size),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(icon, label) }
    }
}

@Composable
private fun KeyListSheet(
    keys: List<GridKey>,
    isNumberPad: Boolean,
    textOnly: Boolean,
    onPress: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(if (isNumberPad) Str.numbers() else Str.otherKeys(), onDismiss, scrollable = false) {
        // Digits arrive as 0 to 9. A number pad has the zero in the middle of the last row.
        val ordered: List<GridKey?> =
            if (isNumberPad) keys.drop(1) + listOf(null, keys.first()) else keys
        val isShort = isShortScreen()
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (isShort && !isNumberPad) 5 else 3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(ordered) { entry ->
                if (entry == null) return@items
                KeySurface(
                    entry.label,
                    onPress = { onPress(entry.id, it) },
                    shape = KEY_SHAPE,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = entry.contentColor(),
                    modifier = Modifier.fillMaxWidth().height(
                        when {
                            !isNumberPad -> 72.dp
                            isShort -> 48.dp
                            else -> 60.dp
                        },
                    ),
                ) { NamedKeyLabel(entry, textOnly || isNumberPad) }
            }
        }
    }
}

/** Drag keys to move them, tap the cross to take them off, tap a chip below to put one back. */
@Composable
fun KeyGridEditor(
    keys: List<GridKey>,
    layout: GridLayout,
    onChange: (GridLayout) -> Unit,
    modifier: Modifier = Modifier,
    onDelete: ((String) -> Unit)? = null,
    textOnly: Boolean = false,
) {
    val currentLayout by rememberUpdatedState(layout)
    val currentOnChange by rememberUpdatedState(onChange)
    var draggedId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val outline = MaterialTheme.colorScheme.outlineVariant
    // Chosen once for a grid size. Moving a key must not move the rows around it.
    val splitRow = remember(layout.cols, layout.rows) {
        GridGeometry.bestSplit(layout, keys.navigationIds())
    }

    EditorPanes(
        modifier.fillMaxSize(),
        tray = { isVertical ->
            KeyTray(
                keys = keys.filter { it.id !in layout.cells },
                isVertical = isVertical,
                onPlace = { onChange(layout.add(it)) },
                onDelete = onDelete,
            )
        },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val area = DpSize(maxWidth, maxHeight)
            val geometry = remember(layout.cols, layout.rows, area, splitRow) {
                GridGeometry.of(layout, area, splitRow)
            }
            val size = geometry.keySize
            val density = LocalDensity.current

            Canvas(Modifier.fillMaxSize()) {
                val inset = 5.dp.toPx()
                for (row in 0 until layout.rows) {
                    for (col in 0 until layout.cols) {
                        val isReserved =
                            row == layout.rows - 1 && (col == 0 || col == layout.cols - 1)
                        val position = geometry.positionOf(Cell(col, row))
                        drawRoundRect(
                            color = if (isReserved) outline else outline.copy(alpha = 0.55f),
                            topLeft = Offset(position.x.toPx() + inset, position.y.toPx() + inset),
                            size = Size(
                                geometry.cell.width.toPx() - 2 * inset,
                                geometry.cell.height.toPx() - 2 * inset,
                            ),
                            cornerRadius = CornerRadius(16.dp.toPx()),
                        )
                    }
                }
            }

            for (entry in keys) {
                val cell = layout.cells[entry.id] ?: continue
                key(entry.id) {
                    val isDragged = entry.id == draggedId
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(geometry.positionOf(cell).x, geometry.positionOf(cell).y)
                            .size(geometry.cell)
                            .zIndex(if (isDragged) 1f else 0f)
                            .graphicsLayer {
                                if (isDragged) {
                                    translationX = dragOffset.x
                                    translationY = dragOffset.y
                                    scaleX = 1.1f
                                    scaleY = 1.1f
                                }
                            }
                            .pointerInput(entry.id, geometry) {
                                detectDragGestures(
                                    onDragStart = {
                                        draggedId = entry.id
                                        dragOffset = Offset.Zero
                                    },
                                    onDragCancel = { draggedId = null },
                                    onDragEnd = {
                                        val from = currentLayout.cells[entry.id]
                                        draggedId = null
                                        if (from != null) {
                                            val start = geometry.positionOf(from)
                                            val center = with(density) {
                                                DpOffset(
                                                    start.x + geometry.cell.width / 2 +
                                                        dragOffset.x.toDp(),
                                                    start.y + geometry.cell.height / 2 +
                                                        dragOffset.y.toDp(),
                                                )
                                            }
                                            currentOnChange(
                                                currentLayout.move(
                                                    entry.id,
                                                    geometry.cellAt(center),
                                                ),
                                            )
                                        }
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragOffset += amount
                                    },
                                )
                            },
                    ) {
                        Surface(
                            shape = KEY_SHAPE,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = entry.contentColor(),
                            modifier = Modifier.size(size),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                GridKeyLabel(entry, textOnly)
                            }
                        }
                        RemoveBadge(Str.removeName(entry.label), Modifier.align(Alignment.TopEnd)) {
                            onChange(layout.remove(entry.id))
                        }
                    }
                }
            }
        }
    }
}

/** The grid with the tray below it, or next to it in landscape. */
@Composable
private fun EditorPanes(
    modifier: Modifier,
    tray: @Composable (isVertical: Boolean) -> Unit,
    grid: @Composable () -> Unit,
) {
    if (isShortScreen()) {
        Row(modifier) {
            Box(Modifier.weight(1f)) { grid() }
            Box(Modifier.width(190.dp).fillMaxHeight()) { tray(true) }
        }
    } else {
        Column(modifier) {
            Box(Modifier.weight(1f)) { grid() }
            Box(Modifier.fillMaxWidth().height(64.dp)) { tray(false) }
        }
    }
}

@Composable
private fun RemoveBadge(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(4.dp)
            .background(MaterialTheme.colorScheme.error, CircleShape),
    ) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onError,
            modifier = Modifier.size(13.dp),
        )
    }
}

/** Keys that are not on the layout. Its size does not depend on how many there are. */
@Composable
private fun KeyTray(
    keys: List<GridKey>,
    isVertical: Boolean,
    onPlace: (String) -> Unit,
    onDelete: ((String) -> Unit)?,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            keys.isEmpty() -> Box(contentAlignment = Alignment.CenterStart) {
                Text(
                    Str.allKeysPlaced(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            isVertical -> LazyColumn(contentPadding = PaddingValues(horizontal = 12.dp)) {
                items(keys, key = { it.id }) { TrayChip(it, onPlace, onDelete) }
            }
            else -> LazyRow(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(keys, key = { it.id }) { TrayChip(it, onPlace, onDelete) }
            }
        }
    }
}

@Composable
private fun TrayChip(entry: GridKey, onPlace: (String) -> Unit, onDelete: ((String) -> Unit)?) {
    AssistChip(
        onClick = { onPlace(entry.id) },
        label = { Text(entry.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = entry.icon?.let { { Icon(it, null, modifier = Modifier.size(18.dp)) } },
        trailingIcon = onDelete?.let { delete ->
            {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = Str.deleteName(entry.label),
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable { delete(entry.id) },
                )
            }
        },
    )
}
