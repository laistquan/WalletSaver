package com.isep.walletsaver.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.isep.walletsaver.R
import com.isep.walletsaver.data.local.entity.PurchasePostEntity
import com.isep.walletsaver.domain.model.Comment
import com.isep.walletsaver.domain.model.VoteChoice
import com.isep.walletsaver.ui.theme.WalletSaverTheme
import com.isep.walletsaver.ui.theme.WalletTheme
import java.util.Locale
import kotlin.math.roundToInt
import org.json.JSONArray

@Composable
fun PostDetailScreen(
    post: PurchasePostEntity,
    modifier: Modifier = Modifier,
    comments: List<Comment> = emptyList(),
    currentUserAvatarUrl: String? = null,
    onVote: (PurchasePostEntity, VoteChoice) -> Unit = { _, _ -> },
    onBack: () -> Unit = {},
    onShare: () -> Unit = {},
    onSendComment: (String) -> Unit = {},
) {
    val colors = WalletTheme.colors
    var commentText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            PostImageBanner(
                post = post,
                onBack = onBack,
                onShare = onShare,
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryTag(post.category)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.post_detail_time_ago, hoursAgo(post.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink3,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatPrice(post.price, post.currency),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = post.authorAvatarUrl?.takeIf { it.isNotBlank() },
                    contentDescription = null,
                    placeholder = painterResource(R.drawable.avatar_leo),
                    error = painterResource(R.drawable.avatar_leo),
                    fallback = painterResource(R.drawable.avatar_leo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = post.authorNickname,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.plaza_follow),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.link,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {}
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }

            if (post.purchaseReason.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "“${post.purchaseReason}”",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink2,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(12.dp))

            VerdictCard(post = post, onVote = onVote)

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.post_detail_comments_count, post.commentsCount),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {}
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_translate),
                        contentDescription = null,
                        tint = colors.link,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.post_detail_auto_translate),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = colors.link,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            comments.forEach { comment ->
                CommentRow(comment = comment)
            }

            Spacer(Modifier.height(16.dp))
        }

        CommentInputBar(
            commentText = commentText,
            onCommentChange = { commentText = it },
            currentUserAvatarUrl = currentUserAvatarUrl,
            onSend = {
                if (commentText.isNotBlank()) {
                    onSendComment(commentText.trim())
                    commentText = ""
                }
            },
        )
    }
}

@Composable
private fun PostImageBanner(
    post: PurchasePostEntity,
    onBack: () -> Unit,
    onShare: () -> Unit,
) {
    val colors = WalletTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface2),
    ) {
        PostImage(
            post = post,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.surface)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_left),
                contentDescription = stringResource(R.string.post_detail_back),
                tint = colors.ink,
                modifier = Modifier.size(20.dp),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.surface)
                .clickable(onClick = onShare),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_send),
                contentDescription = stringResource(R.string.post_detail_share),
                tint = colors.ink,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun VerdictCard(
    post: PurchasePostEntity,
    onVote: (PurchasePostEntity, VoteChoice) -> Unit,
) {
    val colors = WalletTheme.colors
    val remaining = post.deadlineAt - System.currentTimeMillis()
    val deadlineText = if (remaining <= 0) {
        stringResource(R.string.post_detail_ended)
    } else {
        val hours = remaining / 3_600_000L
        val minutes = (remaining % 3_600_000L) / 60_000L
        stringResource(R.string.post_detail_time_left, hours, minutes)
    }
    val total = post.approveCount + post.rejectCount
    val rejectWins = post.rejectCount > post.approveCount
    val verdictText = when {
        total == 0 -> null
        rejectWins -> stringResource(
            R.string.post_detail_verdict_reject,
            percentOf(post.rejectCount, total),
        )
        else -> stringResource(
            R.string.post_detail_verdict_approve,
            percentOf(post.approveCount, total),
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.post_detail_verdict_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    tint = colors.ink2,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = deadlineText,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink2,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.plaza_approve_count, post.approveCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink3,
                    maxLines = 1,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.plaza_reject_count, post.rejectCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink3,
                    maxLines = 1,
                )
            }

            Spacer(Modifier.height(4.dp))

            VoteBar(
                approveCount = post.approveCount,
                rejectCount = post.rejectCount,
            )

            if (verdictText != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = verdictText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onVote(post, VoteChoice.APPROVE) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.mintSoft,
                        contentColor = colors.mintInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_thumb_up),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.post_detail_approve),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = { onVote(post, VoteChoice.REJECT) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.coralSoft,
                        contentColor = colors.coralInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_thumb_down),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.post_detail_reject),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.post_detail_vote_hint),
                style = MaterialTheme.typography.labelSmall,
                color = colors.ink3,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CommentRow(comment: Comment) {
    val colors = WalletTheme.colors
    val translated = comment.translatedContent?.takeIf { it.isNotBlank() }
    val displayedText = translated ?: comment.content

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        AsyncImage(
            model = comment.authorAvatarUrl?.takeIf { it.isNotBlank() },
            contentDescription = null,
            placeholder = painterResource(commentDefaultAvatar(comment.authorId)),
            error = painterResource(commentDefaultAvatar(comment.authorId)),
            fallback = painterResource(commentDefaultAvatar(comment.authorId)),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.authorNickname,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = commentTime(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.ink3,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = displayedText,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (translated != null) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_translate),
                        contentDescription = null,
                        tint = colors.ink3,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.post_detail_translated),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentInputBar(
    commentText: String,
    onCommentChange: (String) -> Unit,
    currentUserAvatarUrl: String?,
    onSend: () -> Unit,
) {
    val colors = WalletTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.bg),
    ) {
        HorizontalDivider(color = colors.line, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = currentUserAvatarUrl?.takeIf { it.isNotBlank() },
                contentDescription = null,
                placeholder = painterResource(R.drawable.avatar_mia),
                error = painterResource(R.drawable.avatar_mia),
                fallback = painterResource(R.drawable.avatar_mia),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape),
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.line, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (commentText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.post_detail_add_comment),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = commentText,
                    onValueChange = onCommentChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                    cursorBrush = SolidColor(colors.ink),
                    singleLine = true,
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.primary)
                    .clickable(onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = stringResource(R.string.post_detail_send),
                    tint = colors.primaryInk,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PostImage(post: PurchasePostEntity, modifier: Modifier) {
    val fallback = painterResource(illustrationFor(post.category))

    AsyncImage(
        model = firstImageUrl(post),
        contentDescription = null,
        placeholder = fallback,
        error = fallback,
        fallback = fallback,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
private fun CategoryTag(category: String) {
    val colors = WalletTheme.colors

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(colors.surface2)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall,
            color = colors.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun VoteBar(
    approveCount: Int,
    rejectCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = WalletTheme.colors
    val total = approveCount + rejectCount

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(colors.surface3),
    ) {
        if (total > 0) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (approveCount > 0) {
                    Box(
                        Modifier
                            .weight(approveCount.toFloat())
                            .fillMaxHeight()
                            .background(colors.mint),
                    )
                }
                if (rejectCount > 0) {
                    Box(
                        Modifier
                            .weight(rejectCount.toFloat())
                            .fillMaxHeight()
                            .background(colors.coral),
                    )
                }
            }
        }
    }
}

@Composable
private fun commentTime(createdAt: Long): String {
    val minutes = ((System.currentTimeMillis() - createdAt) / 60_000L).coerceAtLeast(1L)
    return if (minutes < 60) {
        stringResource(R.string.post_detail_time_minutes, minutes)
    } else {
        stringResource(R.string.post_detail_time_hours, minutes / 60)
    }
}

private fun firstImageUrl(post: PurchasePostEntity): String? {
    return try {
        JSONArray(post.imageUrlsJson).optString(0).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

private fun illustrationFor(category: String): Int {
    return when (category.trim().lowercase(Locale.ROOT)) {
        "tech" -> R.drawable.illust_headphones
        "food" -> R.drawable.illust_matcha
        "home" -> R.drawable.illust_mug
        "fun" -> R.drawable.illust_tickets
        else -> R.drawable.illust_cat
    }
}

private fun commentDefaultAvatar(authorId: String): Int {
    return when (authorId) {
        "emma" -> R.drawable.avatar_emma
        "louis" -> R.drawable.avatar_lucas
        "sofia" -> R.drawable.avatar_sofia
        else -> R.drawable.avatar_mia
    }
}

private fun formatPrice(price: Double, currency: String): String {
    val symbol = when (currency.uppercase(Locale.ROOT)) {
        "EUR" -> "€"
        "USD" -> "$"
        "CNY" -> "¥"
        "BRL" -> "R$"
        else -> "${currency.uppercase(Locale.ROOT)} "
    }
    return symbol + String.format(Locale.US, "%.2f", price)
}

private fun hoursAgo(createdAt: Long): Long {
    return ((System.currentTimeMillis() - createdAt) / 3_600_000L).coerceAtLeast(1L)
}

private fun percentOf(count: Int, total: Int): Int {
    if (total == 0) return 0
    return (count * 100f / total).roundToInt()
}

// Sample data used only by the Compose previews.
private fun previewDetailPost(): PurchasePostEntity {
    val now = System.currentTimeMillis()
    return PurchasePostEntity(
        id = "preview_headphones",
        authorId = "leo",
        authorNickname = "Leo Marchetti",
        title = "Noise-cancelling headphones",
        price = 199.0,
        currency = "EUR",
        purchaseReason = "My neighbour's vacuum is louder than my music.",
        category = "Tech",
        approveCount = 18,
        rejectCount = 29,
        commentsCount = 12,
        createdAt = now - 2 * 3_600_000L,
        deadlineAt = now + 5 * 3_600_000L + 42 * 60_000L,
    )
}

private fun previewDetailComments(): List<Comment> {
    val now = System.currentTimeMillis()
    val postId = "preview_headphones"
    return listOf(
        Comment(
            id = "preview_comment_1",
            postId = postId,
            authorId = "emma",
            authorNickname = "Emma",
            content = "Girl, that's a whole week of groceries.",
            createdAt = now - 3_600_000L,
        ),
        Comment(
            id = "preview_comment_2",
            postId = postId,
            authorId = "louis",
            authorNickname = "Louis",
            content = "C'est un investissement dans la paix et le calme !",
            translatedContent = "It's an investment in peace and quiet!",
            createdAt = now - 40 * 60_000L,
        ),
        Comment(
            id = "preview_comment_3",
            postId = postId,
            authorId = "sofia",
            authorNickname = "Sofia",
            content = "My brother has these. Life-changing, honestly.",
            createdAt = now - 22 * 60_000L,
        ),
    )
}

@Preview(name = "Post detail - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PostDetailLightPreview() {
    WalletSaverTheme(darkTheme = false) {
        PostDetailScreen(
            post = previewDetailPost(),
            comments = previewDetailComments(),
        )
    }
}

@Preview(name = "Post detail - Dark", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PostDetailDarkPreview() {
    WalletSaverTheme(darkTheme = true) {
        PostDetailScreen(
            post = previewDetailPost(),
            comments = previewDetailComments(),
        )
    }
}
