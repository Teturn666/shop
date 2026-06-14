package com.example.shop.ui.screens.discover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.shop.data.model.CommunityPost
import com.example.shop.data.repository.MockData
import com.example.shop.ui.theme.BackgroundLight
import com.example.shop.ui.theme.PrimaryRed
import kotlinx.coroutines.delay
import android.widget.Toast

@Composable
fun DiscoverScreen(
    onSearchClick: () -> Unit = {}
) {
    val posts = remember { MockData.communityPosts }
    val listState = rememberLazyListState()
    var isRefreshing by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }

    val displayPosts = remember { mutableStateListOf<CommunityPost>() }
    displayPosts.clear()
    displayPosts.addAll(posts)

    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(800)
        isLoading = false
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            delay(1500)
            isRefreshing = false
        }
    }

    LaunchedEffect(isLoadingMore) {
        if (isLoadingMore) {
            delay(1000)
            isLoadingMore = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = PrimaryRed)
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "加载中...", color = Color.Gray)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                DiscoverTopBar(onSearchClick = onSearchClick)

                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(displayPosts, key = { it.id }) { post ->
                            PostCard(post = post)
                        }

                        item {
                            if (isLoadingMore) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = PrimaryRed,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            } else {
                                LoadMoreButton(onClick = { isLoadingMore = true })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverTopBar(
    onSearchClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(48.dp))

        Text(
            text = "发现",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        IconButton(onClick = onSearchClick) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "搜索",
                tint = Color.DarkGray
            )
        }
    }
}

@Composable
private fun PostCard(
    post: CommunityPost
) {
    val context = LocalContext.current
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableIntStateOf(post.likes) }

    val scale by animateFloatAsState(
        targetValue = if (isLiked) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "likeAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        UserHeader(
            author = post.author,
            publishTime = post.publishTime
        )

        Spacer(modifier = Modifier.height(12.dp))

        ImageWall(images = post.images)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = post.content,
            fontSize = 15.sp,
            color = Color.DarkGray,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )

        if (post.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))

            TagsRow(tags = post.tags)
        }

        Spacer(modifier = Modifier.height(12.dp))

        InteractionBar(
            isLiked = isLiked,
            likeCount = likeCount,
            commentCount = post.comments,
            onLikeClick = {
                isLiked = !isLiked
                likeCount = if (isLiked) likeCount + 1 else likeCount - 1
            },
            onCommentClick = {
                Toast.makeText(context, "点击评论", Toast.LENGTH_SHORT).show()
            },
            onShareClick = {
                Toast.makeText(context, "点击分享", Toast.LENGTH_SHORT).show()
            },
            scale = scale
        )
    }
}

@Composable
private fun UserHeader(
    author: com.example.shop.data.model.User,
    publishTime: Long
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = author.avatar,
            contentDescription = "${author.username}的头像",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = author.username,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Text(
                text = formatTimeAgo(publishTime),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        OutlinedButton(
            onClick = { },
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "关注",
                fontSize = 13.sp,
                color = PrimaryRed
            )
        }
    }
}

@Composable
private fun ImageWall(
    images: List<String>
) {
    val context = LocalContext.current

    when (images.size) {
        1 -> {
            AsyncImage(
                model = images[0],
                contentDescription = "图片",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.2f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        Toast.makeText(context, "查看大图", Toast.LENGTH_SHORT).show()
                    },
                contentScale = ContentScale.Crop
            )
        }

        2 -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                images.forEach { imageUrl ->
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "图片",
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                Toast.makeText(context, "查看大图", Toast.LENGTH_SHORT).show()
                            },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        else -> {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = images[0],
                    contentDescription = "图片",
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .aspectRatio(1.5f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            Toast.makeText(context, "查看大图", Toast.LENGTH_SHORT).show()
                        },
                    contentScale = ContentScale.Crop
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (images.size > 1) {
                        AsyncImage(
                            model = images[1],
                            contentDescription = "图片",
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    Toast.makeText(context, "查看大图", Toast.LENGTH_SHORT).show()
                                },
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (images.size > 2) {
                        AsyncImage(
                            model = images[2],
                            contentDescription = "图片",
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    Toast.makeText(context, "查看大图", Toast.LENGTH_SHORT).show()
                                },
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TagsRow(
    tags: List<String>
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { tag ->
            Text(
                text = "#$tag",
                fontSize = 13.sp,
                color = Color(0xFF4A90E2),
                modifier = Modifier.clickable(onClick = { })
            )
        }
    }
}

@Composable
private fun InteractionBar(
    isLiked: Boolean,
    likeCount: Int,
    commentCount: Int,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    scale: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        InteractionItem(
            icon = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            count = likeCount,
            onClick = onLikeClick,
            tint = if (isLiked) PrimaryRed else Color.Gray,
            scale = scale
        )

        InteractionItem(
            icon = Icons.Default.ChatBubbleOutline,
            count = commentCount,
            onClick = onCommentClick,
            tint = Color.Gray
        )

        InteractionItem(
            icon = Icons.Default.Share,
            count = null,
            onClick = onShareClick,
            tint = Color.Gray
        )
    }
}

@Composable
private fun InteractionItem(
    icon: ImageVector,
    count: Int?,
    onClick: () -> Unit,
    tint: Color = Color.Gray,
    scale: Float = 1f
) {
    Row(
        modifier = Modifier.clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((scale * 20).dp)
        )

        if (count != null) {
            Text(
                text = formatCount(count),
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun LoadMoreButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "加载更多",
            fontSize = 14.sp,
            color = PrimaryRed
        )
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "${days}天前"
        hours > 0 -> "${hours}小时前"
        minutes > 0 -> "${minutes}分钟前"
        else -> "刚刚"
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 10000 -> "${count / 10000}w"
        count >= 1000 -> "${count / 1000}k"
        else -> count.toString()
    }
}
