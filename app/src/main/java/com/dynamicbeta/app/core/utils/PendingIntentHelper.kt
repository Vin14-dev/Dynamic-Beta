package com.dynamicbeta.app.core.utils

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object PendingIntentHelper {

    fun sendSafely(context: Context, pendingIntent: PendingIntent?, fillInIntent: Intent? = null): Boolean {
        if (pendingIntent == null) return false
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val options = ActivityOptions.makeBasic().apply {
                    pendingIntentBackgroundActivityStartMode =
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                }
                pendingIntent.send(context, 0, fillInIntent, null, null, null, options.toBundle())
            } else if (fillInIntent != null) {
                pendingIntent.send(context, 0, fillInIntent)
            } else {
                pendingIntent.send()
            }
            true
        }.getOrElse {
            runCatching {
                if (fillInIntent != null) pendingIntent.send(context, 0, fillInIntent)
                else pendingIntent.send()
                true
            }.getOrDefault(false)
        }
    }
}
