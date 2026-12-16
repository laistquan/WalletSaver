package com.isep.walletsaver.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val nickname: String,
    val bio: String = "",
    val avatarUrl: String? = null,
    val friendCode: String,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val friendsCount: Int = 0,
    val isFollowedByMe: Boolean = false,
    val isFollowingMe: Boolean = false,
    val isBlocked: Boolean = false,
    val updatedAt: Long
)

@Serializable
@Entity(tableName = "purchase_posts")
data class PurchasePostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorNickname: String,
    val authorAvatarUrl: String? = null,
    val title: String,
    val price: Double,
    val currency: String,
    val purchaseReason: String,
    val category: String,
    val imageUrlsJson: String = "[]",
    val visibility: String = "PUBLIC",
    val status: String = "ACTIVE",
    val outcome: String? = null,
    val approveCount: Int = 0,
    val rejectCount: Int = 0,
    val commentsCount: Int = 0,
    val myVote: String? = null,
    val isFollowedPost: Boolean = false,
    val createdAt: Long,
    val deadlineAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val authorNickname: String,
    val content: String,
    val translatedContent: String? = null,
    val createdAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

@Entity(tableName = "drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    val title: String = "",
    val price: Double? = null,
    val currency: String = "EUR",
    val purchaseReason: String = "",
    val category: String = "",
    val localImageUrisJson: String = "[]",
    val visibility: String = "PUBLIC",
    val deadlineAt: Long? = null,
    val updatedAt: Long
)

@Entity(tableName = "pending_sync_actions")
data class PendingSyncActionEntity(
    @PrimaryKey(autoGenerate = true) val queueId: Long = 0,
    val actionType: String,
    val targetId: String,
    val payloadJson: String,
    val createdAt: Long,
    val retryCount: Int = 0
)
