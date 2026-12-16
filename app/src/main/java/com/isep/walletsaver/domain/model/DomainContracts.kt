package com.isep.walletsaver.domain.model

import com.isep.walletsaver.data.local.entity.SyncStatus as LocalSyncStatus

typealias SyncStatus = LocalSyncStatus

/**
 * Canonical navigation routes shared between Compose UI and data/state layers.
 */
sealed class AppRoute(val route: String) {
    data object Splash : AppRoute("splash")
    data object SignIn : AppRoute("sign_in")
    data object SignUp : AppRoute("sign_up")
    data object ForgotPassword : AppRoute("forgot_password")
    data object Plaza : AppRoute("plaza")
    data object Publish : AppRoute("publish/{draftId}") {
        fun createRoute(draftId: String? = null): String = "publish/${draftId ?: ""}"
    }
    data object Following : AppRoute("following")
    data object Profile : AppRoute("profile")
    data object MyProfile : AppRoute("profile/me")
    data object EditProfile : AppRoute("profile/edit")
    data object MyPosts : AppRoute("profile/posts")
    data object FollowingUsers : AppRoute("profile/following_users")
    data object Followers : AppRoute("profile/followers")
    data object Friends : AppRoute("profile/friends")
    data object BlockedUsers : AppRoute("profile/blocked_users")
    data object Settings : AppRoute("profile/settings")
    data object PostDetail : AppRoute("post/{postId}") {
        fun createRoute(postId: String): String = "post/$postId"
    }
    data object UserProfile : AppRoute("user/{userId}") {
        fun createRoute(userId: String): String = "user/$userId"
    }
    data object Notifications : AppRoute("notifications?notificationId={notificationId}") {
        fun createRoute(notificationId: String? = null): String =
            if (notificationId != null) "notifications?notificationId=$notificationId" else "notifications"
    }
    data object ImageViewer : AppRoute("viewer/{postId}/{initialIndex}") {
        fun createRoute(postId: String, initialIndex: Int = 0): String = "viewer/$postId/$initialIndex"
    }
}

enum class PlazaTab { DISCOVER, FOLLOWED_POSTS }
enum class PublishTab { NEW_POST, DRAFTS }
enum class FollowingTab { ALL_FOLLOWING, FRIENDS_ONLY }
enum class PostVisibility { PUBLIC, FOLLOWERS, FRIENDS_ONLY }
enum class PostStatus { ACTIVE, ENDED }
enum class VoteChoice { APPROVE, REJECT }
enum class PostOutcome { PENDING, SAVED, BOUGHT_ANYWAY }
enum class AppLanguage { ZH, EN, FR }
enum class AppTheme { LIGHT, DARK, SYSTEM }

data class PostFilter(
    val category: String? = null,
    val currency: String? = null,
    val onlyActive: Boolean = false
)

data class User(
    val id: String,
    val email: String,
    val nickname: String,
    val bio: String = "",
    val avatarUrl: String? = null,
    val friendCode: String = "",
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val friendsCount: Int = 0,
    val isFollowedByMe: Boolean = false,
    val isFollowingMe: Boolean = false,
    val isBlocked: Boolean = false
)

data class PurchasePost(
    val id: String,
    val authorId: String,
    val authorNickname: String,
    val authorAvatarUrl: String? = null,
    val title: String,
    val imageUrls: List<String> = emptyList(),
    val price: Double,
    val currency: String,
    val purchaseReason: String,
    val category: String,
    val visibility: PostVisibility = PostVisibility.PUBLIC,
    val status: PostStatus = PostStatus.ACTIVE,
    val outcome: PostOutcome = PostOutcome.PENDING,
    val approveCount: Int = 0,
    val rejectCount: Int = 0,
    val commentsCount: Int = 0,
    val myVote: VoteChoice? = null,
    val isFollowedPost: Boolean = false,
    val createdAt: Long,
    val deadlineAt: Long
)

data class DraftPost(
    val id: String,
    val title: String = "",
    val localImageUris: List<String> = emptyList(),
    val price: Double? = null,
    val currency: String = "EUR",
    val purchaseReason: String = "",
    val category: String = "",
    val visibility: PostVisibility = PostVisibility.PUBLIC,
    val deadlineAt: Long? = null,
    val updatedAt: Long
)

data class Comment(
    val id: String,
    val postId: String,
    val authorId: String,
    val authorNickname: String,
    val authorAvatarUrl: String? = null,
    val content: String,
    val translatedContent: String? = null,
    val createdAt: Long
)
