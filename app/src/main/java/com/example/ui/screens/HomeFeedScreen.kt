package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Bookmark
import com.example.data.model.Circle
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.UiState
import com.example.data.model.World
import com.example.data.model.WorldTopic
import com.example.ui.components.OrbitEmptyStateCard
import com.example.ui.components.OrbitErrorRetryCard
import com.example.ui.components.PostCard
import com.example.ui.components.UserAvatar
import com.example.ui.viewmodel.shareTextContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    currentProfile: PublicProfile,
    followingPostsState: UiState<List<Post>>,
    publicPostsState: UiState<List<Post>>,
    allProfilesState: UiState<List<PublicProfile>>,
    worldsState: UiState<List<World>>,
    topicsState: UiState<List<WorldTopic>>,
    circlesState: UiState<List<Circle>>,
    likedPostIds: Set<String>,
    bookmarks: List<Bookmark>,
    pollVotesByPostId: Map<String, Int>,
    followedWorldIds: Set<String>,
    initialTab: Int = 0,
    onOpenCreate: () -> Unit,
    onOpenWorld: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenCircle: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onBookmarkPost: (Post, Boolean) -> Unit,
    onVotePoll: (Post, Int) -> Unit,
    onReportPost: (Post) -> Unit,
    onBlockAuthor: (Post) -> Unit,
    onMuteAuthor: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onEditPost: (Post) -> Unit = {},
    onQuotePost: (Post) -> Unit = {},
    onFollowWorld: (World) -> Unit,
    onBootstrapStarterWorlds: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }
    var activeExploreTag by rememberSaveable { mutableStateOf<String?>(null) }
    val tabs = listOf("Following", "Explore", "Worlds")
    val bookmarkedIds = bookmarks.map { it.postId }.toSet()

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("home_tab_${label.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            0 -> ChronologicalFollowingTab(
                currentUserId = currentProfile.userId,
                postsState = followingPostsState,
                likedPostIds = likedPostIds,
                bookmarkedIds = bookmarkedIds,
                pollVotesByPostId = pollVotesByPostId,
                onOpenCreate = onOpenCreate,
                onSwitchToExplore = { selectedTab = 1 },
                onOpenProfile = onOpenProfile,
                onLikePost = onLikePost,
                onCommentPost = onCommentPost,
                onSharePost = onSharePost,
                onBookmarkPost = onBookmarkPost,
                onVotePoll = onVotePoll,
                onReportPost = onReportPost,
                onBlockAuthor = onBlockAuthor,
                onMuteAuthor = onMuteAuthor,
                onDeletePost = onDeletePost,
                onEditPost = onEditPost,
                onQuotePost = onQuotePost,
                onHashtagClick = { tag ->
                    activeExploreTag = tag
                    selectedTab = 1
                }
            )

            1 -> ExploreFeedSection(
                currentProfile = currentProfile,
                publicPostsState = publicPostsState,
                allProfilesState = allProfilesState,
                worldsState = worldsState,
                topicsState = topicsState,
                circlesState = circlesState,
                likedPostIds = likedPostIds,
                bookmarkedIds = bookmarkedIds,
                pollVotesByPostId = pollVotesByPostId,
                initialHashtagFilter = activeExploreTag,
                onOpenProfile = onOpenProfile,
                onOpenWorld = onOpenWorld,
                onOpenTopic = onOpenTopic,
                onOpenCircle = onOpenCircle,
                onLikePost = onLikePost,
                onCommentPost = onCommentPost,
                onSharePost = onSharePost,
                onBookmarkPost = onBookmarkPost,
                onVotePoll = onVotePoll,
                onReportPost = onReportPost,
                onBlockAuthor = onBlockAuthor,
                onMuteAuthor = onMuteAuthor,
                onDeletePost = onDeletePost,
                onEditPost = onEditPost,
                onQuotePost = onQuotePost
            )

            2 -> QuickWorldsTab(
                worldsState = worldsState,
                followedWorldIds = followedWorldIds,
                onOpenWorld = onOpenWorld,
                onFollowWorld = onFollowWorld,
                onBootstrapStarterWorlds = onBootstrapStarterWorlds
            )
        }
    }
}

@Composable
private fun ChronologicalFollowingTab(
    currentUserId: String,
    postsState: UiState<List<Post>>,
    likedPostIds: Set<String>,
    bookmarkedIds: Set<String>,
    pollVotesByPostId: Map<String, Int>,
    onOpenCreate: () -> Unit,
    onSwitchToExplore: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onBookmarkPost: (Post, Boolean) -> Unit,
    onVotePoll: (Post, Int) -> Unit,
    onReportPost: (Post) -> Unit,
    onBlockAuthor: (Post) -> Unit,
    onMuteAuthor: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onEditPost: (Post) -> Unit,
    onQuotePost: (Post) -> Unit,
    onHashtagClick: (String) -> Unit,
) {
    val context = LocalContext.current
    var visibleLimit by rememberSaveable { mutableIntStateOf(20) }

    when (postsState) {
        is UiState.Loading -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }

        is UiState.Error -> Column(Modifier.padding(16.dp)) {
            OrbitErrorRetryCard(message = postsState.message)
        }

        is UiState.Success -> {
            val posts = postsState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Chronological Following • Latest posts from you & people you follow",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (posts.isEmpty()) {
                    item {
                        OrbitEmptyStateCard(
                            icon = Icons.Outlined.AutoAwesome,
                            title = "Your Following orbit is quiet",
                            subtitle = "Share your first thought, photo, or poll—or discover creators in Explore.",
                            actionLabel = "Create First Post",
                            onAction = onOpenCreate
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onSwitchToExplore,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Browse Explore")
                        }
                    }
                } else {
                    val paged = posts.take(visibleLimit)
                    items(paged, key = { it.id }) { post ->
                        val isBookmarked = post.id in bookmarkedIds
                        PostCard(
                            post = post,
                            currentUserId = currentUserId,
                            isLiked = post.id in likedPostIds,
                            isBookmarked = isBookmarked,
                            votedPollOption = pollVotesByPostId[post.id],
                            onAuthorClick = onOpenProfile,
                            onLikeClick = { onLikePost(post) },
                            onCommentClick = { onCommentPost(post) },
                            onShareClick = {
                                onSharePost(post)
                                shareTextContent(context, "Post by @${post.authorUsername}", "${post.authorDisplayName} on Orbit:\n${post.text}")
                            },
                            onBookmarkClick = { onBookmarkPost(post, isBookmarked) },
                            onVotePoll = { idx -> onVotePoll(post, idx) },
                            onReportClick = { onReportPost(post) },
                            onBlockAuthorClick = { onBlockAuthor(post) },
                            onMuteAuthorClick = { onMuteAuthor(post) },
                            onDeleteClick = { onDeletePost(post) },
                            onEditClick = { onEditPost(post) },
                            onQuoteClick = { onQuotePost(post) },
                            onHashtagClick = onHashtagClick
                        )
                    }
                    if (posts.size > visibleLimit) {
                        item {
                            OutlinedButton(
                                onClick = { visibleLimit += 20 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Load more posts (${posts.size - visibleLimit} remaining)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreFeedSection(
    currentProfile: PublicProfile,
    publicPostsState: UiState<List<Post>>,
    allProfilesState: UiState<List<PublicProfile>>,
    worldsState: UiState<List<World>>,
    topicsState: UiState<List<WorldTopic>>,
    circlesState: UiState<List<Circle>>,
    likedPostIds: Set<String>,
    bookmarkedIds: Set<String>,
    pollVotesByPostId: Map<String, Int>,
    initialHashtagFilter: String? = null,
    onOpenProfile: (String) -> Unit,
    onOpenWorld: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    onOpenCircle: (String) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onBookmarkPost: (Post, Boolean) -> Unit,
    onVotePoll: (Post, Int) -> Unit,
    onReportPost: (Post) -> Unit,
    onBlockAuthor: (Post) -> Unit,
    onMuteAuthor: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onEditPost: (Post) -> Unit = {},
    onQuotePost: (Post) -> Unit = {},
) {
    val context = LocalContext.current
    val worlds = (worldsState as? UiState.Success)?.data.orEmpty()
    val topics = (topicsState as? UiState.Success)?.data.orEmpty()
    val profiles = (allProfilesState as? UiState.Success)?.data.orEmpty()
        .filter { it.userId != currentProfile.userId }
    val circles = (circlesState as? UiState.Success)?.data.orEmpty()
    val allPublicPosts = (publicPostsState as? UiState.Success)?.data.orEmpty()

    var selectedTypeFilter by rememberSaveable { mutableStateOf("All") }
    var selectedHashtag by rememberSaveable(initialHashtagFilter) { mutableStateOf(initialHashtagFilter) }

    val trendingHashtags = remember(allPublicPosts) {
        val counts = linkedMapOf<String, Int>()
        val regex = Regex("#[A-Za-z0-9_]{2,30}")
        allPublicPosts.forEach { p ->
            regex.findAll(p.text).forEach { m ->
                val tag = m.value
                counts[tag] = (counts[tag] ?: 0) + 1
            }
        }
        counts.entries.sortedByDescending { it.value }.map { it.key }.take(10)
    }

    val filteredPosts = remember(allPublicPosts, selectedTypeFilter, selectedHashtag) {
        allPublicPosts.filter { post ->
            val typeOk = when (selectedTypeFilter) {
                "Polls" -> post.postType == "poll"
                "Discussions" -> post.postType == "discussion"
                "Media" -> post.postType == "photo" || post.postType == "video" || !post.mediaUrl.isNullOrBlank()
                else -> true
            }
            val tagOk = selectedHashtag == null || post.text.contains(selectedHashtag!!, ignoreCase = true)
            typeOk && tagOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (worlds.isNotEmpty()) {
            item {
                Text("Interesting Worlds", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(worlds.take(8), key = { it.id }) { world ->
                        Surface(
                            modifier = Modifier
                                .width(200.dp)
                                .clickable { onOpenWorld(world.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text(world.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(world.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${world.membersCount} members • ${world.topicsCount} topics", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        if (topics.isNotEmpty()) {
            item {
                Text("Popular Branched Discussions", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    topics.take(4).forEach { topic ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenTopic(topic.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.AccountTree, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(topic.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${topic.worldName} • ${topic.branchesCount} perspective branches", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (profiles.isNotEmpty()) {
            item {
                Text("Creators on Orbit", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(profiles.take(10), key = { it.userId }) { creator ->
                        Surface(
                            modifier = Modifier
                                .width(156.dp)
                                .clickable { onOpenProfile(creator.userId) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UserAvatar(displayName = creator.displayName, avatarUrl = creator.avatarUrl, size = 46.dp)
                                Text(creator.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("@${creator.username}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (circles.isNotEmpty()) {
            item {
                Text("Active Circles", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(circles.take(8), key = { it.id }) { circle ->
                        Surface(
                            modifier = Modifier
                                .width(190.dp)
                                .clickable { onOpenCircle(circle.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(circle.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${circle.membersCount} members", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Community Stream", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Polls", "Discussions", "Media")) { typeChip ->
                        FilterChip(
                            selected = selectedTypeFilter == typeChip,
                            onClick = { selectedTypeFilter = typeChip },
                            label = { Text(typeChip) },
                            modifier = Modifier.testTag("explore_type_$typeChip")
                        )
                    }
                    items(trendingHashtags) { tag ->
                        FilterChip(
                            selected = selectedHashtag.equals(tag, ignoreCase = true),
                            onClick = {
                                selectedHashtag = if (selectedHashtag.equals(tag, ignoreCase = true)) null else tag
                            },
                            label = { Text(tag) }
                        )
                    }
                }
            }
        }

        when (publicPostsState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { OrbitErrorRetryCard(message = publicPostsState.message) }
            is UiState.Success -> {
                if (filteredPosts.isEmpty()) {
                    item {
                        OrbitEmptyStateCard(
                            icon = Icons.Outlined.Forum,
                            title = if (selectedHashtag != null || selectedTypeFilter != "All") "No matching posts" else "No public posts yet",
                            subtitle = if (selectedHashtag != null || selectedTypeFilter != "All") {
                                "Try clearing the active filter to browse all public Orbit posts."
                            } else {
                                "Be the first to share a post, photo, poll, or discussion in Explore."
                            },
                            actionLabel = if (selectedHashtag != null || selectedTypeFilter != "All") "Reset Filters" else null,
                            onAction = {
                                selectedTypeFilter = "All"
                                selectedHashtag = null
                            }
                        )
                    }
                } else {
                    items(filteredPosts.take(30), key = { it.id }) { post ->
                        val isBookmarked = post.id in bookmarkedIds
                        PostCard(
                            post = post,
                            currentUserId = currentProfile.userId,
                            isLiked = post.id in likedPostIds,
                            isBookmarked = isBookmarked,
                            votedPollOption = pollVotesByPostId[post.id],
                            onAuthorClick = onOpenProfile,
                            onLikeClick = { onLikePost(post) },
                            onCommentClick = { onCommentPost(post) },
                            onShareClick = {
                                onSharePost(post)
                                shareTextContent(context, "Post by @${post.authorUsername}", "${post.authorDisplayName} on Orbit:\n${post.text}")
                            },
                            onBookmarkClick = { onBookmarkPost(post, isBookmarked) },
                            onVotePoll = { idx -> onVotePoll(post, idx) },
                            onReportClick = { onReportPost(post) },
                            onBlockAuthorClick = { onBlockAuthor(post) },
                            onMuteAuthorClick = { onMuteAuthor(post) },
                            onDeleteClick = { onDeletePost(post) },
                            onEditClick = { onEditPost(post) },
                            onQuoteClick = { onQuotePost(post) },
                            onHashtagClick = { tag ->
                                selectedHashtag = if (selectedHashtag.equals(tag, ignoreCase = true)) null else tag
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickWorldsTab(
    worldsState: UiState<List<World>>,
    followedWorldIds: Set<String>,
    onOpenWorld: (String) -> Unit,
    onFollowWorld: (World) -> Unit,
    onBootstrapStarterWorlds: () -> Unit,
) {
    when (worldsState) {
        is UiState.Loading -> Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) { CircularProgressIndicator() }
        is UiState.Error -> Column(Modifier.padding(16.dp)) { OrbitErrorRetryCard(worldsState.message) }
        is UiState.Success -> {
            val worlds = worldsState.data
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (worlds.isEmpty()) {
                    item {
                        OrbitEmptyStateCard(
                            icon = Icons.Outlined.Public,
                            title = "Launch Orbit Worlds",
                            subtitle = "Initialize starter Worlds (Technology, Education, Science, Music, Creativity, Business) with connected perspective branches.",
                            actionLabel = "Launch Starter Worlds",
                            onAction = onBootstrapStarterWorlds
                        )
                    }
                } else {
                    items(worlds, key = { it.id }) { world ->
                        val isFollowing = world.id in followedWorldIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenWorld(world.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(world.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    Text(world.name, style = MaterialTheme.typography.titleMedium)
                                    Text(world.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${world.membersCount} explorers • ${world.topicsCount} topics", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(12.dp))
                                if (isFollowing) {
                                    OutlinedButton(onClick = { onFollowWorld(world) }) { Text("Following") }
                                } else {
                                    Button(onClick = { onFollowWorld(world) }) { Text("Follow") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
