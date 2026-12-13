package com.example.ui.showcase

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.R
import com.example.data.repository.OrbitDataSanitizer
import com.example.data.repository.OrbitHumanStorage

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
    val isVerified: Boolean = false,
    val timestamp: String,
    val caption: String,
    @DrawableRes val imageRes: Int? = null,
    val imageUri: String? = null,
    val worldTag: String? = null,
    val likes: Int = 0,
    val comments: Int = 0,
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val sampleComments: List<Pair<String, String>> = emptyList(),
    val pollOptions: List<String> = emptyList(),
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
    val displayName: String = "",
    val username: String = "",
    val bio: String = "Human creator on ORBIT.",
    val postsCount: Int = 0,
    val followersLabel: String = "0",
    val followingCount: Int = 0,
    val isVerified: Boolean = false,
    val interests: List<String> = listOf("Photography", "Creative Tech", "Sound", "Design"),
)

class OrbitShowcaseState {
    var currentDestination by mutableStateOf(OrbitDestination.WELCOME)
    var previousTab by mutableStateOf(OrbitDestination.HOME)
    var inboxInitialTab by mutableStateOf(0)

    var profile by mutableStateOf(ShowcaseProfile())
        private set

    val isUserRegistered: Boolean
        get() = profile.username.isNotBlank()

    // Strictly human-only: Stories list starts only with the active human's story creator circle
    val stories = mutableStateListOf(
        ShowcaseStory("self", "Your Orbit", "Add", null, isSelf = true)
    )

    // Strictly human-only: Feed posts list contains ONLY genuine human-created posts. No bots or fake seeds.
    val feedPosts = mutableStateListOf<ShowcasePost>()

    // Real topical communities for human creators
    val communities = mutableStateListOf(
        ShowcaseCommunity(
            id = "c1",
            name = "Golden Hour Collective",
            category = "Photography",
            membersLabel = "Open Community",
            tagline = "Chasing twilight horizons, warm film tones, and urban light.",
            coverRes = R.drawable.img_feed_sunset_studio_1796741247716,
            joined = false
        ),
        ShowcaseCommunity(
            id = "c2",
            name = "Nocturne Vinyl & Sound",
            category = "Music",
            membersLabel = "Open Community",
            tagline = "Listening bars, analog synths, and late-night creative playlists.",
            coverRes = R.drawable.img_feed_neon_dusk_1796741247576,
            joined = false
        ),
        ShowcaseCommunity(
            id = "c3",
            name = "Future Skyline Architects",
            category = "Design",
            membersLabel = "Open Community",
            tagline = "Sustainable cities, warm materials, and human-centered spaces.",
            coverRes = R.drawable.img_orbit_sunset_city_1796741245343,
            joined = false
        ),
    )

    // Strictly human-only: Inbox conversations and notifications contain ONLY real interactions.
    val inboxItems = mutableStateListOf<ShowcaseInboxItem>()

    // Profile photo moments published by this authentic user
    val profileGridImages = mutableStateListOf<Int>()
    val profileGridUris = mutableStateListOf<String>()

    val unreadTotal: Int
        get() = inboxItems.sumOf { it.unreadCount }

    fun initializeFromContext(context: Context) {
        OrbitDataSanitizer.performDatabaseCleanupAndBackup(context)
        val storage = OrbitHumanStorage(context)
        val lastUser = storage.getLastLoggedInUsername()
        if (!lastUser.isNullOrBlank()) {
            val savedState = storage.loadAccount(lastUser)
            if (savedState != null) {
                applyLoadedAccount(savedState)
            }
        }
    }

    fun signInOrRegisterHuman(inputName: String, context: Context): Boolean {
        val cleanName = inputName.trim()
        if (cleanName.length < 2) return false

        val storage = OrbitHumanStorage(context)
        val existing = storage.findUserByDisplayNameOrHandle(cleanName)

        if (existing != null) {
            applyLoadedAccount(existing)
            storage.setLastLoggedInUsername(existing.profile.username)
        } else {
            val asciiSlug = cleanName.lowercase().replace(Regex("[^a-z0-9_]"), "").take(24)
            val handle = asciiSlug.ifEmpty {
                "user_${cleanName.hashCode().toUInt().toString(16)}"
            }
            val newProfile = ShowcaseProfile(
                displayName = cleanName,
                username = handle,
                bio = "Human creator on ORBIT.",
                postsCount = 0,
                followersLabel = "0",
                followingCount = 0,
                isVerified = false,
                interests = listOf("Photography", "Creative Tech", "Sound", "Design")
            )
            profile = newProfile
            feedPosts.clear()
            inboxItems.clear()
            profileGridImages.clear()
            profileGridUris.clear()
            for (i in communities.indices) {
                communities[i] = communities[i].copy(joined = false)
            }

            stories.clear()
            stories.add(ShowcaseStory("self", "Your Orbit", "Add", null, isSelf = true))

            storage.saveAccount(
                profile = newProfile,
                posts = emptyList(),
                inbox = emptyList(),
                photoUris = emptyList(),
                joinedCommunityIds = emptySet()
            )
            storage.setLastLoggedInUsername(newProfile.username)
        }

        navigateTo(OrbitDestination.HOME)
        return true
    }

    private fun applyLoadedAccount(saved: OrbitHumanStorage.StoredHumanState) {
        profile = saved.profile
        feedPosts.clear()
        feedPosts.addAll(saved.posts)
        inboxItems.clear()
        inboxItems.addAll(saved.inbox)
        profileGridUris.clear()
        profileGridUris.addAll(saved.photoUris)

        profileGridImages.clear()
        saved.posts.forEach { p ->
            if (p.imageRes != null && !profileGridImages.contains(p.imageRes)) {
                profileGridImages.add(p.imageRes)
            }
        }

        for (i in communities.indices) {
            val c = communities[i]
            communities[i] = c.copy(joined = c.id in saved.joinedCommunityIds)
        }

        stories.clear()
        stories.add(ShowcaseStory("self", "Your Orbit", "Add", null, isSelf = true))
    }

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

    fun toggleLike(postId: String, context: Context? = null) {
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            val next = !post.isLiked
            feedPosts[idx] = post.copy(
                isLiked = next,
                likes = if (next) post.likes + 1 else (post.likes - 1).coerceAtLeast(0)
            )
            persistCurrentState(context)
        }
    }

    fun toggleBookmark(postId: String, context: Context? = null) {
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            feedPosts[idx] = post.copy(isBookmarked = !post.isBookmarked)
            persistCurrentState(context)
        }
    }

    fun addComment(postId: String, text: String, context: Context? = null) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val idx = feedPosts.indexOfFirst { it.id == postId }
        if (idx >= 0) {
            val post = feedPosts[idx]
            feedPosts[idx] = post.copy(
                comments = post.comments + 1,
                sampleComments = post.sampleComments + (profile.username.ifEmpty { "human" } to clean)
            )
            persistCurrentState(context)
        }
    }

    fun toggleJoinCommunity(communityId: String, context: Context? = null) {
        val idx = communities.indexOfFirst { it.id == communityId }
        if (idx >= 0) {
            val c = communities[idx]
            communities[idx] = c.copy(joined = !c.joined)
            persistCurrentState(context)
        }
    }

    fun markInboxRead(itemId: String, context: Context? = null) {
        val idx = inboxItems.indexOfFirst { it.id == itemId }
        if (idx >= 0) {
            inboxItems[idx] = inboxItems[idx].copy(unreadCount = 0)
            persistCurrentState(context)
        }
    }

    fun sendDirectMessage(recipient: String, messageText: String, context: Context? = null) {
        val cleanRecipient = recipient.trim().removePrefix("@")
        val cleanMsg = messageText.trim()
        if (cleanRecipient.isEmpty() || cleanMsg.isEmpty()) return

        val item = ShowcaseInboxItem(
            id = "msg_${System.currentTimeMillis()}",
            name = cleanRecipient,
            handle = "@${cleanRecipient.lowercase()}",
            preview = "You: $cleanMsg",
            timestamp = "Just now",
            unreadCount = 0
        )
        inboxItems.add(0, item)
        persistCurrentState(context)
    }

    fun publishNewPost(
        text: String,
        modeLabel: String,
        audience: String,
        @DrawableRes previewRes: Int?,
        pickedUri: String?,
        pollOptions: List<String> = emptyList(),
        context: Context? = null,
    ) {
        val authorDisplayName = profile.displayName.ifBlank { "Human Creator" }
        val authorUsername = profile.username.ifBlank { "creator" }
        val cleanPollOptions = if (modeLabel == "Poll") {
            pollOptions.map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val newPost = ShowcasePost(
            id = "p_${System.currentTimeMillis()}",
            authorName = authorDisplayName,
            username = authorUsername,
            isVerified = profile.isVerified,
            timestamp = "Just now",
            caption = text.trim().ifBlank { "Shared a $modeLabel in $audience" },
            imageRes = if (pickedUri == null) previewRes else null,
            imageUri = pickedUri,
            worldTag = if (modeLabel == "Room" || modeLabel == "Poll") "$modeLabel • $audience" else audience,
            likes = 0,
            comments = 0,
            isLiked = false,
            isBookmarked = false,
            pollOptions = cleanPollOptions
        )
        feedPosts.add(0, newPost)

        if (pickedUri != null) {
            profileGridUris.add(0, pickedUri)
        } else if (previewRes != null) {
            profileGridImages.add(0, previewRes)
        }

        profile = profile.copy(postsCount = feedPosts.size)
        persistCurrentState(context)
        currentDestination = OrbitDestination.HOME
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        interests: List<String>,
        context: Context? = null,
    ) {
        val cleanDisplay = displayName.trim().ifEmpty { profile.displayName }
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "").ifEmpty { profile.username }
        profile = profile.copy(
            displayName = cleanDisplay,
            username = cleanUsername,
            bio = bio.trim(),
            interests = interests.ifEmpty { profile.interests }
        )
        // Update author info on posts authored by this user so UI stays consistent
        for (i in feedPosts.indices) {
            feedPosts[i] = feedPosts[i].copy(
                authorName = cleanDisplay,
                username = cleanUsername
            )
        }
        persistCurrentState(context)
    }

    private fun persistCurrentState(context: Context?) {
        if (context == null || profile.username.isBlank()) return
        try {
            val storage = OrbitHumanStorage(context)
            storage.saveAccount(
                profile = profile,
                posts = feedPosts.toList(),
                inbox = inboxItems.toList(),
                photoUris = profileGridUris.toList(),
                joinedCommunityIds = communities.filter { it.joined }.map { it.id }.toSet()
            )
        } catch (_: Exception) {}
    }
}
