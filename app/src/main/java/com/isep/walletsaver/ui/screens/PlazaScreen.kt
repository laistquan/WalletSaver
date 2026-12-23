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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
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
import com.isep.walletsaver.domain.model.PlazaTab
import com.isep.walletsaver.domain.model.VoteChoice
import com.isep.walletsaver.ui.theme.WalletSaverTheme
import com.isep.walletsaver.ui.theme.WalletTheme
import java.util.Locale
import kotlin.math.roundToInt
import org.json.JSONArray

@Composable
fun PlazaScreen(
    posts: List<PurchasePostEntity> = emptyList(),
    currentUserAvatarUrl: String? = null,
    onVote: (PurchasePostEntity, VoteChoice) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val colors = WalletTheme.colors
    var selectedTab by rememberSaveable { mutableStateOf(PlazaTab.DISCOVER) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val visiblePosts = if (selectedTab == PlazaTab.FOLLOWED_POSTS) {
        posts.filter { it.isFollowedPost }
    } else {
        posts
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            PlazaTopBar(currentUserAvatarUrl = currentUserAvatarUrl)

            Text(
                text = stringResource(R.string.plaza_title),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                ),
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.plaza_greeting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surface2)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_coin),
                        contentDescription = null,
                        tint = colors.ink2,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.plaza_rate),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink2,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                PlazaTabItem(
                    label = stringResource(R.string.plaza_tab_discover),
                    selected = selectedTab == PlazaTab.DISCOVER,
                    onClick = { selectedTab = PlazaTab.DISCOVER },
                )
                PlazaTabItem(
                    label = stringResource(R.string.plaza_tab_followed),
                    selected = selectedTab == PlazaTab.FOLLOWED_POSTS,
                    onClick = { selectedTab = PlazaTab.FOLLOWED_POSTS },
                )
            }
            HorizontalDivider(color = colors.line, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.line, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        tint = colors.ink3,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.plaza_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink3,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.ink),
                            singleLine = true,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.line, RoundedCornerShape(16.dp))
                        .clickable {},
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sliders),
                        contentDescription = stringResource(R.string.plaza_filter),
                        tint = colors.ink2,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (visiblePosts.isEmpty()) {
                Text(
                    text = stringResource(R.string.plaza_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.ink3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 56.dp),
                )
            } else {
                FullPostCard(
                    post = visiblePosts.first(),
                    onVote = onVote,
                )
                visiblePosts.drop(1).forEach { post ->
                    Spacer(Modifier.height(12.dp))
                    CompactPostCard(post = post)
                }
            }

            Spacer(Modifier.height(18.dp))
        }

        PlazaBottomBar()
    }
}

@Composable
private fun PlazaTopBar(currentUserAvatarUrl: String?) {
    val colors = WalletTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandMark()
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {}) {
            Icon(
                painter = painterResource(R.drawable.ic_bell),
                contentDescription = stringResource(R.string.plaza_notifications),
                tint = colors.ink2,
                modifier = Modifier.size(22.dp),
            )
        }
        AsyncImage(
            model = currentUserAvatarUrl?.takeIf { it.isNotBlank() },
            contentDescription = null,
            placeholder = painterResource(R.drawable.avatar_mia),
            error = painterResource(R.drawable.avatar_mia),
            fallback = painterResource(R.drawable.avatar_mia),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
private fun BrandMark() {
    val colors = WalletTheme.colors

    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(colors.primary),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(width = 3.dp, height = 8.dp)
                    .background(colors.primaryInk, CircleShape),
            )
            Spacer(Modifier.width(3.dp))
            Box(
                Modifier
                    .size(width = 3.dp, height = 8.dp)
                    .background(colors.primaryInk, CircleShape),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = colors.ink,
        )
    }
}

@Composable
private fun PlazaTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = WalletTheme.colors

    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colors.ink else colors.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .background(if (selected) colors.primary else Color.Transparent),
        )
    }
}

@Composable
private fun FullPostCard(
    post: PurchasePostEntity,
    onVote: (PurchasePostEntity, VoteChoice) -> Unit,
) {
    val colors = WalletTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = 1.dp,
    ) {
        Column {
            PostImage(
                post = post,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
            )
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryTag(post.category)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.plaza_time_hours, hoursAgo(post.createdAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 22.sp,
                        ),
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatPrice(post.price, post.currency),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                        color = colors.ink,
                        maxLines = 1,
                    )
                }
                if (post.purchaseReason.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "“${post.purchaseReason}”",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = colors.ink2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = post.authorAvatarUrl?.takeIf { it.isNotBlank() },
                        contentDescription = null,
                        placeholder = painterResource(R.drawable.avatar_leo),
                        error = painterResource(R.drawable.avatar_leo),
                        fallback = painterResource(R.drawable.avatar_leo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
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
                Spacer(Modifier.height(8.dp))
                VoteBar(
                    approveCount = post.approveCount,
                    rejectCount = post.rejectCount,
                )
                Spacer(Modifier.height(10.dp))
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
                            text = stringResource(R.string.plaza_approve_count, post.approveCount),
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
                            text = stringResource(R.string.plaza_reject_count, post.rejectCount),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactPostCard(post: PurchasePostEntity) {
    val colors = WalletTheme.colors

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.line),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PostImage(
                post = post,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface2),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryTag(post.category)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.plaza_time_hours, hoursAgo(post.createdAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                    ),
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = post.authorNickname,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = formatPrice(post.price, post.currency),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.ink,
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VoteBar(
                        approveCount = post.approveCount,
                        rejectCount = post.rejectCount,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            R.string.plaza_approve_percent,
                            approvePercent(post.approveCount, post.rejectCount),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.ink3,
                        maxLines = 1,
                    )
                }
            }
        }
    }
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
private fun PlazaBottomBar() {
    val colors = WalletTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .navigationBarsPadding(),
    ) {
        HorizontalDivider(color = colors.line, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                iconRes = R.drawable.ic_store,
                label = stringResource(R.string.nav_plaza),
                selected = true,
                modifier = Modifier.weight(1f),
            )
            BottomNavItem(
                iconRes = R.drawable.ic_plus_square,
                label = stringResource(R.string.nav_publish),
                selected = false,
                modifier = Modifier.weight(1f),
            )
            BottomNavItem(
                iconRes = R.drawable.ic_heart,
                label = stringResource(R.string.nav_following),
                selected = false,
                modifier = Modifier.weight(1f),
            )
            BottomNavItem(
                iconRes = R.drawable.ic_user,
                label = stringResource(R.string.nav_profile),
                selected = false,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    iconRes: Int,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = WalletTheme.colors

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 28.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) colors.primary else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (selected) colors.primaryInk else colors.ink3,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.ink else colors.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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

private fun firstImageUrl(post: PurchasePostEntity): String? {
    return try {
        JSONArray(post.imageUrlsJson).optString(0).takeIf { it.isNotBlank() }
    } catch (e: Exception) {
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

private fun formatPrice(price: Double, currency: String): String {
    val symbol = when (currency.uppercase(Locale.ROOT)) {
        "EUR" -> "€"
        "USD" -> "\$"
        "CNY" -> "¥"
        "BRL" -> "R\$"
        else -> "${currency.uppercase(Locale.ROOT)} "
    }
    return symbol + String.format(Locale.US, "%.2f", price)
}

private fun hoursAgo(createdAt: Long): Long {
    return ((System.currentTimeMillis() - createdAt) / 3_600_000L).coerceAtLeast(1L)
}

private fun approvePercent(approveCount: Int, rejectCount: Int): Int {
    val total = approveCount + rejectCount
    if (total == 0) return 0
    return (approveCount * 100f / total).roundToInt()
}

// Sample posts used only by the Compose previews.
private fun previewPosts(): List<PurchasePostEntity> {
    val now = System.currentTimeMillis()
    return listOf(
        PurchasePostEntity(
            id = "preview_headphones",
            authorId = "leo",
            authorNickname = "Leo",
            title = "Noise-cancelling headphones",
            price = 199.0,
            currency = "EUR",
            purchaseReason = "My neighbour's vacuum is louder than my music.",
            category = "Tech",
            approveCount = 18,
            rejectCount = 29,
            createdAt = now - 2 * 3_600_000L,
            deadlineAt = now + 5 * 3_600_000L,
        ),
        PurchasePostEntity(
            id = "preview_matcha",
            authorId = "sofia",
            authorNickname = "Sofia",
            title = "Matcha latte subscription",
            price = 32.0,
            currency = "EUR",
            purchaseReason = "",
            category = "Food",
            approveCount = 21,
            rejectCount = 29,
            createdAt = now - 5 * 3_600_000L,
            deadlineAt = now + 10 * 3_600_000L,
        ),
    )
}

@Preview(name = "Plaza - Light", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PlazaLightPreview() {
    WalletSaverTheme(darkTheme = false) {
        PlazaScreen(posts = previewPosts())
    }
}

@Preview(name = "Plaza - Dark", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun PlazaDarkPreview() {
    WalletSaverTheme(darkTheme = true) {
        PlazaScreen(posts = previewPosts())
    }
}
