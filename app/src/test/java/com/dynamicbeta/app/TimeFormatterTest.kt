package com.dynamicbeta.app

import com.dynamicbeta.app.core.utils.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun formatMediaTimeMatchesSpecification() {
        assertEquals("00:00", TimeFormatter.formatMediaTime(-100L))
        assertEquals("00:42", TimeFormatter.formatMediaTime(42_000L))
        assertEquals("03:28", TimeFormatter.formatMediaTime(208_000L))
        assertEquals("1:02:05", TimeFormatter.formatMediaTime(3_725_000L))
    }

    @Test
    fun formatCallDurationFormatsMinutesAndSeconds() {
        assertEquals("0:08", TimeFormatter.formatCallDuration(8L))
        assertEquals("12:34", TimeFormatter.formatCallDuration(754L))
        assertEquals("1:00:05", TimeFormatter.formatCallDuration(3605L))
    }

    @Test
    fun extractInitialsHandlesSingleAndMultipleWords() {
        assertEquals("B", TimeFormatter.extractInitials("Budi"))
        assertEquals("AS", TimeFormatter.extractInitials("Andi Saputra"))
        assertEquals("?", TimeFormatter.extractInitials("   "))
    }
}
