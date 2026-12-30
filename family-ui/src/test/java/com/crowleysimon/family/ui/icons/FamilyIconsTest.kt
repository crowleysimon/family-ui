package com.crowleysimon.family.ui.icons

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyIconsTest {
    @Test
    fun `all v2 icons build cleanly with 24x24 viewport, unique names, and non-empty paths`() {
        val allIcons = listOf(
            // Existing 17
            FamilyIcons.ChevronRight,
            FamilyIcons.ChevronLeft,
            FamilyIcons.ChevronDown,
            FamilyIcons.ChevronUp,
            FamilyIcons.ArrowLeft,
            FamilyIcons.ArrowRight,
            FamilyIcons.ArrowUp,
            FamilyIcons.ArrowDown,
            FamilyIcons.Asterisk,
            FamilyIcons.Add,
            FamilyIcons.Check,
            FamilyIcons.Play,
            FamilyIcons.Pause,
            FamilyIcons.Star,
            FamilyIcons.PushPin,
            FamilyIcons.MusicNote,
            FamilyIcons.Search,
            // New 36
            FamilyIcons.Close,
            FamilyIcons.MoreHorizontal,
            FamilyIcons.Refresh,
            FamilyIcons.Settings,
            FamilyIcons.Folder,
            FamilyIcons.FileText,
            FamilyIcons.FileImage,
            FamilyIcons.FileTable,
            FamilyIcons.FileAudio,
            FamilyIcons.FileVideo,
            FamilyIcons.FileGeneric,
            FamilyIcons.Paperclip,
            FamilyIcons.StarOutline,
            FamilyIcons.Mail,
            FamilyIcons.Send,
            FamilyIcons.Archive,
            FamilyIcons.Trash,
            FamilyIcons.UploadPending,
            FamilyIcons.SkipBack15,
            FamilyIcons.SkipForward30,
            FamilyIcons.Alarm,
            FamilyIcons.Timer,
            FamilyIcons.Stopwatch,
            FamilyIcons.Mic,
            FamilyIcons.Sun,
            FamilyIcons.Cloud,
            FamilyIcons.CloudRain,
            FamilyIcons.CloudStorm,
            FamilyIcons.Wind,
            FamilyIcons.Droplet,
            FamilyIcons.Location,
            FamilyIcons.Phone,
            FamilyIcons.Message,
            FamilyIcons.Globe,
            FamilyIcons.Bell,
            FamilyIcons.Brightness,
        )

        assertEquals(53, allIcons.size)
        val seenNames = mutableSetOf<String>()
        allIcons.forEach { icon ->
            assertTrue("Duplicate icon name: ${icon.name}", seenNames.add(icon.name))
            assertEquals("${icon.name} defaultWidth", 24.dp, icon.defaultWidth)
            assertEquals("${icon.name} defaultHeight", 24.dp, icon.defaultHeight)
            assertEquals("${icon.name} viewportWidth", 24f, icon.viewportWidth)
            assertEquals("${icon.name} viewportHeight", 24f, icon.viewportHeight)
            assertTrue("${icon.name} root must be non-empty", icon.root.size > 0)
        }
    }
}
