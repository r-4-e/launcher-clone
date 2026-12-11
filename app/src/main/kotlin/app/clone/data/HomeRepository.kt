package app.clone.data

import app.clone.core.grid.GridEngine
import app.clone.core.grid.GridItem
import app.clone.core.grid.GridSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeEntry(val item: GridItem, val app: AppInfo)

/**
 * Where the home layout lives. Milestone A0 uses the in-memory version below. Milestone A1 swaps in a
 * Room-backed class with the same interface (tables: pages, home_items), so no screen code changes.
 */
interface HomeRepository {
    val homeSpec: GridSpec
    val dockSpec: GridSpec
    val home: StateFlow<List<HomeEntry>>
    val dock: StateFlow<List<HomeEntry>>

    /** Fills an empty layout once: the user's default apps in the dock, the rest on the home page. */
    suspend fun seedIfEmpty(apps: List<AppInfo>, dockPackages: List<String>)
}

class InMemoryHomeRepository(
    override val homeSpec: GridSpec = GridSpec(cols = 4, rows = 6),
    override val dockSpec: GridSpec = GridSpec(cols = 4, rows = 1),
    /** Icons start on this row so the clock block has room above and reach stays low (one-handed use). */
    private val firstHomeRow: Int = 3,
) : HomeRepository {
    private val _home = MutableStateFlow<List<HomeEntry>>(emptyList())
    private val _dock = MutableStateFlow<List<HomeEntry>>(emptyList())
    override val home: StateFlow<List<HomeEntry>> = _home.asStateFlow()
    override val dock: StateFlow<List<HomeEntry>> = _dock.asStateFlow()

    override suspend fun seedIfEmpty(apps: List<AppInfo>, dockPackages: List<String>) {
        if (_home.value.isNotEmpty() || _dock.value.isNotEmpty() || apps.isEmpty()) return

        var nextId = 1L
        var dockItems = emptyList<GridItem>()
        val dockEntries = mutableListOf<HomeEntry>()
        for (pkg in dockPackages) {
            val app = apps.firstOrNull { it.packageName == pkg } ?: continue
            val item = GridItem(nextId, col = dockEntries.size, row = 0)
            dockItems = GridEngine.place(dockSpec, dockItems, item) ?: break
            dockEntries += HomeEntry(item, app); nextId++
        }

        var homeItems = emptyList<GridItem>()
        val homeEntries = mutableListOf<HomeEntry>()
        val inDock = dockEntries.map { it.app.key }.toSet()
        for (app in apps) {
            if (app.key in inDock) continue
            val n = homeEntries.size
            val item = GridItem(nextId, col = n % homeSpec.cols, row = firstHomeRow + n / homeSpec.cols)
            homeItems = GridEngine.place(homeSpec, homeItems, item) ?: break // page full: stop
            homeEntries += HomeEntry(item, app); nextId++
            if (homeEntries.size >= SEED_LIMIT) break
        }
        _dock.value = dockEntries
        _home.value = homeEntries
    }

    private companion object { const val SEED_LIMIT = 8 }
}
