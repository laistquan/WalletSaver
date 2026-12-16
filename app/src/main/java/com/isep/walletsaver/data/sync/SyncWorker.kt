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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.isep.walletsaver.data.local.AppDatabase
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.repository.OfflineFirstPostRepository
import com.isep.walletsaver.data.repository.OutcomePayload
import com.isep.walletsaver.data.repository.SyncActionTypes
import com.isep.walletsaver.data.repository.VotePayload
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun doWork(): Result {
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "wallet_saver_db"
        ).build()

        return try {
            val firestore = FirebaseFirestore.getInstance()
            val repository = OfflineFirstPostRepository(
                postDao = db.postDao(),
                draftDao = db.draftDao(),
                syncQueueDao = db.syncQueueDao(),
                json = json
            )

            repository.flushPendingQueue { action ->
                when (action.actionType) {
                    SyncActionTypes.CREATE_POST -> {
                        val post = json.decodeFromString<PurchasePostEntity>(action.payloadJson)
                        val docData = mapOf(
                            "id" to post.id,
                            "authorId" to post.authorId,
                            "authorNickname" to post.authorNickname,
                            "authorAvatarUrl" to post.authorAvatarUrl,
                            "title" to post.title,
                            "price" to post.price,
                            "currency" to post.currency,
                            "purchaseReason" to post.purchaseReason,
                            "category" to post.category,
                            "visibility" to post.visibility,
                            "status" to post.status,
                            "outcome" to post.outcome,
                            "approveCount" to post.approveCount,
                            "rejectCount" to post.rejectCount,
                            "commentsCount" to post.commentsCount,
                            "createdAt" to post.createdAt,
                            "deadlineAt" to post.deadlineAt
                        )
                        firestore.collection("purchase_posts")
                            .document(post.id)
                            .set(docData, SetOptions.merge())
                            .await()
                        true
                    }

                    SyncActionTypes.CAST_VOTE -> {
                        val payload = json.decodeFromString<VotePayload>(action.payloadJson)
                        val postRef = firestore.collection("purchase_posts").document(payload.postId)
                        firestore.runTransaction { tx ->
                            val field = if (payload.choice == "APPROVE") "approveCount" else "rejectCount"
                            tx.update(postRef, field, FieldValue.increment(1))
                        }.await()
                        true
                    }

                    SyncActionTypes.UPDATE_OUTCOME -> {
                        val payload = json.decodeFromString<OutcomePayload>(action.payloadJson)
                        firestore.collection("purchase_posts")
                            .document(payload.postId)
                            .set(
                                mapOf(
                                    "status" to "CLOSED",
                                    "outcome" to payload.outcome
                                ),
                                SetOptions.merge()
                            )
                            .await()
                        true
                    }

                    else -> true
                }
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
