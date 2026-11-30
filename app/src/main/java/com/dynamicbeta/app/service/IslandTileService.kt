package com.dynamicbeta.app.service

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.dynamicbeta.app.DynamicBetaApplication
import kotlinx.coroutines.launch

class IslandTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileState()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        val app = applicationContext as? DynamicBetaApplication ?: return
        app.appScope.launch {
            app.settingsRepository.update { it.copy(tileRecoveryVerified = true) }
        }
        syncTileState()
    }

    override fun onTileRemoved() {
        super.onTileRemoved()
        val app = applicationContext as? DynamicBetaApplication ?: return
        app.controlsHelper.setLauncherIconVisible(true)
        app.appScope.launch {
            app.settingsRepository.update {
                it.copy(launcherIconHidden = false, tileRecoveryVerified = false)
            }
        }
    }

    override fun onClick() {
        super.onClick()
        val app = applicationContext as? DynamicBetaApplication ?: return
        val currentlyActive = IslandOverlayService.isRunning.value
        if (currentlyActive) {
            app.appScope.launch {
                app.settingsRepository.update { it.copy(isIslandEnabled = false) }
                IslandOverlayService.stop(app)
                syncTileState()
            }
        } else if (app.permissionManager.hasOverlayPermission()) {
            app.appScope.launch {
                app.settingsRepository.update { it.copy(isIslandEnabled = true) }
                IslandOverlayService.start(app)
                syncTileState()
            }
        } else {
            runCatching { startActivity(app.permissionManager.buildOverlaySettingsIntent()) }
        }
    }

    private fun syncTileState() {
        val tile = qsTile ?: return
        val running = IslandOverlayService.isRunning.value
        tile.state = if (running) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = "Dynamic Beta"
        tile.updateTile()
    }
}
