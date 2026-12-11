package app.clone.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.clone.R
import app.clone.core.theme.Alpha
import app.clone.core.theme.AppTheme
import app.clone.core.theme.Layout
import app.clone.core.theme.Radius
import app.clone.core.theme.Space
import app.clone.data.AppCategory
import app.clone.data.AppInfo
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Screens S01 (home) and S04 (app page). Back never leaves the launcher; Home returns to the home page. */
@Composable
fun LauncherRoot(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showApps by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) { viewModel.goHome.collect { showApps = false } }
    BackHandler(enabled = true) { showApps = false } // a launcher has nothing behind it

    Box(
        Modifier
            .fillMaxSize()
            // keeps text readable on any wallpaper (token alpha, see design/contrast-report.md)
            .background(AppTheme.colors.scrim.copy(alpha = Alpha.ScrimWallpaper))
            .systemBarsPadding(),
    ) {
        HomeScreen(
            state = state,
            viewModel = viewModel,
            onOpenApps = { showApps = true },
        )
        AnimatedVisibility(
            visible = showApps,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            AppPage(state = state, viewModel = viewModel, onClose = { showApps = false })
        }
    }
}

@Composable
private fun HomeScreen(state: LauncherState, viewModel: LauncherViewModel, onOpenApps: () -> Unit) {
    val threshold = with(LocalDensity.current) { Space.s12.toPx() }
    var dragTotal by remember { mutableStateOf(0f) }

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onVerticalDrag = { _, dy -> dragTotal += dy },
                    onDragEnd = { if (dragTotal < -threshold) onOpenApps(); dragTotal = 0f },
                    onDragCancel = { dragTotal = 0f },
                )
            },
    ) {
        HomeClockBlock(Modifier.fillMaxWidth().padding(top = Space.s8))

        // Free-form grid: items are placed by cell, sized by the grid spec.
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Space.s2),
        ) {
            val cellW = maxWidth / state.homeSpec.cols
            val cellH = maxHeight / state.homeSpec.rows
            state.home.forEach { entry ->
                key(entry.item.id) {
                    AppIcon(
                        app = entry.app,
                        icons = viewModel.icons,
                        onLaunch = { viewModel.launch(it) },
                        modifier = Modifier
                            .offset(cellW * entry.item.col, cellH * entry.item.row)
                            .size(cellW * entry.item.spanX, cellH * entry.item.spanY),
                    )
                }
            }
        }

        // Keyboard / TalkBack alternative to the swipe-up gesture.
        val openLabel = stringResource(R.string.apps_open_page)
        Box(
            Modifier
                .fillMaxWidth()
                .height(Layout.MinTouchTarget)
                .clickable(role = Role.Button, onClick = onOpenApps)
                .semantics { contentDescription = openLabel },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(width = Space.s8, height = Space.s1)
                    .clip(Radius.pill)
                    .background(AppTheme.colors.onGlass.copy(alpha = Alpha.GlassStroke)),
            )
        }

        SearchPill(
            label = stringResource(R.string.search_hint),
            onClick = onOpenApps,
            modifier = Modifier.padding(horizontal = Space.s4),
        )
        Dock(
            entries = state.dock,
            icons = viewModel.icons,
            onLaunch = { viewModel.launch(it) },
            modifier = Modifier.padding(horizontal = Space.s4, vertical = Space.s3),
        )
    }
}

/** Large time and date. Updates on the minute. */
@Composable
private fun HomeClockBlock(modifier: Modifier = Modifier) {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    val locale = Locale.getDefault()
    val time = remember(now, locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(now) }
    val date = remember(now, locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(now) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = time, style = AppTheme.type.clockHome.copy(color = AppTheme.colors.onGlass))
        Text(text = date, style = AppTheme.type.title.copy(color = AppTheme.colors.onGlass))
    }
}

@Composable
private fun AppPage(state: LauncherState, viewModel: LauncherViewModel, onClose: () -> Unit) {
    val categories = AppCategory.entries
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val category = categories[selected]
    val visible = remember(state.apps, category) { state.apps.filter { it.category == category } }

    Column(Modifier.fillMaxSize().background(AppTheme.colors.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Space.s4, vertical = Space.s2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = category.title, style = AppTheme.type.headline.copy(color = AppTheme.colors.text))
            val backLabel = stringResource(R.string.apps_back_home)
            Box(
                Modifier
                    .height(Layout.MinTouchTarget)
                    .clip(Radius.pill)
                    .clickable(role = Role.Button, onClick = onClose)
                    .padding(horizontal = Space.s4),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = backLabel, style = AppTheme.type.body.copy(color = AppTheme.colors.accent))
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.loading -> AppGridSkeleton()
                visible.isEmpty() -> Text(
                    text = stringResource(R.string.apps_empty_category),
                    style = AppTheme.type.body.copy(color = AppTheme.colors.textMuted, textAlign = TextAlign.Center),
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize().padding(horizontal = Space.s2),
                ) {
                    items(visible, key = { it.key }) { app: AppInfo ->
                        AppIcon(
                            app = app,
                            icons = viewModel.icons,
                            onLaunch = { viewModel.launch(it) },
                            modifier = Modifier.fillMaxWidth().padding(vertical = Space.s2),
                        )
                    }
                }
            }
        }

        CategoryTabBar(categories = categories, selected = selected, onSelect = { selected = it })
    }
}

@Composable
private fun AppGridSkeleton() {
    val loadingLabel = stringResource(R.string.apps_loading)
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.s2)
            .semantics { contentDescription = loadingLabel },
    ) {
        items(SKELETON_COUNT) {
            Box(
                Modifier
                    .padding(Space.s3)
                    .size(Layout.DefaultIcon)
                    .clip(Radius.md)
                    .background(AppTheme.colors.surfaceRaised),
            )
        }
    }
}

@Composable
private fun CategoryTabBar(categories: List<AppCategory>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.s4, vertical = Space.s2)
            .height(Layout.TabBarHeight)
            .clip(Radius.pill)
            .background(AppTheme.colors.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        categories.forEachIndexed { index, category ->
            val description = stringResource(R.string.cd_category_tab, category.title, index + 1, categories.size)
            val isSelected = index == selected
            Column(
                Modifier
                    .weight(1f)
                    .height(Layout.TabBarHeight)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = category.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = AppTheme.type.label.copy(
                        color = if (isSelected) AppTheme.colors.accent else AppTheme.colors.textMuted,
                    ),
                )
                Box(
                    Modifier
                        .padding(top = Space.s1)
                        .size(width = Space.s6, height = Layout.Hairline * 2)
                        .background(if (isSelected) AppTheme.colors.accent else AppTheme.colors.surface),
                )
            }
        }
    }
}

private const val SKELETON_COUNT = 16
