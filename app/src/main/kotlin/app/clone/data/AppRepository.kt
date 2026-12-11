package app.clone.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Rect
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.provider.MediaStore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** The six drawer categories. Names are placeholders until the brand step. */
enum class AppCategory(val title: String) {
    Social("Social"),
    Media("Media"),
    Games("Games"),
    Work("Work"),
    Tools("Tools"),
    Other("Other"),
}

data class AppInfo(
    val label: String,
    val packageName: String,
    val className: String,
    val category: AppCategory,
) {
    /** Stable key for lists and caches. */
    val key: String get() = "$packageName/$className"
}

/**
 * Reads installed launchable apps through the official LauncherApps service.
 * No QUERY_ALL_PACKAGES permission: LauncherApps and the <queries> block in the manifest are enough.
 */
class AppRepository(private val context: Context) {
    private val launcherApps: LauncherApps = context.getSystemService(LauncherApps::class.java)
    private val user: UserHandle = Process.myUserHandle()

    fun load(): List<AppInfo> =
        launcherApps.getActivityList(null, user)
            .filter { it.componentName.packageName != context.packageName }
            .map {
                AppInfo(
                    label = it.label?.toString().orEmpty(),
                    packageName = it.componentName.packageName,
                    className = it.componentName.className,
                    category = categoryOf(it.applicationInfo.category),
                )
            }
            .sortedBy { it.label.lowercase() }

    /** Emits whenever an app is installed, updated or removed. */
    fun changes(): Flow<Unit> = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackageAdded(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackageChanged(packageName: String?, user: UserHandle?) { trySend(Unit) }
            override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) { trySend(Unit) }
            override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) { trySend(Unit) }
        }
        launcherApps.registerCallback(callback)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }

    /** Returns false when the app could not be started (for example it was just uninstalled). */
    fun launch(app: AppInfo, sourceBounds: Rect? = null): Boolean =
        try {
            launcherApps.startMainActivity(ComponentName(app.packageName, app.className), user, sourceBounds, null)
            true
        } catch (e: SecurityException) {
            false
        } catch (e: IllegalStateException) {
            false
        }

    /** The user's own default phone, messages, browser and camera apps, found by intent, never by name. */
    fun defaultDockPackages(): List<String> {
        val pm = context.packageManager
        val intents = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://")),
            Intent(MediaStore.ACTION_IMAGE_CAPTURE),
        )
        return intents
            .mapNotNull { pm.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName }
            .filter { it != "android" } // the system chooser means "no default set"
            .distinct()
    }

    private fun categoryOf(category: Int): AppCategory = when (category) {
        ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.Social
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_IMAGE,
        ApplicationInfo.CATEGORY_NEWS -> AppCategory.Media
        ApplicationInfo.CATEGORY_GAME -> AppCategory.Games
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.Work
        ApplicationInfo.CATEGORY_MAPS,
        ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.Tools
        else -> AppCategory.Other // many apps declare no category; smarter sorting arrives in milestone A3
    }
}
