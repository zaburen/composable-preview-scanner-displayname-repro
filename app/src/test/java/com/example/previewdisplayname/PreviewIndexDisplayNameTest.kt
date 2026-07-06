package com.example.previewdisplayname

import org.junit.Assert.assertEquals
import org.junit.Test
import sergio.sastre.composable.preview.scanner.android.AndroidComposablePreviewScanner

/**
 * All four tests assert the same thing: the scanned previews expose the display names that
 * their provider's getDisplayName(index) returns.
 *
 * On ComposablePreviewScanner 0.9.0 only the first one passes; the other three fail with
 *   expected:<[first, second]> but was:<[null, null]>
 */
class PreviewIndexDisplayNameTest {

    private fun previewIndexDisplayNamesInGroup(group: String): List<String?> =
        AndroidComposablePreviewScanner()
            .scanPackageTrees("com.example.previewdisplayname")
            .filterPreviews { it.group == group }
            .getPreviews()
            .map { it.previewIndexDisplayName }

    @Test
    fun `A - getDisplayName declared directly with nullable String return is resolved`() {
        assertEquals(
            listOf("first", "second"),
            previewIndexDisplayNamesInGroup("declared-nullable")
        )
    }

    @Test
    fun `B - getDisplayName declared directly with non-null String return is resolved`() {
        assertEquals(
            listOf("first", "second"),
            previewIndexDisplayNamesInGroup("declared-non-null")
        )
    }

    @Test
    fun `C - getDisplayName inherited from an interface default is resolved`() {
        assertEquals(
            listOf("first", "second"),
            previewIndexDisplayNamesInGroup("interface-inherited")
        )
    }

    @Test
    fun `D - getDisplayName inherited from an abstract superclass is resolved`() {
        assertEquals(
            listOf("first", "second"),
            previewIndexDisplayNamesInGroup("superclass-inherited")
        )
    }
}
