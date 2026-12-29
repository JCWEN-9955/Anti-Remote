package com.monuk7735.nope.remote.ui.library

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlin.math.floor

/**
 * Where the cells of a layout are drawn. Remotes are tall. In landscape the lower rows therefore
 * move next to the upper ones whenever that makes the keys larger. The layout itself never changes.
 *
 * [splitRow] is the first row of the right half, or the number of rows if there is only one part.
 */
class GridGeometry private constructor(
    private val cols: Int,
    private val rows: Int,
    private val splitRow: Int,
    val cell: DpSize,
) {
    private val isSplit = splitRow < rows
    private val secondPart = cell.width * cols + GAP

    /** As large as the cell allows, but never so wide that a key no longer looks like one. */
    val keySize: DpSize = run {
        val height = (min(cell.width, cell.height) - 8.dp).coerceIn(28.dp, 84.dp)
        DpSize((cell.width - 8.dp).coerceIn(height, height * 1.6f), height)
    }

    fun positionOf(target: Cell): DpOffset = if (target.row < splitRow) {
        DpOffset(cell.width * target.col, cell.height * target.row)
    } else {
        DpOffset(
            secondPart + cell.width * target.col,
            cell.height * (target.row - splitRow),
        )
    }

    /** The cell below a point. It may lie outside the layout. */
    fun cellAt(point: DpOffset): Cell {
        val isSecond = isSplit && point.x >= secondPart - GAP / 2
        val x = if (isSecond) point.x - secondPart else point.x
        val row = floor(point.y / cell.height).toInt()
        // A key dropped below the left half must not end up in the right one.
        if (isSplit && !isSecond && row >= splitRow) return Cell(-1, -1)
        return Cell(floor(x / cell.width).toInt(), if (isSecond) row + splitRow else row)
    }

    companion object {
        private val GAP = 20.dp

        fun of(layout: GridLayout, size: DpSize, splitRow: Int): GridGeometry {
            val whole = DpSize(size.width / layout.cols, size.height / layout.rows)
            val lines = maxOf(splitRow, layout.rows - splitRow)
            val split = DpSize((size.width - GAP) / 2 / layout.cols, size.height / lines)
            val isWorthIt = size.width > size.height &&
                splitRow < layout.rows &&
                min(split.width, split.height) > min(whole.width, whole.height)
            return if (isWorthIt) {
                GridGeometry(layout.cols, layout.rows, splitRow, split)
            } else {
                GridGeometry(layout.cols, layout.rows, layout.rows, whole)
            }
        }

        /** The row nearest to the middle that keeps the arrow keys, [navigation], together. */
        fun bestSplit(layout: GridLayout, navigation: Set<String>): Int {
            val rows = layout.cells.filterKeys { it in navigation }.values.map { it.row }
            val middle = (layout.rows + 1) / 2
            return (0..2).flatMap { listOf(middle + it, middle - it) }
                .filter { it in 1 until layout.rows }
                .firstOrNull { split -> rows.all { it < split } || rows.none { it < split } }
                ?: middle
        }
    }
}
