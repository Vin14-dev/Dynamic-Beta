package com.dynamicbeta.app

import android.app.Application
import com.dynamicbeta.app.core.permissions.PermissionManager
import com.dynamicbeta.app.core.system.SystemControlsHelper
import com.dynamicbeta.app.core.system.SystemNotificationHelper
import com.dynamicbeta.app.data.datasource.SettingsDataStore
import com.dynamicbeta.app.data.repository.SettingsRepository
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.features.alarm.ClockAlarmAdapter
import com.dynamicbeta.app.features.battery.BatteryIslandController
import com.dynamicbeta.app.features.bluetooth.BluetoothIslandController
import com.dynamicbeta.app.features.flashlight.FlashlightController
import com.dynamicbeta.app.features.lockscreen.LockscreenController
import com.dynamicbeta.app.features.music.MusicIslandController
import com.dynamicbeta.app.features.nfc.PaymentNfcController
import com.dynamicbeta.app.features.systemevents.SystemEventsController
import com.dynamicbeta.app.features.timer.ClockTimerAdapter
import com.dynamicbeta.app.features.update.GitHubReleaseService
import com.dynamicbeta.app.features.update.UpdateCheckWorker
import com.dynamicbeta.app.features.update.UpdateChecker
import com.dynamicbeta.app.features.update.UpdateDownloadManager
import com.dynamicbeta.app.features.update.UpdateRepository
import com.dynamicbeta.app.features.wifi.NetworkIslandController
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DynamicBetaApplication : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var settingsState: StateFlow<IslandSettings>
        private set

    lateinit var permissionManager: PermissionManager
        private set

    lateinit var controlsHelper: SystemControlsHelper
        private set

    lateinit var islandEngine: IslandEngine
        private set

    lateinit var musicController: MusicIslandController
        private set

    lateinit var clockTimerAdapter: ClockTimerAdapter
        private set

    lateinit var clockAlarmAdapter: ClockAlarmAdapter
        private set

    lateinit var batteryController: BatteryIslandController
        private set

    lateinit var bluetoothController: BluetoothIslandController
        private set

    lateinit var networkController: NetworkIslandController
        private set

    lateinit var flashlightController: FlashlightController
        private set

    lateinit var paymentNfcController: PaymentNfcController
        private set

    lateinit var systemEventsController: SystemEventsController
        private set

    lateinit var lockscreenController: LockscreenController
        private set

    lateinit var gitHubReleaseService: GitHubReleaseService
        private set

    lateinit var updateRepository: UpdateRepository
        private set

    lateinit var updateChecker: UpdateChecker
        private set

    lateinit var updateDownloadManager: UpdateDownloadManager
        private set

    override fun onCreate() {
        super.onCreate()
        SystemNotificationHelper.ensureChannels(this)

        settingsRepository = SettingsDataStore(this)
        settingsState = settingsRepository.settings.stateIn(
            scope = appScope,
            started = SharingStarted.Eagerly,
            initialValue = IslandSettings()
        )

        permissionManager = PermissionManager(this)
        controlsHelper = SystemControlsHelper(this)
        islandEngine = IslandEngine(
            scope = appScope,
            settingsFlow = settingsState
        )

        musicController = MusicIslandController(
            context = this,
            scope = appScope,
            controlsHelper = controlsHelper,
            islandEngine = islandEngine
        )

        clockTimerAdapter = ClockTimerAdapter(this, appScope, islandEngine)
        clockAlarmAdapter = ClockAlarmAdapter(this, islandEngine)
        batteryController = BatteryIslandController(this, settingsState, islandEngine)
        bluetoothController = BluetoothIslandController(this, permissionManager, settingsState, islandEngine)
        networkController = NetworkIslandController(this, settingsState, islandEngine)
        flashlightController = FlashlightController(this, settingsState, islandEngine)
        paymentNfcController = PaymentNfcController(this, settingsState, islandEngine)
        systemEventsController = SystemEventsController(this, permissionManager, settingsState, islandEngine)
        lockscreenController = LockscreenController(this, appScope, settingsState, islandEngine)

        gitHubReleaseService = GitHubReleaseService()
        updateRepository = UpdateRepository(this, gitHubReleaseService)
        updateChecker = UpdateChecker(
            releaseService = gitHubReleaseService,
            prefsStore = updateRepository,
            notifier = null,
            installedVersionProvider = { BuildConfig.VERSION_NAME }
        )
        updateDownloadManager = UpdateDownloadManager(this, appScope)
        UpdateCheckWorker.schedulePeriodicCheck(this)
    }

    fun startSystemMonitors() {
        batteryController.start()
        bluetoothController.start()
        networkController.start()
        flashlightController.start()
        paymentNfcController.start()
        systemEventsController.start()
        lockscreenController.start()
        musicController.start()
        clockAlarmAdapter.start()
    }

    fun stopSystemMonitors() {
        batteryController.stop()
        bluetoothController.stop()
        networkController.stop()
        flashlightController.stop()
        paymentNfcController.stop()
        systemEventsController.stop()
        lockscreenController.stop()
        musicController.stop()
        clockAlarmAdapter.stop()
    }
}