package app.clone.ui

import android.app.Application
import android.graphics.Rect
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.clone.core.grid.GridSpec
import app.clone.data.AppInfo
import app.clone.data.AppRepository
import app.clone.data.HomeEntry
import app.clone.data.HomeRepository
import app.clone.data.IconCache
import app.clone.data.InMemoryHomeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LauncherState(
    val loading: Boolean = true,
    val apps: List<AppInfo> = emptyList(),
    val home: List<HomeEntry> = emptyList(),
    val dock: List<HomeEntry> = emptyList(),
    val homeSpec: GridSpec = GridSpec(4, 6),
    val dockSpec: GridSpec = GridSpec(4, 1),
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val appRepository = AppRepository(application)
    private val homeRepository: HomeRepository = InMemoryHomeRepository()

    val icons = IconCache(application.packageManager)

    /** null = still loading the first time. */
    private val installed = MutableStateFlow<List<AppInfo>?>(null)

    val state: StateFlow<LauncherState> = combine(
        installed, homeRepository.home, homeRepository.dock,
    ) { apps, home, dock ->
        val keys = apps.orEmpty().map { it.key }.toSet()
        LauncherState(
            loading = apps == null,
            apps = apps.orEmpty(),
            // an app removed while we run disappears from the layout until the layout store (A1) cleans up
            home = home.filter { it.app.key in keys },
            dock = dock.filter { it.app.key in keys },
            homeSpec = homeRepository.homeSpec,
            dockSpec = homeRepository.dockSpec,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LauncherState())

    private val _goHome = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /** Fires when the Home button is pressed while the launcher is already open. */
    val goHome: SharedFlow<Unit> = _goHome.asSharedFlow()

    init {
        viewModelScope.launch {
            appRepository.changes().onStart { emit(Unit) }.collect {
                val list = withContext(Dispatchers.Default) { appRepository.load() }
                homeRepository.seedIfEmpty(list, appRepository.defaultDockPackages())
                installed.value = list
                icons.clear() // an updated app may have a new icon
            }
        }
    }

    fun onHomePressed() { _goHome.tryEmit(Unit) }

    /** Returns false if the app could not be started. */
    fun launch(app: AppInfo, bounds: Rect? = null): Boolean = appRepository.launch(app, bounds)
}
