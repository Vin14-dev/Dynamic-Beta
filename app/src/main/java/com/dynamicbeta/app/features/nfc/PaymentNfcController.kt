package com.dynamicbeta.app.features.nfc

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.os.Build
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import com.dynamicbeta.app.island.SystemEventKind
import kotlinx.coroutines.flow.StateFlow

class PaymentNfcController(
    private val context: Context,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private var isRegistered = false

    private val nfcReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action != NfcAdapter.ACTION_ADAPTER_STATE_CHANGED) return
            if (!settingsFlow.value.nfcEnabled) return
            val state = intent.getIntExtra(NfcAdapter.EXTRA_ADAPTER_STATE, NfcAdapter.STATE_OFF)
            val durationMs = settingsFlow.value.transientBannerSeconds * 1000L
            when (state) {
                NfcAdapter.STATE_ON -> {
                    islandEngine.updateActivity(
                        type = IslandActivityType.SYSTEM_EVENT,
                        activity = IslandActivity.SystemEvent(
                            kind = SystemEventKind.NFC_ON,
                            title = "NFC Aktif",
                            subtitle = "Layanan NFC siap digunakan"
                        ),
                        autoDismissAfterMs = durationMs
                    )
                }
                NfcAdapter.STATE_OFF -> {
                    islandEngine.updateActivity(
                        type = IslandActivityType.SYSTEM_EVENT,
                        activity = IslandActivity.SystemEvent(
                            kind = SystemEventKind.NFC_OFF,
                            title = "NFC Nonaktif",
                            subtitle = "Layanan NFC dimatikan"
                        ),
                        autoDismissAfterMs = durationMs
                    )
                }
            }
        }
    }

    fun start() {
        if (isRegistered) return
        val filter = IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(nfcReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(nfcReceiver, filter)
            }
            isRegistered = true
        }
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(nfcReceiver) }
        isRegistered = false
    }
}