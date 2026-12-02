package com.crowleysimon.family.ui.status

import android.net.Uri

/**
 * Shared read-only ContentProvider contracts for the Launcher glanceable status strip.
 * Each sibling app owns its own authority and notifies its URI whenever its summary changes.
 */
object FamilyStatusContract {

    const val PATH_SUMMARY = "summary"

    /** Common formatted one-line text column supported by every status provider. */
    const val COL_TEXT = "text"

    object Weather {
        const val AUTHORITY = "com.crowleysimon.weather.status"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_SUMMARY")

        const val COL_TEMP_LABEL = "temp_label"
        const val COL_NEXT_RAIN_LABEL = "next_rain_label"
        const val COL_UPDATED_AT_MS = "updated_at_ms"

        val PROJECTION: Array<String> = arrayOf(
            COL_TEXT,
            COL_TEMP_LABEL,
            COL_NEXT_RAIN_LABEL,
            COL_UPDATED_AT_MS,
        )
    }

    object Clock {
        const val AUTHORITY = "com.crowleysimon.clock.status"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_SUMMARY")

        const val KIND_TIMER = "TIMER"
        const val KIND_ALARM = "ALARM"

        const val COL_KIND = "kind"
        const val COL_TARGET_EPOCH_MS = "target_epoch_ms"
        const val COL_LABEL = "label"

        val PROJECTION: Array<String> = arrayOf(
            COL_TEXT,
            COL_KIND,
            COL_TARGET_EPOCH_MS,
            COL_LABEL,
        )
    }

    object Notes {
        const val AUTHORITY = "com.crowleysimon.notes.status"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH_SUMMARY")

        const val COL_DUE_EPOCH_MS = "due_epoch_ms"
        const val COL_TITLE = "title"

        val PROJECTION: Array<String> = arrayOf(
            COL_TEXT,
            COL_DUE_EPOCH_MS,
            COL_TITLE,
        )
    }
}
