package com.monuk7735.nope.remote

import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.monuk7735.nope.remote.ui.library.Cell
import com.monuk7735.nope.remote.ui.library.GridGeometry
import com.monuk7735.nope.remote.ui.library.GridLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GridGeometryTest {
    private val portrait = DpSize(380.dp, 700.dp)
    private val landscape = DpSize(780.dp, 350.dp)

    private val dpad = listOf(
        "up" to Cell(2, 3),
        "left" to Cell(1, 4),
        "ok" to Cell(2, 4),
        "right" to Cell(3, 4),
        "down" to Cell(2, 5),
    )
    private val layout = GridLayout.of(5, 10, dpad + ("power" to Cell(2, 0)))

    private fun geometry(area: DpSize) =
        GridGeometry.of(layout, area, GridGeometry.bestSplit(layout, dpad.map { it.first }.toSet()))

    private fun GridGeometry.centerOf(target: Cell): DpOffset {
        val corner = positionOf(target)
        return DpOffset(corner.x + cell.width / 2, corner.y + cell.height / 2)
    }

    @Test
    fun everyCellIsFoundAgainAtItsCenter() {
        for (area in listOf(portrait, landscape)) {
            val geometry = geometry(area)
            for (row in 0 until layout.rows) {
                for (col in 0 until layout.cols) {
                    val cell = Cell(col, row)
                    assertEquals(cell, geometry.cellAt(geometry.centerOf(cell)))
                }
            }
        }
    }

    @Test
    fun everyCellLiesInsideTheArea() {
        for (area in listOf(portrait, landscape)) {
            val geometry = geometry(area)
            for (row in 0 until layout.rows) {
                for (col in 0 until layout.cols) {
                    val corner = geometry.positionOf(Cell(col, row))
                    assertTrue(corner.x >= 0.dp && corner.y >= 0.dp)
                    assertTrue(corner.x + geometry.cell.width <= area.width + 0.1.dp)
                    assertTrue(corner.y + geometry.cell.height <= area.height + 0.1.dp)
                }
            }
        }
    }

    @Test
    fun landscapeMakesTheKeysLargerWithoutSeparatingTheArrows() {
        val whole = GridGeometry.of(layout, landscape, layout.rows)
        val split = geometry(landscape)
        assertTrue(split.keySize.height > whole.keySize.height)

        // Up, OK and down stay directly below each other.
        val (up, ok, down) = listOf(Cell(2, 3), Cell(2, 4), Cell(2, 5)).map(split::positionOf)
        assertEquals(up.x, ok.x)
        assertEquals(ok.x, down.x)
        assertTrue(up.y < ok.y && ok.y < down.y)
    }

    @Test
    fun droppingOutsideTheGridChangesNothing() {
        for (area in listOf(portrait, landscape)) {
            val geometry = geometry(area)
            for (point in listOf(DpOffset((-30).dp, 10.dp), DpOffset(10.dp, area.height + 40.dp))) {
                assertEquals(layout, layout.move("ok", geometry.cellAt(point)))
            }
        }
    }

    @Test
    fun smallLayoutsWork() {
        val small = GridLayout.of(2, 2, listOf("a" to Cell(0, 0)))
        for (area in listOf(portrait, landscape)) {
            val geometry = GridGeometry.of(small, area, GridGeometry.bestSplit(small, emptySet()))
            assertEquals(Cell(1, 1), geometry.cellAt(geometry.centerOf(Cell(1, 1))))
        }
    }
}
