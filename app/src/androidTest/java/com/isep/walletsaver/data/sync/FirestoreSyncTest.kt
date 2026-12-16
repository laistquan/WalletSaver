package com.isep.walletsaver.data.sync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.firebase.FirebaseApp
import com.isep.walletsaver.data.local.AppDatabase
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.local.entity.SyncStatus
import com.isep.walletsaver.data.repository.SyncActionTypes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FirestoreSyncTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private val json = Json { ignoreUnknownKeys = true }

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        db = Room.databaseBuilder(context, AppDatabase::class.java, "wallet_saver_db")
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun syncWorkerFlushesPendingPostToFirestore() = runBlocking {
        val postId = "test_post_sync_001"
        val post = PurchasePostEntity(
            id = postId,
            authorId = "user_test",
            authorNickname = "Tester",
            title = "Fone Bluetooth Teste Sync",
            price = 79.90,
            currency = "EUR",
            purchaseReason = "Validar envio offline-first para Firestore",
            category = "Tech",
            createdAt = System.currentTimeMillis(),
            deadlineAt = System.currentTimeMillis() + 86_400_000L,
            syncStatus = SyncStatus.PENDING_CREATE
        )

        db.postDao().upsertPost(post)
        db.syncQueueDao().enqueue(
            PendingSyncActionEntity(
                actionType = SyncActionTypes.CREATE_POST,
                targetId = postId,
                payloadJson = json.encodeToString(post),
                createdAt = System.currentTimeMillis()
            )
        )

        val worker = TestListenableWorkerBuilder<SyncWorker>(context).build()
        val result = worker.doWork()

        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals(0, db.syncQueueDao().observePendingCount().first())
    }
}
