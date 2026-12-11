package app.clone.core.grid

/**
 * Pure Kotlin grid logic for the home screen (no Android imports, so it is unit-testable).
 * Positions are in cells. An item covers [col, col + spanX) x [row, row + spanY).
 */
data class GridSpec(val cols: Int, val rows: Int) {
    init { require(cols >= 1 && rows >= 1) { "grid must have at least one cell" } }
}

data class Cell(val col: Int, val row: Int)

data class GridItem(
    val id: Long,
    val col: Int,
    val row: Int,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val z: Int = 0,
) {
    init {
        require(spanX >= 1 && spanY >= 1) { "span must be at least 1" }
        require(col >= 0 && row >= 0) { "position must not be negative" }
    }
    val endCol: Int get() = col + spanX
    val endRow: Int get() = row + spanY
}

data class ReflowResult(val placed: List<GridItem>, val dropped: List<GridItem>)

object GridEngine {

    fun inBounds(spec: GridSpec, item: GridItem): Boolean =
        item.endCol <= spec.cols && item.endRow <= spec.rows

    fun overlaps(a: GridItem, b: GridItem): Boolean =
        a.col < b.endCol && b.col < a.endCol && a.row < b.endRow && b.row < a.endRow

    /** True when [candidate] fits inside the grid and (unless [allowOverlap]) touches no other item. */
    fun isFree(
        spec: GridSpec,
        items: List<GridItem>,
        candidate: GridItem,
        allowOverlap: Boolean = false,
    ): Boolean {
        if (!inBounds(spec, candidate)) return false
        if (allowOverlap) return true
        return items.none { it.id != candidate.id && overlaps(it, candidate) }
    }

    /** First free top-left cell, scanning row by row, or null when the grid is full for that size. */
    fun firstFreeSpot(spec: GridSpec, items: List<GridItem>, spanX: Int = 1, spanY: Int = 1): Cell? {
        for (row in 0..(spec.rows - spanY)) {
            for (col in 0..(spec.cols - spanX)) {
                val probe = GridItem(id = Long.MIN_VALUE, col = col, row = row, spanX = spanX, spanY = spanY)
                if (isFree(spec, items, probe)) return Cell(col, row)
            }
        }
        return null
    }

    /** Adds [item]; returns the new list, or null when it does not fit. */
    fun place(
        spec: GridSpec,
        items: List<GridItem>,
        item: GridItem,
        allowOverlap: Boolean = false,
    ): List<GridItem>? {
        if (items.any { it.id == item.id }) return null
        return if (isFree(spec, items, item, allowOverlap)) items + item else null
    }

    /** Moves item [id] to a new top-left cell; returns null if the target is not allowed. */
    fun move(
        spec: GridSpec,
        items: List<GridItem>,
        id: Long,
        col: Int,
        row: Int,
        allowOverlap: Boolean = false,
    ): List<GridItem>? {
        val current = items.firstOrNull { it.id == id } ?: return null
        if (col < 0 || row < 0) return null
        val moved = current.copy(col = col, row = row)
        return if (isFree(spec, items, moved, allowOverlap)) items.map { if (it.id == id) moved else it } else null
    }

    /** Resizes item [id]; returns null if the new size is not allowed. */
    fun resize(
        spec: GridSpec,
        items: List<GridItem>,
        id: Long,
        spanX: Int,
        spanY: Int,
        allowOverlap: Boolean = false,
    ): List<GridItem>? {
        val current = items.firstOrNull { it.id == id } ?: return null
        if (spanX < 1 || spanY < 1) return null
        val resized = current.copy(spanX = spanX, spanY = spanY)
        return if (isFree(spec, items, resized, allowOverlap)) items.map { if (it.id == id) resized else it } else null
    }

    fun remove(items: List<GridItem>, id: Long): List<GridItem> = items.filterNot { it.id == id }

    /**
     * Re-fits items after the grid size changes. Items keep their cell when it still fits;
     * otherwise they take the first free spot, in reading order. Items that cannot fit anywhere
     * are returned in [ReflowResult.dropped] so the caller can tell the user instead of losing them silently.
     */
    fun reflow(newSpec: GridSpec, items: List<GridItem>): ReflowResult {
        val ordered = items.sortedWith(compareBy({ it.row }, { it.col }, { it.id }))
        val placed = mutableListOf<GridItem>()
        val dropped = mutableListOf<GridItem>()
        for (item in ordered) {
            if (isFree(newSpec, placed, item)) {
                placed += item
            } else {
                val spot = firstFreeSpot(newSpec, placed, item.spanX, item.spanY)
                if (spot != null) placed += item.copy(col = spot.col, row = spot.row) else dropped += item
            }
        }
        return ReflowResult(placed, dropped)
    }
}
