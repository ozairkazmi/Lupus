package com.example.ui.showcase

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.R

enum class OrbitDestination {
    WELCOME,
    HOME,
    EXPLORE,
    CREATE,
    INBOX,
    PROFILE
}

data class ShowcaseStory(
    val id: String,
    val name: String,
    val subtitle: String,
    @DrawableRes val imageRes: Int?,
    val isSelf: Boolean = false,
    val isCommunity: Boolean = false,
)

data class ShowcasePost(
    val id: String,
    val authorName: String,
    val username: String,
    val isVerified: Boolean,
    val timestamp: String,
    val caption: String,
    @DrawableRes val imageRes: Int? = null,
    val imageUri: String? = null,
    val worldTag: String? = null,
    val likes: Int,
    val comments: Int,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val sampleComments: List<Pair<String, String>> = emptyList(),
)

data class ShowcaseCommunity(
    val id: String,
    val name: String,
    val category: String,
    val membersLabel: String,
    val tagline: String,
    @DrawableRes val coverRes: Int,
    val joined: Boolean = false,
)

data class ShowcaseInboxItem(
    val id: String,
    val name: String,
    val handle: String,
    val preview: String,
    val timestamp: String,
    val unreadCount: Int = 0,
    val isNotification: Boolean = false,
    @DrawableRes val avatarRes: Int? = null,
)

data class ShowcaseProfile(
    val displayName: String = "Aria Solis",
    val username: String = "ariasolis",
    val bio: String = "Visual storyteller & product designer exploring golden-hour architecture, spatial audio, and Parallel Worlds.",
    val postsCount: Int = 48,
    val followersLabel: String = "14.2K",
    val followingCount: Int = 312,
    val isVerified: Boolean = true,
    val interests: List<String> = listOf("Golden Hour", "Architecture", "Spatial Sound", "Parallel Worlds", "Film Photo"),
)

class OrbitShowcaseState {
    var currentDestination by mutableStateOf(OrbitDestination.WELCOME)
    var previousTab by mutableStateOf(OrbitDestination.HOME)
    var inboxInitialTab by mutableStateOf(0)

    var profile by mutableStateOf(ShowcaseProfile())
        private set

    val stories = mutableStateListOf(
        ShowcaseStory("s0", "Your Orbit", "Add", R.drawable.img_feed_sunset_studio_1796741247716, isSelf = true),
        ShowcaseStory("s1", "Sunset Club", "World", R.drawable.img_orbit_sunset_city_1796741245343, isCommunity = true),
        ShowcaseStory("s2", "Maya Lin", "Live", R.drawable.img_feed_neon_dusk_1796741247576),
        ShowcaseStory("s3", "Kai Vance", "Photo", R.drawable.img_parallel_worlds_banner_1796741246578),
        ShowcaseStory("s4", "Design Lab", "Circle", R.drawable.img_profile_sunset_header_1796741246747, isCommunity = true),
        ShowcaseStory("s5", "Nora Hayes", "Audio", null),
    )

    val feedPosts = mutableStateListOf(
        ShowcasePost(
            id = "p1",
            authorName = "Maya Lin",
            username = "mayalin",
            isVerified = true,
            timestamp = "14m ago",
            caption = "Golden hour hit the terracotta arches just right today. Nothing beats building together in open-air spaces as the skyline turns coral. #GoldenHour #OrbitStudio",
            imageRes = R.drawable.img_feed_sunset_studio_1796741247716,
            worldTag = "Architecture & Light",
            likes = 1284,
            comments = 64,
            isLiked = true,
            sampleComments = listOf(
                "kai_v" to "The light through those concrete arches is unreal.",
                "ariasolis" to "Save me a seat by the olive tree next Friday!"
            )
        ),
        ShowcasePost(
            id = "p2",
            authorName = "Kai Vance",
            username = "kaivance",
            isVerified = true,
            timestamp = "1h ago",
            caption = "Tonight's vinyl listening session at Dusk Lounge — spinning warm ambient synth records under coral pendant glow. Drop your favorite late-evening track below.",
            imageRes = R.drawable.img_feed_neon_dusk_1796741247576,
            worldTag = "Soundscapes",
            likes = 892,
            comments = 41,
            sampleComments = listOf(
                "nora.h" to "Adding Boards of Canada to the queue right now."
            )
        ),
        ShowcasePost(
            id = "p3",
            authorName = "Parallel Worlds",
            username = "parallelworlds",
            isVerified = true,
            timestamp = "3h ago",
            caption = "New branched conversation open: How will spatial computing reshape creative studios over the next 5 years? Explore 4 distinct perspectives inside the World.",
            imageRes = R.drawable.img_parallel_worlds_banner_1796741246578,
            worldTag = "Parallel Worlds",
            likes = 2140,
            comments = 188,
            isBookmarked = true,
            sampleComments = listOf(
                "elena_r" to "Tactile collaboration matters way more than headsets alone."
            )
        ),
    )

    val communities = mutableStateListOf(
        ShowcaseCommunity(
            id = "c1",
            name = "Golden Hour Collective",
            category = "Photography",
            membersLabel = "28.4K members",
            tagline = "Chasing twilight horizons, warm film tones, and urban light.",
            coverRes = R.drawable.img_feed_sunset_studio_1796741247716,
            joined = true
        ),
        ShowcaseCommunity(
            id = "c2",
            name = "Nocturne Vinyl & Sound",
            category = "Music",
            membersLabel = "19.1K members",
            tagline = "Listening bars, analog synths, and late-night creative playlists.",
            coverRes = R.drawable.img_feed_neon_dusk_1796741247576,
            joined = false
        ),
        ShowcaseCommunity(
            id = "c3",
            name = "Future Skyline Architects",
            category = "Design",
            membersLabel = "42.0K members",
            tagline = "Sustainable cities, warm materials, and human-centered spaces.",
            coverRes = R.drawable.img_orbit_sunset_city_1796741245343,
            joined = false
        ),
    )

    val inboxItems = mutableStateListOf(
        ShowcaseInboxItem(
            id = "i1",
            name = "Maya Lin",
            handle = "@mayalin",
            preview = "Sent you the sunset rooftop film scans — check frame 12!",
            timestamp = "2m",
            unreadCount = 2,
            avatarRes = R.drawable.img_feed_sunset_studio_1796741247716
        ),
        ShowcaseInboxItem(
            id = "i2",
            name = "Kai Vance",
            handle = "@kaivance",
            preview = "Are you joining the Parallel Worlds audio room at 8 PM?",
            timestamp = "18m",
            unreadCount = 1,
            avatarRes = R.drawable.img_feed_neon_dusk_1796741247576
        ),
        ShowcaseInboxItem(
            id = "n1",
            name = "Nora Hayes",
            handle = "@norahayes",
            preview = "Liked your sunset studio photo and bookmarked it",
            timestamp = "42m",
            unreadCount = 1,
            isNotification = true
        ),
        ShowcaseInboxItem(
            id = "i3",
            name = "Design Lab Circle",
            handle = "@designlab",
            preview = "Elena: Let's lock the warm cream card radius at 24dp.",
            timestamp = "1h",
            unreadCount = 0,
            avatarRes = R.drawable.img_profile_sunset_header_1796741246747
        ),
        ShowcaseInboxItem(
            id = "n2",
            name = "Parallel Worlds",
            handle = "@parallelworlds",
            preview = "Your perspective branch received 24 new upvotes today",
            timestamp = "3h",
            unreadCount = 0,
            isNotification = true,
            avatarRes = R.drawable.img_parallel_worlds_banner_1796741246578
        ),
        ShowcaseInboxItem(
            id = "i4",
            name = "Soren Sato",
            handle = "@sorensato",
            preview = "Loved the gradient palette on your latest concept.",
            timestamp = "5h",
            unreadCount = 0
        ),
    )

    val profileGridImages = listOf(
        R.drawable.img_feed_sunset_studio_1796741247716,
        R.drawable.img_feed_neon_dusk_1796741247576,
        R.drawable.img_orbit_sunset_city_1796741245343,
        R.drawable.img_parallel_worlds_banner_1796741246578,
        R.drawable.img_profile_sunset_header_1796741246747,
        R.drawable.img_feed_sunset_studio_1796741247716,
    )

    val unreadTotal: Int
        get() = inboxItems.sumOf { it.unreadCount }

    fun navigateTo(dest: OrbitDestination) {
        if (dest == OrbitDestination.CREATE) {
            if (currentDestination != OrbitDestination.CREATE && currentDestination != OrbitDestination.WELCOME) {
                previousTab = currentDestination
            }
        }
        currentDestination = dest
    }

    fun openNotificationsInInbox() {
        inboxInitialTab = 2
        currentDestination = OrbitDestination.INBOX
    }

    fun toggleLike(postId: String) {
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            val next = !post.isLiked
            feedPosts[idx] = post.copy(
                isLiked = next,
                likes = if (next) post.likes + 1 else (post.likes - 1).coerceAtLeast(0)
            )
        }
    }

    fun toggleBookmark(postId: String) {
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            feedPosts[idx] = post.copy(isBookmarked = !post.isBookmarked)
        }
    }

    fun addComment(postId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            feedPosts[idx] = post.copy(
                comments = post.comments + 1,
                sampleComments = post.sampleComments + (profile.username to clean)
            )
        }
    }

    fun toggleJoinCommunity(communityId: String) {
        val idx = communities.indexOfFirst { it.id == communityId }
        if (idx >= 0) {
            val c = communities[idx]
            communities[idx] = c.copy(joined = !c.joined)
        }
    }

    fun markInboxRead(itemId: String) {
        val idx = inboxItems.indexOfFirst { it.id == itemId }
        if (idx >= 0) {
            inboxItems[idx] = inboxItems[idx].copy(unreadCount = 0)
        }
    }

    fun publishNewPost(
        text: String,
        modeLabel: String,
        audience: String,
        @DrawableRes previewRes: Int?,
        pickedUri: String?,
    ) {
        val newPost = ShowcasePost(
            id = "p_${System.currentTimeMillis()}",
            authorName = profile.displayName,
            username = profile.username,
            isVerified = profile.isVerified,
            timestamp = "Just now",
            caption = text.ifBlank { "Shared a $modeLabel in $audience" },
            imageRes = if (pickedUri == null) previewRes else null,
            imageUri = pickedUri,
            worldTag = if (modeLabel == "Room" || modeLabel == "Poll") "$modeLabel • $audience" else audience,
            likes = 1,
            comments = 0,
            isLiked = false,
            isBookmarked = false
        )
        feedPosts.add(0, newPost)
        profile = profile.copy(postsCount = profile.postsCount + 1)
        currentDestination = OrbitDestination.HOME
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        interests: List<String>,
    ) {
        profile = profile.copy(
            displayName = displayName.trim().ifEmpty { profile.displayName },
            username = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "").ifEmpty { profile.username },
            bio = bio.trim(),
            interests = interests.ifEmpty { profile.interests }
        )
    }
}
