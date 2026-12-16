package com.isep.walletsaver.data.repository

import com.isep.walletsaver.data.local.dao.DraftDao
import com.isep.walletsaver.data.local.dao.PostDao
import com.isep.walletsaver.data.local.dao.SyncQueueDao
import com.isep.walletsaver.data.local.entity.DraftEntity
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

object SyncActionTypes {
    const val CREATE_POST = "CREATE_POST"
    const val CAST_VOTE = "CAST_VOTE"
    const val UPDATE_OUTCOME = "UPDATE_OUTCOME"
    const val DELETE_POST = "DELETE_POST"
}

@Serializable
data class VotePayload(
    val postId: String,
    val choice: String
)

@Serializable
data class OutcomePayload(
    val postId: String,
    val outcome: String
)

class OfflineFirstPostRepository(
    private val postDao: PostDao,
    private val draftDao: DraftDao,
    private val syncQueueDao: SyncQueueDao,
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    // Leitura reativa direto do Room (fonte única de verdade local)
    fun observeDiscoverPosts(): Flow<List<PurchasePostEntity>> = postDao.observeDiscoverPosts()

    fun observeFollowedPosts(): Flow<List<PurchasePostEntity>> = postDao.observeFollowedPosts()

    fun observeMyPosts(userId: String): Flow<List<PurchasePostEntity>> = postDao.observeMyPosts(userId)

    fun observeTotalSaved(userId: String): Flow<Double> = postDao.observeTotalSaved(userId)

    fun observeDrafts(): Flow<List<DraftEntity>> = draftDao.observeAllDrafts()

    fun observePendingSyncCount(): Flow<Int> = syncQueueDao.observePendingCount()

    // Cria post localmente com status PENDING_CREATE e enfileira sincronização
    suspend fun createPostOfflineFirst(
        authorId: String,
        authorNickname: String,
        authorAvatarUrl: String? = null,
        title: String,
        price: Double,
        currency: String = "EUR",
        purchaseReason: String,
        category: String,
        imageUrlsJson: String = "[]",
        visibility: String = "PUBLIC",
        deadlineAt: Long,
        nowMillis: Long = System.currentTimeMillis(),
        draftIdToRemove: String? = null
    ): PurchasePostEntity {
        val postId = "local_${UUID.randomUUID()}"
        val entity = PurchasePostEntity(
            id = postId,
            authorId = authorId,
            authorNickname = authorNickname,
            authorAvatarUrl = authorAvatarUrl,
            title = title,
            price = price,
            currency = currency,
            purchaseReason = purchaseReason,
            category = category,
            imageUrlsJson = imageUrlsJson,
            visibility = visibility,
            status = "ACTIVE",
            outcome = null,
            approveCount = 0,
            rejectCount = 0,
            commentsCount = 0,
            myVote = null,
            isFollowedPost = false,
            createdAt = nowMillis,
            deadlineAt = deadlineAt,
            syncStatus = SyncStatus.PENDING_CREATE
        )

        postDao.upsertPost(entity)
        if (draftIdToRemove != null) {
            draftDao.deleteDraftById(draftIdToRemove)
        }

        syncQueueDao.enqueue(
            PendingSyncActionEntity(
                actionType = SyncActionTypes.CREATE_POST,
                targetId = postId,
                payloadJson = json.encodeToString(entity),
                createdAt = nowMillis
            )
        )

        return entity
    }

    // Registra voto localmente e coloca ação na fila offline
    suspend fun castVoteOfflineFirst(
        post: PurchasePostEntity,
        newVote: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val previousVote = post.myVote
        if (previousVote == newVote) return

        val approveDelta = when {
            newVote == "APPROVE" && previousVote != "APPROVE" -> 1
            previousVote == "APPROVE" && newVote != "APPROVE" -> -1
            else -> 0
        }
        val rejectDelta = when {
            newVote == "REJECT" && previousVote != "REJECT" -> 1
            previousVote == "REJECT" && newVote != "REJECT" -> -1
            else -> 0
        }

        val updatedPost = post.copy(
            myVote = newVote,
            approveCount = (post.approveCount + approveDelta).coerceAtLeast(0),
            rejectCount = (post.rejectCount + rejectDelta).coerceAtLeast(0),
            syncStatus = if (post.syncStatus == SyncStatus.PENDING_CREATE) {
                SyncStatus.PENDING_CREATE
            } else {
                SyncStatus.PENDING_UPDATE
            }
        )

        postDao.upsertPost(updatedPost)

        val payload = VotePayload(postId = post.id, choice = newVote)
        syncQueueDao.enqueue(
            PendingSyncActionEntity(
                actionType = SyncActionTypes.CAST_VOTE,
                targetId = post.id,
                payloadJson = json.encodeToString(payload),
                createdAt = nowMillis
            )
        )
    }

    // Atualiza desfecho ("SAVED" ou "BOUGHT_ANYWAY") localmente e enfileira
    suspend fun updateOutcomeOfflineFirst(
        post: PurchasePostEntity,
        outcome: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val updatedPost = post.copy(
            status = "CLOSED",
            outcome = outcome,
            syncStatus = if (post.syncStatus == SyncStatus.PENDING_CREATE) {
                SyncStatus.PENDING_CREATE
            } else {
                SyncStatus.PENDING_UPDATE
            }
        )

        postDao.upsertPost(updatedPost)

        val payload = OutcomePayload(postId = post.id, outcome = outcome)
        syncQueueDao.enqueue(
            PendingSyncActionEntity(
                actionType = SyncActionTypes.UPDATE_OUTCOME,
                targetId = post.id,
                payloadJson = json.encodeToString(payload),
                createdAt = nowMillis
            )
        )
    }

    // Salva ou atualiza rascunho local
    suspend fun saveDraft(draft: DraftEntity) {
        draftDao.upsertDraft(draft)
    }

    suspend fun deleteDraft(draftId: String) {
        draftDao.deleteDraftById(draftId)
    }

    // Processa fila pendente usando um callback remoto (ex.: Firestore)
    suspend fun flushPendingQueue(
        sendRemoteAction: suspend (PendingSyncActionEntity) -> Boolean
    ): Int {
        val pendingActions = syncQueueDao.getAllPendingActions()
        var syncedCount = 0

        for (action in pendingActions) {
            val success = try {
                sendRemoteAction(action)
            } catch (_: Exception) {
                false
            }

            if (success) {
                if (action.actionType == SyncActionTypes.CREATE_POST) {
                    val localPost = json.decodeFromString<PurchasePostEntity>(action.payloadJson)
                    postDao.upsertPost(localPost.copy(syncStatus = SyncStatus.SYNCED))
                }
                syncQueueDao.removeById(action.queueId)
                syncedCount++
            } else {
                syncQueueDao.incrementRetry(action.queueId)
            }
        }

        return syncedCount
    }
}
