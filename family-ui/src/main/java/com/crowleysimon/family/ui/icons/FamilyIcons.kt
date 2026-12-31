package com.crowleysimon.family.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight Material-style rounded vector icons shared across the family apps
 * so UI badges, controls, and directional keycaps never rely on inconsistent
 * Unicode text glyphs or colour emoji.
 */
object FamilyIcons {
    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight", lineWidth = 2.4f) {
            moveTo(9.5f, 6.5f)
            lineTo(15f, 12f)
            lineTo(9.5f, 17.5f)
        }
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon("ChevronLeft", lineWidth = 2.4f) {
            moveTo(14.5f, 6.5f)
            lineTo(9f, 12f)
            lineTo(14.5f, 17.5f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        strokeIcon("ChevronDown", lineWidth = 2.4f) {
            moveTo(6.5f, 9.5f)
            lineTo(12f, 15f)
            lineTo(17.5f, 9.5f)
        }
    }

    val ChevronUp: ImageVector by lazy {
        strokeIcon("ChevronUp", lineWidth = 2.4f) {
            moveTo(6.5f, 14.5f)
            lineTo(12f, 9f)
            lineTo(17.5f, 14.5f)
        }
    }

    val ArrowLeft: ImageVector by lazy {
        strokeIcon("ArrowLeft", lineWidth = 2.5f) {
            moveTo(19f, 12f)
            lineTo(5f, 12f)
            moveTo(11f, 6f)
            lineTo(5f, 12f)
            lineTo(11f, 18f)
        }
    }

    val ArrowRight: ImageVector by lazy {
        strokeIcon("ArrowRight", lineWidth = 2.5f) {
            moveTo(5f, 12f)
            lineTo(19f, 12f)
            moveTo(13f, 6f)
            lineTo(19f, 12f)
            lineTo(13f, 18f)
        }
    }

    val ArrowUp: ImageVector by lazy {
        strokeIcon("ArrowUp", lineWidth = 2.5f) {
            moveTo(12f, 19f)
            lineTo(12f, 5f)
            moveTo(6f, 11f)
            lineTo(12f, 5f)
            lineTo(18f, 11f)
        }
    }

    val ArrowDown: ImageVector by lazy {
        strokeIcon("ArrowDown", lineWidth = 2.5f) {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(6f, 13f)
            lineTo(12f, 19f)
            lineTo(18f, 13f)
        }
    }

    val Asterisk: ImageVector by lazy {
        strokeIcon("Asterisk", lineWidth = 2.4f) {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(5.94f, 8.5f)
            lineTo(18.06f, 15.5f)
            moveTo(18.06f, 8.5f)
            lineTo(5.94f, 15.5f)
        }
    }

    val Add: ImageVector by lazy {
        strokeIcon("Add", lineWidth = 2.5f) {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", lineWidth = 2.6f) {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 6.82f)
                verticalLineTo(17.18f)
                curveTo(8f, 17.97f, 8.87f, 18.45f, 9.54f, 18.02f)
                lineTo(17.68f, 12.84f)
                curveTo(18.3f, 12.45f, 18.3f, 11.55f, 17.68f, 11.15f)
                lineTo(9.54f, 5.98f)
                curveTo(8.87f, 5.55f, 8f, 6.03f, 8f, 6.82f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                // Left bar (x = 6..10, y = 5..19, r = 1.5)
                moveTo(7.5f, 5f)
                horizontalLineTo(8.5f)
                curveTo(9.33f, 5f, 10f, 5.67f, 10f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(10f, 18.33f, 9.33f, 19f, 8.5f, 19f)
                horizontalLineTo(7.5f)
                curveTo(6.67f, 19f, 6f, 18.33f, 6f, 17.5f)
                verticalLineTo(6.5f)
                curveTo(6f, 5.67f, 6.67f, 5f, 7.5f, 5f)
                close()
                // Right bar (x = 14..18, y = 5..19, r = 1.5)
                moveTo(15.5f, 5f)
                horizontalLineTo(16.5f)
                curveTo(17.33f, 5f, 18f, 5.67f, 18f, 6.5f)
                verticalLineTo(17.5f)
                curveTo(18f, 18.33f, 17.33f, 19f, 16.5f, 19f)
                horizontalLineTo(15.5f)
                curveTo(14.67f, 19f, 14f, 18.33f, 14f, 17.5f)
                verticalLineTo(6.5f)
                curveTo(14f, 5.67f, 14.67f, 5f, 15.5f, 5f)
                close()
            }
        }.build()
    }

    val Star: ImageVector by lazy {
        ImageVector.Builder(
            name = "Star",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 17.27f)
                lineTo(16.15f, 19.78f)
                curveTo(16.91f, 20.24f, 17.84f, 19.56f, 17.64f, 18.7f)
                lineTo(16.54f, 13.98f)
                lineTo(20.21f, 10.8f)
                curveTo(20.88f, 10.22f, 20.52f, 9.12f, 19.64f, 9.05f)
                lineTo(14.81f, 8.64f)
                lineTo(12.92f, 4.18f)
                curveTo(12.58f, 3.37f, 11.42f, 3.37f, 11.08f, 4.18f)
                lineTo(9.19f, 8.63f)
                lineTo(4.36f, 9.04f)
                curveTo(3.48f, 9.11f, 3.12f, 10.21f, 3.79f, 10.79f)
                lineTo(7.46f, 13.97f)
                lineTo(6.36f, 18.69f)
                curveTo(6.16f, 19.55f, 7.09f, 20.23f, 7.85f, 19.77f)
                lineTo(12f, 17.27f)
                close()
            }
        }.build()
    }

    val PushPin: ImageVector by lazy {
        ImageVector.Builder(
            name = "PushPin",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16f, 9f)
                verticalLineTo(4f)
                horizontalLineTo(17f)
                curveTo(17.55f, 4f, 18f, 3.55f, 18f, 3f)
                curveTo(18f, 2.45f, 17.55f, 2f, 17f, 2f)
                horizontalLineTo(7f)
                curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
                curveTo(6f, 3.55f, 6.45f, 4f, 7f, 4f)
                horizontalLineTo(8f)
                verticalLineTo(9f)
                curveTo(8f, 10.66f, 6.66f, 12f, 5f, 12f)
                verticalLineTo(14f)
                horizontalLineTo(10.97f)
                verticalLineTo(21f)
                lineTo(12f, 22f)
                lineTo(13.03f, 21f)
                verticalLineTo(14f)
                horizontalLineTo(19f)
                verticalLineTo(12f)
                curveTo(17.34f, 12f, 16f, 10.66f, 16f, 9f)
                close()
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "MusicNote",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f)
                verticalLineTo(13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f)
                curveTo(6f, 19.21f, 7.79f, 21f, 10f, 21f)
                curveTo(12.21f, 21f, 14f, 19.21f, 14f, 17f)
                verticalLineTo(7f)
                horizontalLineTo(17f)
                curveTo(17.55f, 7f, 18f, 6.55f, 18f, 6f)
                verticalLineTo(4f)
                curveTo(18f, 3.45f, 17.55f, 3f, 17f, 3f)
                horizontalLineTo(12f)
                close()
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search", lineWidth = 2.3f) {
            moveTo(10.5f, 4f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 10.5f, 17f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 10.5f, 4f)
            moveTo(15.2f, 15.2f)
            lineTo(20f, 20f)
        }
    }

    // Navigation & UI

    val Close: ImageVector by lazy {
        strokeIcon("Close", lineWidth = 1.8f) {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val MoreHorizontal: ImageVector by lazy {
        strokeIcon("MoreHorizontal", lineWidth = 1.8f) {
            listOf(6f, 12f, 18f).forEach { cx ->
                moveTo(cx + 0.8f, 12f)
                arcTo(0.8f, 0.8f, 0f, isMoreThanHalf = true, isPositiveArc = false, cx - 0.8f, 12f)
                arcTo(0.8f, 0.8f, 0f, isMoreThanHalf = true, isPositiveArc = false, cx + 0.8f, 12f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh", lineWidth = 1.8f) {
            moveTo(19f, 10f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 18.2f, 16f)
            moveTo(19f, 5.5f)
            lineTo(19f, 10f)
            lineTo(14.5f, 10f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings", lineWidth = 1.8f) {
            // Outer gear silhouette (rounded octagon + inner hub)
            moveTo(12f, 9f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 15f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 9f)
            moveTo(12f, 3.5f)
            lineTo(12f, 5.5f)
            moveTo(12f, 18.5f)
            lineTo(12f, 20.5f)
            moveTo(3.5f, 12f)
            lineTo(5.5f, 12f)
            moveTo(18.5f, 12f)
            lineTo(20.5f, 12f)
            moveTo(6f, 6f)
            lineTo(7.4f, 7.4f)
            moveTo(16.6f, 16.6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(16.6f, 7.4f)
            moveTo(7.4f, 16.6f)
            lineTo(6f, 18f)
            moveTo(12f, 5.5f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 18.5f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 5.5f)
        }
    }

    // Files & Email

    val Folder: ImageVector by lazy {
        strokeIcon("Folder", lineWidth = 1.8f) {
            moveTo(3.5f, 7f)
            lineTo(9.5f, 7f)
            lineTo(11.5f, 9f)
            lineTo(20.5f, 9f)
            lineTo(20.5f, 18.5f)
            lineTo(3.5f, 18.5f)
            close()
        }
    }

    val FileText: ImageVector by lazy {
        strokeIcon("FileText", lineWidth = 1.8f) {
            moveTo(6f, 3.5f)
            lineTo(14f, 3.5f)
            lineTo(18.5f, 8f)
            lineTo(18.5f, 20.5f)
            lineTo(6f, 20.5f)
            close()
            moveTo(14f, 3.5f)
            lineTo(14f, 8f)
            lineTo(18.5f, 8f)
            moveTo(9f, 12f)
            lineTo(15.5f, 12f)
            moveTo(9f, 15.5f)
            lineTo(15.5f, 15.5f)
        }
    }

    val FileImage: ImageVector by lazy {
        strokeIcon("FileImage", lineWidth = 1.8f) {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
            moveTo(4f, 16f)
            lineTo(9f, 11f)
            lineTo(13.5f, 15.5f)
            lineTo(16f, 13f)
            lineTo(20f, 17f)
            moveTo(15.5f, 9f)
            arcTo(1.2f, 1.2f, 0f, isMoreThanHalf = true, isPositiveArc = false, 13.1f, 9f)
            arcTo(1.2f, 1.2f, 0f, isMoreThanHalf = true, isPositiveArc = false, 15.5f, 9f)
        }
    }

    val FileTable: ImageVector by lazy {
        strokeIcon("FileTable", lineWidth = 1.8f) {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 19f)
            lineTo(4f, 19f)
            close()
            moveTo(4f, 9.5f)
            lineTo(20f, 9.5f)
            moveTo(4f, 14.2f)
            lineTo(20f, 14.2f)
            moveTo(10f, 9.5f)
            lineTo(10f, 19f)
        }
    }

    val FileAudio: ImageVector by lazy {
        strokeIcon("FileAudio", lineWidth = 1.8f) {
            moveTo(6f, 3.5f)
            lineTo(14f, 3.5f)
            lineTo(18.5f, 8f)
            lineTo(18.5f, 20.5f)
            lineTo(6f, 20.5f)
            close()
            moveTo(13.5f, 10.5f)
            lineTo(13.5f, 16f)
            moveTo(13.5f, 10.5f)
            lineTo(16f, 11.2f)
            moveTo(13.5f, 16f)
            arcTo(1.7f, 1.7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 10.1f, 16f)
            arcTo(1.7f, 1.7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 13.5f, 16f)
        }
    }

    val FileVideo: ImageVector by lazy {
        strokeIcon("FileVideo", lineWidth = 1.8f) {
            moveTo(6f, 3.5f)
            lineTo(14f, 3.5f)
            lineTo(18.5f, 8f)
            lineTo(18.5f, 20.5f)
            lineTo(6f, 20.5f)
            close()
            moveTo(14f, 3.5f)
            lineTo(14f, 8f)
            lineTo(18.5f, 8f)
            moveTo(10f, 10.5f)
            lineTo(15f, 13f)
            lineTo(10f, 15.5f)
            close()
        }
    }

    val FileGeneric: ImageVector by lazy {
        strokeIcon("FileGeneric", lineWidth = 1.8f) {
            moveTo(6f, 3.5f)
            lineTo(14f, 3.5f)
            lineTo(18.5f, 8f)
            lineTo(18.5f, 20.5f)
            lineTo(6f, 20.5f)
            close()
            moveTo(14f, 3.5f)
            lineTo(14f, 8f)
            lineTo(18.5f, 8f)
        }
    }

    val Paperclip: ImageVector by lazy {
        strokeIcon("Paperclip", lineWidth = 1.8f) {
            moveTo(16.5f, 8.5f)
            lineTo(9.5f, 15.5f)
            arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12.5f, 18.5f)
            lineTo(19f, 12f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 14f, 7f)
            lineTo(7f, 14f)
            arcTo(4.9f, 4.9f, 0f, isMoreThanHalf = false, isPositiveArc = false, 14f, 21f)
            lineTo(19.5f, 15.5f)
        }
    }

    val StarOutline: ImageVector by lazy {
        strokeIcon("StarOutline", lineWidth = 1.8f) {
            moveTo(12f, 3.8f)
            lineTo(14.5f, 9f)
            lineTo(20.2f, 9.7f)
            lineTo(16f, 13.6f)
            lineTo(17.1f, 19.3f)
            lineTo(12f, 16.5f)
            lineTo(6.9f, 19.3f)
            lineTo(8f, 13.6f)
            lineTo(3.8f, 9.7f)
            lineTo(9.5f, 9f)
            close()
        }
    }

    val Mail: ImageVector by lazy {
        strokeIcon("Mail", lineWidth = 1.8f) {
            moveTo(3.5f, 6f)
            lineTo(20.5f, 6f)
            lineTo(20.5f, 18f)
            lineTo(3.5f, 18f)
            close()
            moveTo(3.5f, 7f)
            lineTo(12f, 13f)
            lineTo(20.5f, 7f)
        }
    }

    val Send: ImageVector by lazy {
        strokeIcon("Send", lineWidth = 1.8f) {
            moveTo(20.5f, 4f)
            lineTo(3.5f, 11f)
            lineTo(10.5f, 13.5f)
            lineTo(13f, 20.5f)
            close()
            moveTo(10.5f, 13.5f)
            lineTo(20.5f, 4f)
        }
    }

    val Archive: ImageVector by lazy {
        strokeIcon("Archive", lineWidth = 1.8f) {
            moveTo(3.5f, 5f)
            lineTo(20.5f, 5f)
            lineTo(20.5f, 8.5f)
            lineTo(3.5f, 8.5f)
            close()
            moveTo(5f, 8.5f)
            lineTo(5f, 19f)
            lineTo(19f, 19f)
            lineTo(19f, 8.5f)
            moveTo(9.5f, 12.5f)
            lineTo(14.5f, 12.5f)
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash", lineWidth = 1.8f) {
            moveTo(4.5f, 6.5f)
            lineTo(19.5f, 6.5f)
            moveTo(9f, 6.5f)
            lineTo(9f, 4f)
            lineTo(15f, 4f)
            lineTo(15f, 6.5f)
            moveTo(6.5f, 6.5f)
            lineTo(7.5f, 20f)
            lineTo(16.5f, 20f)
            lineTo(17.5f, 6.5f)
            moveTo(10.2f, 10.5f)
            lineTo(10.2f, 16f)
            moveTo(13.8f, 10.5f)
            lineTo(13.8f, 16f)
        }
    }

    val UploadPending: ImageVector by lazy {
        strokeIcon("UploadPending", lineWidth = 1.8f) {
            moveTo(12f, 16f)
            lineTo(12f, 5f)
            moveTo(7.5f, 9.5f)
            lineTo(12f, 5f)
            lineTo(16.5f, 9.5f)
            moveTo(5f, 19.5f)
            lineTo(19f, 19.5f)
        }
    }

    // Media & Time

    val SkipBack15: ImageVector by lazy {
        strokeIcon("SkipBack15", lineWidth = 1.8f) {
            moveTo(6f, 9f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6.5f, 16.5f)
            moveTo(6f, 4.5f)
            lineTo(6f, 9f)
            lineTo(10.5f, 9f)
        }
    }

    val SkipForward30: ImageVector by lazy {
        strokeIcon("SkipForward30", lineWidth = 1.8f) {
            moveTo(18f, 9f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 17.5f, 16.5f)
            moveTo(18f, 4.5f)
            lineTo(18f, 9f)
            lineTo(13.5f, 9f)
        }
    }

    val Alarm: ImageVector by lazy {
        strokeIcon("Alarm", lineWidth = 1.8f) {
            moveTo(12f, 6f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 20f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 6f)
            moveTo(12f, 9.5f)
            lineTo(12f, 13f)
            lineTo(14.5f, 14.5f)
            moveTo(4.5f, 6.5f)
            lineTo(7.5f, 3.8f)
            moveTo(19.5f, 6.5f)
            lineTo(16.5f, 3.8f)
        }
    }

    val Timer: ImageVector by lazy {
        strokeIcon("Timer", lineWidth = 1.8f) {
            moveTo(9.5f, 3.5f)
            lineTo(14.5f, 3.5f)
            moveTo(12f, 3.5f)
            lineTo(12f, 6f)
            moveTo(12f, 6f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 20f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 6f)
            moveTo(12f, 13f)
            lineTo(15.5f, 9.5f)
        }
    }

    val Stopwatch: ImageVector by lazy {
        strokeIcon("Stopwatch", lineWidth = 1.8f) {
            moveTo(12f, 6f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 20f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 6f)
            moveTo(10f, 3.5f)
            lineTo(14f, 3.5f)
            moveTo(17.5f, 7.5f)
            lineTo(19.5f, 5.5f)
            moveTo(12f, 9f)
            lineTo(12f, 13f)
        }
    }

    val Mic: ImageVector by lazy {
        strokeIcon("Mic", lineWidth = 1.8f) {
            moveTo(9f, 6.5f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15f, 6.5f)
            lineTo(15f, 11.5f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9f, 11.5f)
            close()
            moveTo(6.5f, 11.5f)
            arcTo(5.5f, 5.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 17.5f, 11.5f)
            moveTo(12f, 17f)
            lineTo(12f, 20.5f)
            moveTo(8.5f, 20.5f)
            lineTo(15.5f, 20.5f)
        }
    }

    // Weather & System

    val Sun: ImageVector by lazy {
        strokeIcon("Sun", lineWidth = 1.8f) {
            moveTo(12f, 8f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 16f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 8f)
            moveTo(12f, 3.5f)
            lineTo(12f, 5.2f)
            moveTo(12f, 18.8f)
            lineTo(12f, 20.5f)
            moveTo(3.5f, 12f)
            lineTo(5.2f, 12f)
            moveTo(18.8f, 12f)
            lineTo(20.5f, 12f)
            moveTo(6f, 6f)
            lineTo(7.2f, 7.2f)
            moveTo(16.8f, 16.8f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(16.8f, 7.2f)
            moveTo(7.2f, 16.8f)
            lineTo(6f, 18f)
        }
    }

    val Cloud: ImageVector by lazy {
        strokeIcon("Cloud", lineWidth = 1.8f) {
            moveTo(7f, 18f)
            lineTo(17.5f, 18f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 17f, 11f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7.4f, 10.5f)
            arcTo(3.8f, 3.8f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7f, 18f)
            close()
        }
    }

    val CloudRain: ImageVector by lazy {
        strokeIcon("CloudRain", lineWidth = 1.8f) {
            moveTo(7f, 15f)
            lineTo(17.5f, 15f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 17f, 8f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7.4f, 7.5f)
            arcTo(3.8f, 3.8f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7f, 15f)
            close()
            moveTo(8.5f, 17.5f)
            lineTo(7.5f, 20f)
            moveTo(12.5f, 17.5f)
            lineTo(11.5f, 20f)
            moveTo(16.5f, 17.5f)
            lineTo(15.5f, 20f)
        }
    }

    val CloudStorm: ImageVector by lazy {
        strokeIcon("CloudStorm", lineWidth = 1.8f) {
            moveTo(7f, 14.5f)
            lineTo(17.5f, 14.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 17f, 7.5f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7.4f, 7f)
            arcTo(3.8f, 3.8f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7f, 14.5f)
            close()
            moveTo(13f, 14.5f)
            lineTo(10.5f, 18f)
            lineTo(13.5f, 18f)
            lineTo(11.5f, 21f)
        }
    }

    val Wind: ImageVector by lazy {
        strokeIcon("Wind", lineWidth = 1.8f) {
            moveTo(4f, 9f)
            lineTo(15.5f, 9f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = false, 14f, 5.7f)
            moveTo(4f, 13f)
            lineTo(18f, 13f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16.5f, 16.3f)
            moveTo(4f, 17f)
            lineTo(11f, 17f)
        }
    }

    val Droplet: ImageVector by lazy {
        strokeIcon("Droplet", lineWidth = 1.8f) {
            moveTo(12f, 4f)
            lineTo(17.5f, 11.5f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6.5f, 11.5f)
            close()
        }
    }

    val Location: ImageVector by lazy {
        strokeIcon("Location", lineWidth = 1.8f) {
            moveTo(12f, 20.5f)
            lineTo(6.8f, 13.8f)
            arcTo(6.2f, 6.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17.2f, 13.8f)
            close()
            moveTo(12f, 8.2f)
            arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 12.4f)
            arcTo(2.1f, 2.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 8.2f)
        }
    }

    val Phone: ImageVector by lazy {
        strokeIcon("Phone", lineWidth = 1.8f) {
            moveTo(5.5f, 4.5f)
            lineTo(9f, 4.5f)
            lineTo(10.5f, 8.5f)
            lineTo(8.2f, 10.2f)
            arcTo(11f, 11f, 0f, isMoreThanHalf = false, isPositiveArc = false, 13.8f, 15.8f)
            lineTo(15.5f, 13.5f)
            lineTo(19.5f, 15f)
            lineTo(19.5f, 18.5f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 17.5f, 20.5f)
            arcTo(14f, 14f, 0f, isMoreThanHalf = false, isPositiveArc = true, 3.5f, 6.5f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 5.5f, 4.5f)
            close()
        }
    }

    val Message: ImageVector by lazy {
        strokeIcon("Message", lineWidth = 1.8f) {
            moveTo(4f, 5f)
            lineTo(20f, 5f)
            lineTo(20f, 16f)
            lineTo(9f, 16f)
            lineTo(4.5f, 20f)
            lineTo(4.5f, 16f)
            lineTo(4f, 16f)
            close()
        }
    }

    val Globe: ImageVector by lazy {
        strokeIcon("Globe", lineWidth = 1.8f) {
            moveTo(12f, 3.5f)
            arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 20.5f)
            arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 3.5f)
            moveTo(3.5f, 12f)
            lineTo(20.5f, 12f)
            moveTo(12f, 3.5f)
            arcTo(4.5f, 8.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 12f, 20.5f)
            moveTo(12f, 3.5f)
            arcTo(4.5f, 8.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 20.5f)
        }
    }

    val Bell: ImageVector by lazy {
        strokeIcon("Bell", lineWidth = 1.8f) {
            moveTo(6f, 16f)
            lineTo(18f, 16f)
            lineTo(16.5f, 13f)
            lineTo(16.5f, 9.5f)
            arcTo(4.5f, 4.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7.5f, 9.5f)
            lineTo(7.5f, 13f)
            close()
            moveTo(10f, 18.5f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 14f, 18.5f)
        }
    }

    val Brightness: ImageVector by lazy {
        strokeIcon("Brightness", lineWidth = 1.8f) {
            moveTo(12f, 8.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 15.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12f, 8.5f)
            moveTo(12f, 4f)
            lineTo(12f, 5.5f)
            moveTo(12f, 18.5f)
            lineTo(12f, 20f)
            moveTo(4f, 12f)
            lineTo(5.5f, 12f)
            moveTo(18.5f, 12f)
            lineTo(20f, 12f)
            moveTo(6.3f, 6.3f)
            lineTo(7.4f, 7.4f)
            moveTo(16.6f, 16.6f)
            lineTo(17.7f, 17.7f)
            moveTo(17.7f, 6.3f)
            lineTo(16.6f, 7.4f)
            moveTo(7.4f, 16.6f)
            lineTo(6.3f, 17.7f)
        }
    }

    private fun strokeIcon(
        name: String,
        lineWidth: Float,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = lineWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()
}
