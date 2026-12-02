package com.crowleysimon.family.ui.prefs

import android.app.UiModeManager
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.crowleysimon.family.ui.components.FamilyHintBarStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

/**
 * Shared contract for reading family-wide appearance defaults exposed by the
 * Panel app via a read-only ContentProvider.
 */
object FamilyPreferencesContract {
    const val AUTHORITY = "com.crowleysimon.panel.familyprefs"
    const val PATH_PREFS = "prefs"
    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_PREFS")

    const val COL_THEME_MODE = "theme_mode"
    const val COL_HINT_BAR_STYLE = "hint_bar_style"

    val PROJECTION: Array<String> = arrayOf(COL_THEME_MODE, COL_HINT_BAR_STYLE)
}

/** Family-wide theme preference wire enum matching every sibling app's ThemeMode. */
enum class FamilyThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    fun toUiNightMode(): Int = when (this) {
        SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
        LIGHT -> UiModeManager.MODE_NIGHT_NO
        DARK -> UiModeManager.MODE_NIGHT_YES
    }

    companion object {
        fun parseOrNull(raw: String?): FamilyThemeMode? = when (raw?.trim()?.uppercase()) {
            "SYSTEM" -> SYSTEM
            "LIGHT" -> LIGHT
            "DARK" -> DARK
            else -> null
        }
    }
}

/** Snapshot of shared family appearance defaults from Panel. */
data class FamilyPreferences(
    val themeMode: FamilyThemeMode,
    val hintBarStyle: FamilyHintBarStyle,
)

/**
 * Safe, read-only client for observing [FamilyPreferencesContract.CONTENT_URI].
 * Returns `null` gracefully whenever Panel is not installed or unavailable.
 */
object FamilyPreferencesClient {

    fun parseHintBarStyleOrNull(raw: String?): FamilyHintBarStyle? = when (raw?.trim()?.uppercase()) {
        "DEFAULT", "FULL" -> FamilyHintBarStyle.DEFAULT
        "COMPACT" -> FamilyHintBarStyle.COMPACT
        "OFF" -> FamilyHintBarStyle.OFF
        else -> null
    }

    fun read(context: Context): FamilyPreferences? = runCatching {
        context.contentResolver.query(
            FamilyPreferencesContract.CONTENT_URI,
            FamilyPreferencesContract.PROJECTION,
            null,
            null,
            null,
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            val themeIdx = cursor.getColumnIndex(FamilyPreferencesContract.COL_THEME_MODE)
            val hintIdx = cursor.getColumnIndex(FamilyPreferencesContract.COL_HINT_BAR_STYLE)
            val theme = if (themeIdx >= 0) {
                FamilyThemeMode.parseOrNull(cursor.getString(themeIdx))
            } else {
                null
            }
            val hint = if (hintIdx >= 0) {
                parseHintBarStyleOrNull(cursor.getString(hintIdx))
            } else {
                null
            }
            if (theme == null && hint == null) {
                null
            } else {
                FamilyPreferences(
                    themeMode = theme ?: FamilyThemeMode.SYSTEM,
                    hintBarStyle = hint ?: FamilyHintBarStyle.DEFAULT,
                )
            }
        }
    }.getOrNull()

    fun observe(context: Context): Flow<FamilyPreferences?> {
        val appContext = context.applicationContext
        return callbackFlow {
            trySend(read(appContext))
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    launch(Dispatchers.IO) {
                        trySend(read(appContext))
                    }
                }
            }
            val registered = runCatching {
                appContext.contentResolver.registerContentObserver(
                    FamilyPreferencesContract.CONTENT_URI,
                    true,
                    observer,
                )
                true
            }.getOrDefault(false)
            awaitClose {
                if (registered) {
                    runCatching {
                        appContext.contentResolver.unregisterContentObserver(observer)
                    }
                }
            }
        }
            .flowOn(Dispatchers.IO)
            .distinctUntilChanged()
    }
}
