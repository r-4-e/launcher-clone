package app.clone.data

import android.content.ComponentName
import android.content.pm.PackageManager
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Bounded in-memory icon cache. Drawing happens off the main thread. */
class IconCache(private val packageManager: PackageManager, maxEntries: Int = 256) {
    private val cache = LruCache<String, ImageBitmap>(maxEntries)

    suspend fun get(app: AppInfo, sizePx: Int): ImageBitmap? {
        val key = "${app.key}@$sizePx"
        cache.get(key)?.let { return it }
        return withContext(Dispatchers.Default) {
            runCatching {
                packageManager
                    .getActivityIcon(ComponentName(app.packageName, app.className))
                    .toBitmap(sizePx, sizePx)
                    .asImageBitmap()
            }.getOrNull()?.also { cache.put(key, it) }
        }
    }

    fun clear() = cache.evictAll()
}
