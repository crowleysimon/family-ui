package com.crowleysimon.family.ui.prefs

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.crowleysimon.family.ui.components.FamilyHintBarStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FamilyPreferencesTest {

    @Test
    fun `read returns null when Panel provider is not installed`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertNull(FamilyPreferencesClient.read(context))
    }

    @Test
    fun `read parses theme and hint bar style from provider`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Robolectric.buildContentProvider(FakeFamilyPrefsProvider::class.java)
            .create(FamilyPreferencesContract.AUTHORITY)

        FakeFamilyPrefsProvider.theme = "DARK"
        FakeFamilyPrefsProvider.hint = "COMPACT"

        val prefs = FamilyPreferencesClient.read(context)
        assertEquals(
            FamilyPreferences(
                themeMode = FamilyThemeMode.DARK,
                hintBarStyle = FamilyHintBarStyle.COMPACT,
            ),
            prefs,
        )
    }

    @Test
    fun `parse helpers handle case and aliases`() {
        assertEquals(FamilyThemeMode.LIGHT, FamilyThemeMode.parseOrNull("light"))
        assertNull(FamilyThemeMode.parseOrNull("unknown"))
        assertEquals(FamilyHintBarStyle.DEFAULT, FamilyPreferencesClient.parseHintBarStyleOrNull("FULL"))
        assertEquals(FamilyHintBarStyle.OFF, FamilyPreferencesClient.parseHintBarStyleOrNull("off"))
        assertNull(FamilyPreferencesClient.parseHintBarStyleOrNull("bogus"))
    }

    class FakeFamilyPrefsProvider : ContentProvider() {
        companion object {
            var theme: String = "SYSTEM"
            var hint: String = "DEFAULT"
        }

        override fun onCreate(): Boolean = true

        override fun query(
            uri: Uri,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?,
        ): Cursor = MatrixCursor(FamilyPreferencesContract.PROJECTION).apply {
            addRow(arrayOf(theme, hint))
        }

        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
        override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
    }
}
