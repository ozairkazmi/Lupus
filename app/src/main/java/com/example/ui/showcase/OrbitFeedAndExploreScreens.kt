package com.example.ui.showcase

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.OrbitOrbitalAvatar
import com.example.ui.components.OrbitWordmark
import com.example.ui.theme.OrbitCoral
import com.example.ui.theme.OrbitCreamCard
import com.example.ui.theme.OrbitCreamElevated
import com.example.ui.theme.OrbitCreamInk
import com.example.ui.theme.OrbitCreamOutline
import com.example.ui.theme.OrbitMidnight
import com.example.ui.theme.OrbitPeach
import com.example.ui.theme.OrbitPeachSoft
import com.example.ui.theme.OrbitSoftPink
import com.example.ui.theme.OrbitSoftPinkLight
import com.example.ui.theme.OrbitSunsetOrange
import com.example.ui.theme.OrbitWarmCream
import com.example.ui.theme.OrbitWarmInk
import com.example.ui.theme.OrbitWarmInkMuted

@Composable
fun OrbitHomeFeedScreen(
    state: OrbitShowcaseState,
    onOpenNotifications: () -> Unit,
    onOpenComments: (ShowcasePost) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenExplore: () -> Unit,
) {
    val context = LocalContext.current
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedStory by remember { mutableStateOf<ShowcaseStory?>(null) }

    val filteredPosts = remember(state.feedPosts.toList(), searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) state.feedPosts.toList()
        else state.feedPosts.filter {
            it.caption.contains(q, ignoreCase = true) ||
                it.authorName.contains(q, ignoreCase = true) ||
                it.username.contains(q, ignoreCase = true)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitWarmCream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar: ORBIT logo + Search & Notification icons
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OrbitWordmark(textColor = OrbitWarmInk)

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = OrbitCreamCard,
                                border = BorderStroke(1.dp, OrbitCreamOutline)
                            ) {
                                IconButton(
                                    onClick = { showSearchBar = !showSearchBar },
                                    modifier = Modifier.testTag("home_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = "Search posts",
                                        tint = OrbitWarmInk
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = OrbitCreamCard,
                                border = BorderStroke(1.dp, OrbitCreamOutline)
                            ) {
                                IconButton(
                                    onClick = onOpenNotifications,
                                    modifier = Modifier.testTag("home_notifications_button")
                                ) {
                                    Box {
                                        Icon(
                                            imageVector = Icons.Outlined.Notifications,
                                            contentDescription = "Notifications",
                                            tint = OrbitWarmInk
                                        )
                                        if (state.unreadTotal > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(OrbitCoral)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Filter feed by creator or keyword...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = OrbitCreamCard,
                                unfocusedContainerColor = OrbitCreamCard,
                                focusedBorderColor = OrbitSunsetOrange,
                                unfocusedBorderColor = OrbitCreamOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Horizontal Story & Community Circles
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(state.stories, key = { it.id }) { story ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .width(72.dp)
                                .clickable {
                                    when {
                                        story.isSelf -> state.navigateTo(OrbitDestination.CREATE)
                                        story.isCommunity -> onOpenExplore()
                                        else -> selectedStory = story
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                OrbitOrbitalAvatar(
                                    displayName = story.name,
                                    drawableRes = story.imageRes,
                                    size = 58.dp,
                                    hasActiveRing = !story.isSelf
                                )
                                if (story.isSelf) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(OrbitSunsetOrange, OrbitCoral))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Add story",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = story.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = OrbitWarmInk,
                                fontWeight = if (story.isCommunity) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Clean Editorial Post Cards or Friendly Human-First Empty State
            if (filteredPosts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = OrbitCreamCard,
                        border = BorderStroke(1.dp, OrbitCreamOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OrbitOrbitalAvatar(
                                displayName = state.profile.displayName.ifEmpty { "Orbit" },
                                size = 64.dp,
                                hasActiveRing = true
                            )
                            Text(
                                text = if (searchQuery.isNotEmpty()) "No posts found" else "No posts in your orbit yet",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrbitWarmInk,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (searchQuery.isNotEmpty())
                                    "No posts match \"$searchQuery\". Try another creator name or topic."
                                else
                                    "ORBIT is strictly human-only. Every post originates from a real registered member. Be the first to share your sunlit thoughts, photos, or start a discussion.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrbitWarmInkMuted,
                                textAlign = TextAlign.Center
                            )
                            if (searchQuery.isEmpty()) {
                                Button(
                                    onClick = { state.navigateTo(OrbitDestination.CREATE) },
                                    colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Be the First to Post", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    OrbitFeedPostCard(
                        post = post,
                        onLike = { state.toggleLike(post.id, context) },
                        onComment = { onOpenComments(post) },
                        onBookmark = { state.toggleBookmark(post.id, context) },
                        onAuthorClick = onOpenProfile,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    if (selectedStory != null) {
        val story = selectedStory!!
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedStory = null },
            containerColor = OrbitMidnight,
            titleContentColor = OrbitCreamInk,
            textContentColor = OrbitCreamInk,
            title = { Text("${story.name} • ${story.subtitle}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (story.imageRes != null) {
                        Image(
                            painter = painterResource(id = story.imageRes),
                            contentDescription = story.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Text(
                        "Live golden-hour story highlight in ${story.name}'s orbit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OrbitPeach
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedStory = null },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun OrbitFeedPostCard(
    post: ShowcasePost,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onBookmark: () -> Unit,
    onAuthorClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val likeColor by animateColorAsState(
        targetValue = if (post.isLiked) OrbitCoral else OrbitWarmInkMuted,
        label = "like_color"
    )
    val bookmarkColor by animateColorAsState(
        targetValue = if (post.isBookmarked) OrbitSunsetOrange else OrbitWarmInkMuted,
        label = "bookmark_color"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = OrbitCreamCard,
        border = BorderStroke(1.dp, OrbitCreamOutline.copy(alpha = 0.8f)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Author Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable(onClick = onAuthorClick)
                ) {
                    OrbitOrbitalAvatar(
                        displayName = post.authorName,
                        drawableRes = post.imageRes,
                        size = 42.dp,
                        hasActiveRing = false
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OrbitWarmInk
                            )
                            if (post.isVerified) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = OrbitSunsetOrange,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = "@${post.username} • ${post.timestamp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrbitWarmInkMuted
                        )
                    }
                }

                if (!post.worldTag.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OrbitPeachSoft
                    ) {
                        Text(
                            text = post.worldTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = OrbitSunsetOrange,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Post Caption
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyLarge,
                color = OrbitWarmInk
            )

            // Large Post Image
            when {
                !post.imageUri.isNullOrBlank() -> {
                    AsyncImage(
                        model = post.imageUri,
                        contentDescription = "Post photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                post.imageRes != null -> {
                    Image(
                        painter = painterResource(id = post.imageRes),
                        contentDescription = "Post visual",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            if (post.pollOptions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.pollOptions.forEach { option ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = OrbitWarmCream,
                            border = BorderStroke(1.dp, OrbitCreamOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = OrbitWarmInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Action Row: Like, Comment, Share, Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onLike)
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("post_like_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = likeColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = formatCompactCount(post.likes),
                            style = MaterialTheme.typography.labelMedium,
                            color = likeColor
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onComment)
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("post_comment_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comment",
                            tint = OrbitWarmInkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${post.comments}",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrbitWarmInkMuted
                        )
                    }

                    IconButton(
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "@${post.username} on ORBIT: ${post.caption}")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share post"))
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = OrbitWarmInkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.testTag("post_bookmark_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = bookmarkColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OrbitExploreScreen(
    state: OrbitShowcaseState,
    onOpenComments: (ShowcasePost) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val context = LocalContext.current
    val categories = listOf("For You", "Communities", "Topics", "Trends")
    var selectedCategory by rememberSaveable { mutableStateOf("For You") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var showParallelWorldsSheet by remember { mutableStateOf(false) }

    val matchingCommunities = remember(state.communities.toList(), query) {
        val q = query.trim()
        if (q.isEmpty()) state.communities.toList()
        else state.communities.filter { it.name.contains(q, true) || it.category.contains(q, true) }
    }
    val trendingPosts = remember(state.feedPosts.toList(), query, selectedCategory) {
        val q = query.trim()
        val base = state.feedPosts.filter {
            q.isEmpty() || it.caption.contains(q, true) || it.authorName.contains(q, true)
        }
        when (selectedCategory) {
            "Trends" -> base.sortedByDescending { it.likes }
            else -> base
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitWarmCream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Large Explore heading + Search icon
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = OrbitWarmInk
                        )
                        Surface(
                            shape = CircleShape,
                            color = OrbitCreamCard,
                            border = BorderStroke(1.dp, OrbitCreamOutline)
                        ) {
                            IconButton(
                                onClick = { showSearch = !showSearch },
                                modifier = Modifier.testTag("explore_search_button")
                            ) {
                                Icon(Icons.Outlined.Search, contentDescription = "Search Explore", tint = OrbitWarmInk)
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Search Parallel Worlds, communities, trends...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = OrbitCreamCard,
                                unfocusedContainerColor = OrbitCreamCard,
                                focusedBorderColor = OrbitSunsetOrange,
                                unfocusedBorderColor = OrbitCreamOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        )
                    }
                }
            }

            // Categories: For You, Communities, Topics, Trends
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { category ->
                        val active = selectedCategory == category
                        Surface(
                            onClick = { selectedCategory = category },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) OrbitMidnight else OrbitCreamCard,
                            border = BorderStroke(1.dp, if (active) OrbitMidnight else OrbitCreamOutline),
                            modifier = Modifier.testTag("explore_cat_$category")
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) OrbitPeach else OrbitWarmInk,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Large Featured Parallel Worlds Banner
            if (selectedCategory == "For You" || selectedCategory == "Topics") {
                item {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth()
                            .height(215.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .clickable { showParallelWorldsSheet = true }
                            .testTag("parallel_worlds_banner")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_parallel_worlds_banner_1796741246578),
                            contentDescription = "Parallel Worlds atmospheric artwork",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to OrbitMidnight.copy(alpha = 0.2f),
                                        1.0f to OrbitMidnight.copy(alpha = 0.92f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = OrbitSunsetOrange.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "FEATURED • PARALLEL WORLDS",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Where Ideas Split Into Living Perspectives",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrbitCreamInk
                            )
                            Text(
                                text = "4 active perspective branches • Tap to enter the horizon",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitPeach
                            )
                        }
                    }
                }
            }

            // Popular Communities Section
            if (selectedCategory == "For You" || selectedCategory == "Communities") {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Popular Communities",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OrbitWarmInk
                            )
                            Text(
                                text = "${matchingCommunities.size} spaces",
                                style = MaterialTheme.typography.labelMedium,
                                color = OrbitSunsetOrange
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(matchingCommunities, key = { it.id }) { community ->
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = OrbitCreamCard,
                                    border = BorderStroke(1.dp, OrbitCreamOutline),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.width(248.dp)
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(118.dp)
                                        ) {
                                            Image(
                                                painter = painterResource(id = community.coverRes),
                                                contentDescription = community.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = OrbitMidnight.copy(alpha = 0.78f),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = community.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OrbitPeach,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = community.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = OrbitWarmInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = community.tagline,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OrbitWarmInkMuted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = community.membersLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OrbitWarmInkMuted
                                                )
                                                if (community.joined) {
                                                    OutlinedButton(
                                                        onClick = { state.toggleJoinCommunity(community.id, context) },
                                                        border = BorderStroke(1.dp, OrbitSunsetOrange),
                                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Joined", color = OrbitSunsetOrange, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { state.toggleJoinCommunity(community.id, context) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral),
                                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Join", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trending Posts Section
            item {
                Text(
                    text = "Trending Posts",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrbitWarmInk,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            if (trendingPosts.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = OrbitCreamCard,
                        border = BorderStroke(1.dp, OrbitCreamOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No trending posts yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OrbitWarmInk
                            )
                            Text(
                                text = "As real people join and share their perspectives, popular discussions will trend here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OrbitWarmInkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(trendingPosts, key = { "trend_${it.id}" }) { post ->
                    OrbitFeedPostCard(
                        post = post,
                        onLike = { state.toggleLike(post.id, context) },
                        onComment = { onOpenComments(post) },
                        onBookmark = { state.toggleBookmark(post.id, context) },
                        onAuthorClick = onOpenProfile,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    if (showParallelWorldsSheet) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showParallelWorldsSheet = false },
            containerColor = OrbitMidnight,
            titleContentColor = OrbitCreamInk,
            textContentColor = OrbitCreamInk,
            title = { Text("Parallel Worlds • Branches") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Topic: \"How should human creative tools evolve in 2027?\"",
                        style = MaterialTheme.typography.titleSmall,
                        color = OrbitPeach
                    )
                    BranchPreviewPill("Tactile Craft", "Physical tools, tactile materials, and organic workflows.", OrbitSunsetOrange)
                    BranchPreviewPill("Human Agency", "Deep focus and craftsmanship without automated noise.", OrbitCoral)
                    BranchPreviewPill("Shared Spaces", "Real-time human co-creation across time zones.", OrbitSoftPink)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showParallelWorldsSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange)
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun BranchPreviewPill(title: String, subtitle: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1A1520),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OrbitCreamInk)
        }
    }
}

private fun formatCompactCount(value: Int): String {
    return if (value >= 1000) String.format(java.util.Locale.US, "%.1fK", value / 1000f) else value.toString()
}
