package com.dynamicbeta.app.features.update

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dynamicbeta.app.BuildConfig
import java.util.concurrent.TimeUnit

class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val releaseService = GitHubReleaseService()
        val repository = UpdateRepository(applicationContext, releaseService)
        val checker = UpdateChecker(
            releaseService = releaseService,
            prefsStore = repository,
            notifier = null,
            installedVersionProvider = { BuildConfig.VERSION_NAME }
        )

        return when (val result = checker.checkForUpdate(force = true, notifyIfAvailable = false)) {
            is UpdateCheckResult.UpToDate,
            is UpdateCheckResult.UpdateAvailable -> Result.success()
            is UpdateCheckResult.Error -> when (result.type) {
                UpdateErrorType.NO_INTERNET,
                UpdateErrorType.TIMEOUT -> Result.retry()
                else -> Result.success()
            }
        }
    }

    companion object {
        private const val WORK_NAME = "dynamic_beta_github_update_check"

        fun schedulePeriodicCheck(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build()

            runCatching {
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }
    }
}