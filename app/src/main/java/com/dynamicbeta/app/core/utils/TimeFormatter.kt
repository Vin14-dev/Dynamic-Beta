package com.dynamicbeta.app.core.utils

import java.util.Locale
import kotlin.math.max

object TimeFormatter {
    fun formatMediaTime(millis: Long): String {
        val safeMs = max(0L, millis)
        val totalSeconds = safeMs / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatCountdown(millis: Long): String {
        val safeMs = max(0L, millis)
        val totalSeconds = (safeMs + 999L) / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatCallDuration(totalSeconds: Long): String {
        val safeSec = max(0L, totalSeconds)
        val hours = safeSec / 3600L
        val minutes = (safeSec % 3600L) / 60L
        val seconds = safeSec % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun extractInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (parts.isEmpty()) return "?"
        val first = parts[0].firstOrNull()?.uppercaseChar() ?: return "?"
        val second = parts.getOrNull(1)?.firstOrNull()?.uppercaseChar()
        return if (second != null) "$first$second" else "$first"
    }
}
