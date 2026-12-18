package com.example.shopvisit.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.shopvisit.domain.usecase.SyncPendingShopVisits
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class RefreshVisitsWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val syncPendingShopVisits: SyncPendingShopVisits,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result = try {
        val syncResult = syncPendingShopVisits()
        if (syncResult.shouldRetry) Result.retry() else Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.retry()
    }

    companion object { const val WORK_NAME = "sync_shop_visits" }
}
