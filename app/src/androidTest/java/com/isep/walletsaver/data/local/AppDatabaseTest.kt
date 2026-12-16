package com.isep.walletsaver.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.isep.walletsaver.data.local.entity.DraftEntity
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertPostAndCalculateSavedAmount() = runBlocking {
        val post1 = PurchasePostEntity(
            id = "post_1",
            authorId = "user_1",
            authorNickname = "Brendow",
            title = "Headphone sem fio",
            price = 120.0,
            currency = "EUR",
            purchaseReason = "Impulso",
            category = "Tech",
            outcome = "SAVED",
            createdAt = 1000L,
            deadlineAt = 5000L,
            syncStatus = SyncStatus.SYNCED
        )
        val post2 = post1.copy(
            id = "post_2",
            title = "Teclado mecânico",
            price = 80.0,
            outcome = "BOUGHT_ANYWAY",
            createdAt = 2000L
        )

        db.postDao().upsertPosts(listOf(post1, post2))

        val savedTotal = db.postDao().observeTotalSaved("user_1").first()
        assertEquals(120.0, savedTotal, 0.01)
    }

    @Test
    fun enqueueOfflineActionAndSaveDraft() = runBlocking {
        val draft = DraftEntity(
            id = "draft_1",
            title = "Rascunho teste",
            price = 45.0,
            updatedAt = 3000L
        )
        db.draftDao().upsertDraft(draft)

        val action = PendingSyncActionEntity(
            actionType = "CAST_VOTE",
            targetId = "post_1",
            payloadJson = """{"choice":"REJECT"}""",
            createdAt = 4000L
        )
        db.syncQueueDao().enqueue(action)

        val drafts = db.draftDao().observeAllDrafts().first()
        val pendingCount = db.syncQueueDao().observePendingCount().first()

        assertEquals(1, drafts.size)
        assertEquals(1, pendingCount)
    }
}
