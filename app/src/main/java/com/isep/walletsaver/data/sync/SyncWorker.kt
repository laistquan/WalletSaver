package com.isep.walletsaver.data.sync

import android.content.Context
import androidx.room.Room
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.isep.walletsaver.data.local.AppDatabase
import com.isep.walletsaver.data.repository.OfflineFirstPostRepository
import java.util.concurrent.TimeUnit

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "wallet_saver_db"
        ).build()

        return try {
            val repository = OfflineFirstPostRepository(
                postDao = db.postDao(),
                draftDao = db.draftDao(),
                syncQueueDao = db.syncQueueDao()
            )

            // Substitua o corpo deste lambda pela chamada real ao Firestore / API remota
            repository.flushPendingQueue { _ ->
                // Exemplo: retorna true quando o envio remoto for confirmado
                true
            }

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        } finally {
            db.close()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "wallet_saver_offline_sync"

        fun enqueueSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
