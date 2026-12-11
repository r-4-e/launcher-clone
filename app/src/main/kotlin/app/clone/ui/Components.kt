package app.clone.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Text
import app.clone.core.theme.AppTheme
import app.clone.core.theme.Layout
import app.clone.core.theme.Radius
import app.clone.core.theme.Space
import app.clone.data.AppInfo
import app.clone.data.HomeEntry
import app.clone.data.IconCache

/** App icon with an optional one-line label. Shows a plain tile while the icon loads. */
@Composable
fun AppIcon(
    app: AppInfo,
    icons: IconCache,
    onLaunch: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true,
) {
    val sizePx = with(LocalDensity.current) { Layout.DefaultIcon.roundToPx() }
    val bitmap: ImageBitmap? by produceState<ImageBitmap?>(null, app.key, sizePx) {
        value = icons.get(app, sizePx)
    }
    val loaded = bitmap
    Column(
        modifier = modifier
            .clip(Radius.md)
            .clickable(role = Role.Button) { onLaunch(app) }
            .semantics(mergeDescendants = true) { contentDescription = app.label }
            .padding(Space.s1),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (loaded != null) {
            Image(bitmap = loaded, contentDescription = null, modifier = Modifier.size(Layout.DefaultIcon))
        } else {
            Box(
                Modifier
                    .size(Layout.DefaultIcon)
                    .clip(Radius.md)
                    .background(AppTheme.colors.surfaceRaised),
            )
        }
        if (showLabel) {
            Text(
                text = app.label,
                style = AppTheme.type.label.copy(color = AppTheme.colors.onGlass, textAlign = TextAlign.Center),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Space.s1),
            )
        }
    }
}

/** Dock: one row of icons without labels. A border keeps it visible in dark mode (see design notes). */
@Composable
fun Dock(
    entries: List<HomeEntry>,
    icons: IconCache,
    onLaunch: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Layout.DockHeight)
            .clip(Radius.lg)
            .background(AppTheme.colors.surface)
            .border(Layout.Hairline, AppTheme.colors.border, Radius.lg)
            .padding(horizontal = Space.s2),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        entries.sortedBy { it.item.col }.forEach { entry ->
            AppIcon(entry.app, icons, onLaunch, showLabel = false)
        }
    }
}

/** Search entry point. In milestone A0 it opens the app page; real search arrives in A4. */
@Composable
fun SearchPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Layout.SearchPillHeight)
            .clip(Radius.pill)
            .background(AppTheme.colors.accent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = AppTheme.type.title.copy(color = AppTheme.colors.onAccent))
    }
}
