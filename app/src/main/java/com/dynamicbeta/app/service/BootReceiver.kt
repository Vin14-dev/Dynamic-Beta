package com.dynamicbeta.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dynamicbeta.app.DynamicBetaApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val app = context.applicationContext as? DynamicBetaApplication ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Main.immediate).launch {
            try {
                val settings = app.settingsRepository.settings.first()
                if (settings.autoStartOnBoot &&
                    settings.isIslandEnabled &&
                    app.permissionManager.hasOverlayPermission()
                ) {
                    IslandOverlayService.start(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
