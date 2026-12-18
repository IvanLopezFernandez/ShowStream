package com.showstream.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlCleanerTest {

    @Test
    fun removesTags() {
        val html = "<p><b>Under the Dome</b> is the story of a small town.</p>"
        assertEquals("Under the Dome is the story of a small town.", HtmlCleaner.clean(html))
    }

    @Test
    fun decodesEntities() {
        assertEquals("Tom & Jerry \"Show\"", HtmlCleaner.clean("<p>Tom &amp; Jerry &quot;Show&quot;</p>"))
    }

    @Test
    fun keepsParagraphsSeparated() {
        assertEquals("Uno.\n\nDos.", HtmlCleaner.clean("<p>Uno.</p><p>Dos.</p>"))
    }
}
