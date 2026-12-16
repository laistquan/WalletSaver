package com.isep.walletsaver.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.isep.walletsaver.data.local.entity.CommentEntity
import com.isep.walletsaver.data.local.entity.DraftEntity
import com.isep.walletsaver.data.local.entity.PendingSyncActionEntity
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isBlocked = 0 ORDER BY nickname ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Upsert
    suspend fun upsertUser(user: UserEntity)

    @Upsert
    suspend fun upsertUsers(users: List<UserEntity>)
}

@Dao
interface PostDao {
    @Query("SELECT * FROM purchase_posts WHERE visibility = 'PUBLIC' AND syncStatus != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun observeDiscoverPosts(): Flow<List<PurchasePostEntity>>

    @Query("SELECT * FROM purchase_posts WHERE isFollowedPost = 1 AND syncStatus != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun observeFollowedPosts(): Flow<List<PurchasePostEntity>>

    @Query("SELECT * FROM purchase_posts WHERE authorId = :userId AND syncStatus != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun observeMyPosts(userId: String): Flow<List<PurchasePostEntity>>

    @Query("SELECT COALESCE(SUM(price), 0.0) FROM purchase_posts WHERE authorId = :userId AND outcome = 'SAVED'")
    fun observeTotalSaved(userId: String): Flow<Double>

    @Upsert
    suspend fun upsertPost(post: PurchasePostEntity)

    @Upsert
    suspend fun upsertPosts(posts: List<PurchasePostEntity>)

    @Query("DELETE FROM purchase_posts WHERE id = :postId")
    suspend fun deletePostById(postId: String)
}

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE postId = :postId AND syncStatus != 'PENDING_DELETE' ORDER BY createdAt ASC")
    fun observeCommentsForPost(postId: String): Flow<List<CommentEntity>>

    @Upsert
    suspend fun upsertComment(comment: CommentEntity)

    @Upsert
    suspend fun upsertComments(comments: List<CommentEntity>)

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteCommentById(commentId: String)
}

@Dao
interface DraftDao {
    @Query("SELECT * FROM drafts ORDER BY updatedAt DESC")
    fun observeAllDrafts(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM drafts WHERE id = :draftId LIMIT 1")
    suspend fun getDraftById(draftId: String): DraftEntity?

    @Upsert
    suspend fun upsertDraft(draft: DraftEntity)

    @Query("DELETE FROM drafts WHERE id = :draftId")
    suspend fun deleteDraftById(draftId: String)
}

@Dao
interface SyncQueueDao {
    @Query("SELECT * FROM pending_sync_actions ORDER BY createdAt ASC")
    suspend fun getAllPendingActions(): List<PendingSyncActionEntity>

    @Query("SELECT COUNT(*) FROM pending_sync_actions")
    fun observePendingCount(): Flow<Int>

    @Insert
    suspend fun enqueue(action: PendingSyncActionEntity): Long

    @Query("DELETE FROM pending_sync_actions WHERE queueId = :queueId")
    suspend fun removeById(queueId: Long)

    @Query("UPDATE pending_sync_actions SET retryCount = retryCount + 1 WHERE queueId = :queueId")
    suspend fun incrementRetry(queueId: Long)
}
