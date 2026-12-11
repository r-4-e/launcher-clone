package app.clone.core.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GridEngineTest {
    private val spec = GridSpec(cols = 4, rows = 6)

    @Test fun itemOutsideTheGridIsRejected() {
        assertFalse(GridEngine.inBounds(spec, GridItem(1, col = 3, row = 0, spanX = 2)))
        assertFalse(GridEngine.inBounds(spec, GridItem(1, col = 0, row = 5, spanY = 2)))
        assertTrue(GridEngine.inBounds(spec, GridItem(1, col = 2, row = 4, spanX = 2, spanY = 2)))
    }

    @Test fun overlapIsDetectedOnSharedCellsOnly() {
        val a = GridItem(1, 0, 0, 2, 2)
        assertTrue(GridEngine.overlaps(a, GridItem(2, 1, 1)))
        assertFalse(GridEngine.overlaps(a, GridItem(2, 2, 0))) // touches at an edge, no shared cell
        assertFalse(GridEngine.overlaps(a, GridItem(2, 0, 2)))
    }

    @Test fun placeRefusesOccupiedCellButAllowsWhenOverlapIsOn() {
        val items = listOf(GridItem(1, 0, 0))
        assertNull(GridEngine.place(spec, items, GridItem(2, 0, 0)))
        assertNotNull(GridEngine.place(spec, items, GridItem(2, 0, 0), allowOverlap = true))
    }

    @Test fun placeRefusesDuplicateId() {
        assertNull(GridEngine.place(spec, listOf(GridItem(1, 0, 0)), GridItem(1, 1, 1)))
    }

    @Test fun firstFreeSpotScansInReadingOrder() {
        val items = listOf(GridItem(1, 0, 0), GridItem(2, 1, 0))
        assertEquals(Cell(2, 0), GridEngine.firstFreeSpot(spec, items))
        assertEquals(Cell(2, 0), GridEngine.firstFreeSpot(spec, items, spanX = 2))
        assertEquals(Cell(0, 1), GridEngine.firstFreeSpot(spec, items, spanX = 3))
    }

    @Test fun firstFreeSpotReturnsNullWhenFull() {
        val full = (0 until 24).map { GridItem(it.toLong(), it % 4, it / 4) }
        assertNull(GridEngine.firstFreeSpot(spec, full))
    }

    @Test fun moveToFreeCellWorksAndIgnoresItself() {
        val items = listOf(GridItem(1, 0, 0, 2, 2))
        val moved = GridEngine.move(spec, items, 1, col = 1, row = 1) // overlaps its own old cells only
        assertEquals(GridItem(1, 1, 1, 2, 2), moved!!.single())
    }

    @Test fun moveOntoAnotherItemIsRefused() {
        val items = listOf(GridItem(1, 0, 0), GridItem(2, 1, 0))
        assertNull(GridEngine.move(spec, items, 1, 1, 0))
        assertNull(GridEngine.move(spec, items, 99, 0, 1)) // unknown id
        assertNull(GridEngine.move(spec, items, 1, -1, 0))
    }

    @Test fun resizeChecksBoundsAndNeighbours() {
        val items = listOf(GridItem(1, 0, 0), GridItem(2, 2, 0))
        assertNotNull(GridEngine.resize(spec, items, 1, 2, 1))
        assertNull(GridEngine.resize(spec, items, 1, 3, 1))   // would hit item 2
        assertNull(GridEngine.resize(spec, items, 2, 3, 1))   // would leave the grid
        assertNull(GridEngine.resize(spec, items, 1, 0, 1))   // invalid span
    }

    @Test fun reflowKeepsCellsThatStillFit() {
        val items = listOf(GridItem(1, 0, 0), GridItem(2, 3, 5))
        val result = GridEngine.reflow(GridSpec(4, 6), items)
        assertEquals(items.toSet(), result.placed.toSet())
        assertTrue(result.dropped.isEmpty())
    }

    @Test fun reflowMovesItemsThatNoLongerFit() {
        val items = listOf(GridItem(1, 0, 0), GridItem(2, 3, 5))
        val result = GridEngine.reflow(GridSpec(3, 3), items) // item 2 falls outside
        assertTrue(result.dropped.isEmpty())
        val moved = result.placed.first { it.id == 2L }
        assertEquals(Cell(1, 0), Cell(moved.col, moved.row))
    }

    @Test fun reflowReportsDroppedItemsInsteadOfLosingThemSilently() {
        val items = (0 until 6).map { GridItem(it.toLong(), it % 3, it / 3) }
        val result = GridEngine.reflow(GridSpec(2, 2), items) // room for 4
        assertEquals(4, result.placed.size)
        assertEquals(2, result.dropped.size)
        assertEquals(6, result.placed.size + result.dropped.size)
    }

    @Test fun reflowResultNeverOverlaps() {
        val items = (0 until 10).map { GridItem(it.toLong(), it % 4, it / 4) }
        val placed = GridEngine.reflow(GridSpec(3, 4), items).placed
        for (i in placed.indices) for (j in i + 1 until placed.size) {
            assertFalse(GridEngine.overlaps(placed[i], placed[j]))
        }
        assertTrue(placed.all { GridEngine.inBounds(GridSpec(3, 4), it) })
    }
}
