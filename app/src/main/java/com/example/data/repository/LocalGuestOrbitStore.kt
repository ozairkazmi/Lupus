package com.example.data.repository

import android.content.Context
import com.example.data.model.Bookmark
import com.example.data.model.BranchContribution
import com.example.data.model.Circle
import com.example.data.model.CircleMember
import com.example.data.model.Comment
import com.example.data.model.LoopContribution
import com.example.data.model.OpenLoop
import com.example.data.model.OrbitNotification
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.data.model.SafetyReport
import com.example.data.model.ThemeMode
import com.example.data.model.TopicBranch
import com.example.data.model.UserRelation
import com.example.data.model.UserSettings
import com.example.data.model.World
import com.example.data.model.WorldTopic
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date
import java.util.UUID

class LocalGuestOrbitStore(
    context: Context,
) : OrbitProfileSource, OrbitFeedSource, OrbitWorldSource, OrbitCommunitySource, OrbitSafetySource {

    private val file = File(context.applicationContext.filesDir, "orbit_guest_workspace.json")
    private val mutex = Mutex()

    private val guestId = "guest_local"

    private val profileFlow = MutableStateFlow<PublicProfile?>(null)
    private val otherProfilesFlow = MutableStateFlow<List<PublicProfile>>(emptyList())
    private val settingsFlow = MutableStateFlow<UserSettings?>(null)
    private val followingFlow = MutableStateFlow<List<UserRelation>>(emptyList())
    private val blocksFlow = MutableStateFlow<List<UserRelation>>(emptyList())
    private val mutesFlow = MutableStateFlow<List<UserRelation>>(emptyList())
    private val bookmarksFlow = MutableStateFlow<List<Bookmark>>(emptyList())
    private val postsFlow = MutableStateFlow<List<Post>>(emptyList())
    private val commentsFlow = MutableStateFlow<List<Comment>>(emptyList())
    private val likedPostIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val pollVotesFlow = MutableStateFlow<Map<String, Int>>(emptyMap())
    private val worldsFlow = MutableStateFlow<List<World>>(emptyList())
    private val followedWorldIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val topicsFlow = MutableStateFlow<List<WorldTopic>>(emptyList())
    private val branchesFlow = MutableStateFlow<List<TopicBranch>>(emptyList())
    private val branchContribsFlow = MutableStateFlow<List<BranchContribution>>(emptyList())
    private val circlesFlow = MutableStateFlow<List<Circle>>(emptyList())
    private val circleMembersFlow = MutableStateFlow<List<CircleMember>>(emptyList())
    private val loopsFlow = MutableStateFlow<List<OpenLoop>>(emptyList())
    private val loopContribsFlow = MutableStateFlow<List<LoopContribution>>(emptyList())
    private val followedLoopIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val notificationsFlow = MutableStateFlow<List<OrbitNotification>>(emptyList())

    suspend fun initializeForGuest(displayName: String, username: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (file.exists()) {
                val loaded = loadFromDiskLocked()
                if (loaded && profileFlow.value != null) {
                    return@withLock
                }
            }
            seedDefaultWorkspaceLocked(displayName, username)
            saveToDiskLocked()
        }
    }

    suspend fun clearAllLocalGuestData() = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (file.exists()) file.delete()
            profileFlow.value = null
            otherProfilesFlow.value = emptyList()
            settingsFlow.value = null
            followingFlow.value = emptyList()
            blocksFlow.value = emptyList()
            mutesFlow.value = emptyList()
            bookmarksFlow.value = emptyList()
            postsFlow.value = emptyList()
            commentsFlow.value = emptyList()
            likedPostIdsFlow.value = emptySet()
            pollVotesFlow.value = emptyMap()
            worldsFlow.value = emptyList()
            followedWorldIdsFlow.value = emptySet()
            topicsFlow.value = emptyList()
            branchesFlow.value = emptyList()
            branchContribsFlow.value = emptyList()
            circlesFlow.value = emptyList()
            circleMembersFlow.value = emptyList()
            loopsFlow.value = emptyList()
            loopContribsFlow.value = emptyList()
            followedLoopIdsFlow.value = emptySet()
            notificationsFlow.value = emptyList()
        }
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"

    private fun seedDefaultWorkspaceLocked(displayName: String, username: String) {
        val now = Timestamp.now()
        val cleanName = displayName.trim().take(50).ifEmpty { "Orbit Guest" }
        val cleanHandle = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
            .take(30).ifEmpty { "orbit_guest" }

        val me = PublicProfile(
            id = guestId,
            userId = guestId,
            username = cleanHandle,
            displayName = cleanName,
            bio = "Exploring Orbit in local guest mode. All posts, branches, and notes save on this device.",
            interests = listOf("Technology", "Creativity"),
            createdAt = now,
            updatedAt = now
        )
        profileFlow.value = me
        otherProfilesFlow.value = listOf(me)
        settingsFlow.value = UserSettings(
            id = guestId,
            userId = guestId,
            createdAt = now,
            updatedAt = now
        )

        val wTech = World(
            id = "world_tech",
            name = "Technology World",
            description = "AI, robotics, open-source software, and the future of computing.",
            category = "Technology",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 1,
            createdAt = now,
            updatedAt = now
        )
        val wEdu = World(
            id = "world_edu",
            name = "Education World",
            description = "Reimagining learning, classrooms, tools, and global mentorship.",
            category = "Education",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 1,
            createdAt = now,
            updatedAt = now
        )
        val wSci = World(
            id = "world_sci",
            name = "Science World",
            description = "Space exploration, physics, biotech, and empirical breakthroughs.",
            category = "Science",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val wCre = World(
            id = "world_creativity",
            name = "Creativity World",
            description = "Visual design, architecture, writing, and digital craft.",
            category = "Creativity",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val wMusic = World(
            id = "world_music",
            name = "Music World",
            description = "Production, live soundscapes, theory, and independent artists.",
            category = "Music",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val wBiz = World(
            id = "world_business",
            name = "Business World",
            description = "Founders, sustainable models, product strategy, and leadership.",
            category = "Business",
            creatorId = guestId,
            membersCount = 1,
            topicsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        worldsFlow.value = listOf(wEdu, wTech, wSci, wCre, wMusic, wBiz)
        followedWorldIdsFlow.value = setOf(wEdu.id, wTech.id)

        val topicAiEdu = WorldTopic(
            id = "topic_ai_edu",
            worldId = wEdu.id,
            worldName = wEdu.name,
            title = "Will AI change education?",
            summary = "Explore how intelligent tools reshape classrooms, student agency, and the role of educators.",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            branchesCount = 4,
            contributionsCount = 2,
            createdAt = now,
            updatedAt = now
        )
        val topicFrontier = WorldTopic(
            id = "topic_open_models",
            worldId = wTech.id,
            worldName = wTech.name,
            title = "Open-source vs closed frontier models",
            summary = "Comparing transparency, safety governance, and community innovation.",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            branchesCount = 2,
            contributionsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        topicsFlow.value = listOf(topicAiEdu, topicFrontier)

        val b1 = TopicBranch(
            id = "branch_improve",
            topicId = topicAiEdu.id,
            worldId = wEdu.id,
            stanceTitle = "AI will improve education",
            description = "Personalized tutoring and instant feedback unlock mastery for every learner.",
            accentType = "pro",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 4,
            contributionsCount = 1,
            createdAt = now,
            updatedAt = now
        )
        val b2 = TopicBranch(
            id = "branch_problems",
            topicId = topicAiEdu.id,
            worldId = wEdu.id,
            stanceTitle = "AI will create new problems",
            description = "Over-reliance on automated answers risks weakening critical thinking and equity.",
            accentType = "caution",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 3,
            contributionsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val b3 = TopicBranch(
            id = "branch_support",
            topicId = topicAiEdu.id,
            worldId = wEdu.id,
            stanceTitle = "AI should support teachers",
            description = "Automating grading and prep frees educators for deeper human mentorship.",
            accentType = "support",
            parentBranchId = b1.id,
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 3,
            contributionsCount = 1,
            createdAt = now,
            updatedAt = now
        )
        val b4 = TopicBranch(
            id = "branch_preserve",
            topicId = topicAiEdu.id,
            worldId = wEdu.id,
            stanceTitle = "AI should not replace teachers",
            description = "Empathy, classroom community, and lived inspiration remain irreducibly human.",
            accentType = "preserve",
            parentBranchId = b1.id,
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 2,
            contributionsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val b5 = TopicBranch(
            id = "branch_oss_pro",
            topicId = topicFrontier.id,
            worldId = wTech.id,
            stanceTitle = "Open ecosystems accelerate safety",
            description = "Shared auditing uncovers flaws faster than closed teams.",
            accentType = "pro",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 2,
            contributionsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        val b6 = TopicBranch(
            id = "branch_oss_caution",
            topicId = topicFrontier.id,
            worldId = wTech.id,
            stanceTitle = "Gated releases prevent misuse",
            description = "Staged access allows safeguards to mature before broad release.",
            accentType = "caution",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            votesCount = 1,
            contributionsCount = 0,
            createdAt = now,
            updatedAt = now
        )
        branchesFlow.value = listOf(b1, b2, b3, b4, b5, b6)

        branchContribsFlow.value = listOf(
            BranchContribution(
                id = "contrib_1",
                branchId = b1.id,
                topicId = topicAiEdu.id,
                worldId = wEdu.id,
                authorId = guestId,
                authorUsername = cleanHandle,
                authorDisplayName = cleanName,
                content = "Adaptive practice lets learners revisit tricky fundamentals at their own pace without classroom pressure.",
                upvotesCount = 1,
                createdAt = now,
                updatedAt = now
            ),
            BranchContribution(
                id = "contrib_2",
                branchId = b3.id,
                topicId = topicAiEdu.id,
                worldId = wEdu.id,
                authorId = guestId,
                authorUsername = cleanHandle,
                authorDisplayName = cleanName,
                content = "Drafting rubrics and summarizing formative quizzes can save hours every week for small-group coaching.",
                upvotesCount = 1,
                createdAt = now,
                updatedAt = now
            )
        )

        val starterCircle = Circle(
            id = "circle_orbit_builders",
            name = "Orbit Builders",
            description = "Designers, developers, and curious thinkers sharing prototypes and fresh workflows.",
            category = "Creativity & Product",
            rules = listOf("Be constructive and kind", "Share work-in-progress openly"),
            creatorId = guestId,
            creatorUsername = cleanHandle,
            moderatorIds = listOf(guestId),
            membersCount = 1,
            createdAt = now,
            updatedAt = now
        )
        circlesFlow.value = listOf(starterCircle)
        circleMembersFlow.value = listOf(
            CircleMember(
                id = guestId,
                circleId = starterCircle.id,
                userId = guestId,
                username = cleanHandle,
                displayName = cleanName,
                role = "owner",
                status = "active",
                createdAt = now
            )
        )

        val starterLoop = OpenLoop(
            id = "loop_social_future",
            title = "Reimagining calm, chronological social spaces",
            prompt = "What makes an online community feel energizing instead of exhausting? Add your idea to the loop.",
            creatorId = guestId,
            creatorUsername = cleanHandle,
            creatorDisplayName = cleanName,
            contributorsCount = 1,
            contributionsCount = 1,
            followersCount = 1,
            createdAt = now,
            updatedAt = now
        )
        loopsFlow.value = listOf(starterLoop)
        followedLoopIdsFlow.value = setOf(starterLoop.id)
        loopContribsFlow.value = listOf(
            LoopContribution(
                id = "lcontrib_1",
                loopId = starterLoop.id,
                authorId = guestId,
                authorUsername = cleanHandle,
                authorDisplayName = cleanName,
                content = "Organizing complex debates into connected perspective branches keeps nuance visible without endless scrolling.",
                votesCount = 1,
                createdAt = now
            )
        )

        val welcomePost = Post(
            id = "post_guest_welcome",
            authorId = guestId,
            authorUsername = cleanHandle,
            authorDisplayName = cleanName,
            postType = "poll",
            text = "Just entered Orbit Guest Mode! Which World should we explore first? #Orbit #Worlds #AI",
            worldId = wTech.id,
            worldName = wTech.name,
            pollQuestion = "Which Orbit space are you most excited to build in?",
            pollOptions = listOf("Technology World", "Education World", "Open Loops", "Interest Circles"),
            pollVoteCounts = listOf(0L, 0L, 0L, 0L),
            createdAt = now,
            updatedAt = now
        )
        postsFlow.value = listOf(welcomePost)
        profileFlow.value = me.copy(postsCount = 1)
        otherProfilesFlow.value = listOf(profileFlow.value!!)

        notificationsFlow.value = listOf(
            OrbitNotification(
                id = "notif_guest_welcome",
                recipientId = guestId,
                actorId = guestId,
                actorUsername = cleanHandle,
                actorDisplayName = cleanName,
                type = "world",
                targetId = wEdu.id,
                message = "Welcome to Guest Mode! Your posts, Worlds, drafts, and notes are saved locally on this device.",
                read = false,
                createdAt = now
            )
        )
    }

    // ---- OrbitProfileSource ----
    override fun observeMyProfile(userId: String): Flow<PublicProfile?> = profileFlow
    override fun observeAllProfiles(): Flow<List<PublicProfile>> = otherProfilesFlow
    override fun observeMySettings(userId: String): Flow<UserSettings?> = settingsFlow
    override fun observeFollowing(userId: String): Flow<List<UserRelation>> = followingFlow
    override fun observeBlocks(userId: String): Flow<List<UserRelation>> = blocksFlow
    override fun observeMutes(userId: String): Flow<List<UserRelation>> = mutesFlow
    override fun observeBookmarks(userId: String): Flow<List<Bookmark>> = bookmarksFlow

    override suspend fun ensureInitialProfile(
        displayNameInput: String,
        usernameInput: String,
        bioInput: String?,
        interestsInput: List<String>,
    ): Result<Unit> = mutex.withLock {
        val cleanUsername = usernameInput.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        if (cleanUsername.length !in 3..30) return Result.failure(IllegalArgumentException("Username must be 3-30 lowercase characters."))
        val cleanDisplay = displayNameInput.trim().take(50)
        if (cleanDisplay.isEmpty()) return Result.failure(IllegalArgumentException("Display name is required."))
        val now = Timestamp.now()
        val p = (profileFlow.value ?: PublicProfile(id = guestId, userId = guestId, createdAt = now)).copy(
            displayName = cleanDisplay,
            username = cleanUsername,
            bio = bioInput?.trim()?.take(220),
            interests = interestsInput.take(10),
            updatedAt = now
        )
        profileFlow.value = p
        otherProfilesFlow.value = listOf(p)
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun updateProfile(
        currentProfile: PublicProfile,
        displayName: String,
        username: String,
        bio: String,
        location: String,
        website: String,
        interests: List<String>,
        avatarUrl: String?,
        showLikesPublicly: Boolean,
        privateAccount: Boolean,
    ): Result<Unit> = mutex.withLock {
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "")
        if (cleanUsername.length !in 3..30) return Result.failure(IllegalArgumentException("Username must be 3-30 lowercase characters."))
        val cleanDisplay = displayName.trim().take(50)
        if (cleanDisplay.isEmpty()) return Result.failure(IllegalArgumentException("Display name cannot be empty."))

        val updated = currentProfile.copy(
            displayName = cleanDisplay,
            username = cleanUsername,
            bio = bio.trim().take(220),
            location = location.trim().take(60),
            website = website.trim().take(120),
            interests = interests.map { it.trim() }.filter { it.isNotEmpty() }.take(10),
            avatarUrl = avatarUrl ?: currentProfile.avatarUrl,
            showLikesPublicly = showLikesPublicly,
            privateAccount = privateAccount,
            updatedAt = Timestamp.now()
        )
        profileFlow.value = updated
        otherProfilesFlow.value = listOf(updated)
        postsFlow.value = postsFlow.value.map {
            if (it.authorId == guestId) it.copy(
                authorDisplayName = updated.displayName,
                authorUsername = updated.username,
                authorAvatarUrl = updated.avatarUrl
            ) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun toggleFollow(
        myProfile: PublicProfile,
        targetProfile: PublicProfile,
        currentlyFollowing: Boolean,
    ): Result<Unit> = mutex.withLock {
        if (targetProfile.userId == guestId) return Result.success(Unit)
        followingFlow.value = if (currentlyFollowing) {
            followingFlow.value.filterNot { it.targetUserId == targetProfile.userId }
        } else {
            followingFlow.value + UserRelation(
                id = targetProfile.userId,
                targetUserId = targetProfile.userId,
                targetUsername = targetProfile.username,
                targetDisplayName = targetProfile.displayName,
                createdAt = Timestamp.now()
            )
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun toggleBlock(targetUser: PublicProfile, currentlyBlocked: Boolean): Result<Unit> = mutex.withLock {
        blocksFlow.value = if (currentlyBlocked) {
            blocksFlow.value.filterNot { it.targetUserId == targetUser.userId }
        } else {
            blocksFlow.value + UserRelation(
                id = targetUser.userId,
                targetUserId = targetUser.userId,
                targetUsername = targetUser.username,
                targetDisplayName = targetUser.displayName,
                createdAt = Timestamp.now()
            )
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun toggleMute(targetUser: PublicProfile, currentlyMuted: Boolean): Result<Unit> = mutex.withLock {
        mutesFlow.value = if (currentlyMuted) {
            mutesFlow.value.filterNot { it.targetUserId == targetUser.userId }
        } else {
            mutesFlow.value + UserRelation(
                id = targetUser.userId,
                targetUserId = targetUser.userId,
                targetUsername = targetUser.username,
                targetDisplayName = targetUser.displayName,
                createdAt = Timestamp.now()
            )
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun toggleBookmark(postId: String, currentlyBookmarked: Boolean): Result<Unit> = mutex.withLock {
        bookmarksFlow.value = if (currentlyBookmarked) {
            bookmarksFlow.value.filterNot { it.postId == postId }
        } else {
            listOf(Bookmark(id = postId, postId = postId, createdAt = Timestamp.now())) + bookmarksFlow.value
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun updateSettings(
        notifyMentions: Boolean,
        notifyFollows: Boolean,
        notifyLikesComments: Boolean,
        notifyWorldActivity: Boolean,
        themeMode: ThemeMode,
    ): Result<Unit> = mutex.withLock {
        val current = settingsFlow.value ?: UserSettings(id = guestId, userId = guestId)
        settingsFlow.value = current.copy(
            notifyMentions = notifyMentions,
            notifyFollows = notifyFollows,
            notifyLikesComments = notifyLikesComments,
            notifyWorldActivity = notifyWorldActivity,
            themeMode = themeMode.wireValue,
            updatedAt = Timestamp.now()
        )
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun setDeactivated(deactivated: Boolean): Result<Unit> = mutex.withLock {
        profileFlow.value = profileFlow.value?.copy(deactivated = deactivated, updatedAt = Timestamp.now())
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun deleteAccountData(username: String): Result<Unit> {
        clearAllLocalGuestData()
        return Result.success(Unit)
    }

    // ---- OrbitFeedSource ----
    override fun observePublicPosts(): Flow<List<Post>> = postsFlow
    override fun observePostComments(postId: String): Flow<List<Comment>> =
        commentsFlow.map { list -> list.filter { it.postId == postId } }

    override suspend fun hasUserLikedPost(postId: String): Boolean = postId in likedPostIdsFlow.value
    override suspend fun getUserPollVote(postId: String): Int? = pollVotesFlow.value[postId]

    override suspend fun createPost(
        author: PublicProfile,
        postType: String,
        text: String,
        mediaUrl: String?,
        worldId: String?,
        worldName: String?,
        circleId: String?,
        circleName: String?,
        pollQuestion: String?,
        pollOptions: List<String>,
    ): Result<Unit> = mutex.withLock {
        val cleanText = text.trim().take(1000)
        if (cleanText.isEmpty() && mediaUrl.isNullOrBlank() && pollQuestion.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Post cannot be empty."))
        }
        val cleanPollOptions = pollOptions.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
        if (postType == "poll" && (pollQuestion.isNullOrBlank() || cleanPollOptions.size < 2)) {
            return Result.failure(IllegalArgumentException("Polls require a question and at least 2 options."))
        }
        val now = Timestamp.now()
        val newPost = Post(
            id = newId("post"),
            authorId = guestId,
            authorUsername = author.username,
            authorDisplayName = author.displayName,
            authorAvatarUrl = author.avatarUrl,
            postType = postType,
            text = cleanText,
            mediaUrl = mediaUrl?.take(500),
            worldId = worldId,
            worldName = worldName,
            circleId = circleId,
            circleName = circleName,
            visibility = "public",
            pollQuestion = pollQuestion?.trim()?.take(200),
            pollOptions = cleanPollOptions,
            pollVoteCounts = List(cleanPollOptions.size) { 0L },
            createdAt = now,
            updatedAt = now
        )
        postsFlow.value = listOf(newPost) + postsFlow.value
        profileFlow.value = profileFlow.value?.let { it.copy(postsCount = it.postsCount + 1) }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun editPost(postId: String, newText: String): Result<Unit> = mutex.withLock {
        val clean = newText.trim().take(1000)
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Post text cannot be empty."))
        postsFlow.value = postsFlow.value.map {
            if (it.id == postId) it.copy(text = clean, updatedAt = Timestamp.now()) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun toggleLike(actor: PublicProfile, post: Post): Result<Boolean> = mutex.withLock {
        val currentlyLiked = post.id in likedPostIdsFlow.value
        likedPostIdsFlow.value = if (currentlyLiked) likedPostIdsFlow.value - post.id else likedPostIdsFlow.value + post.id
        val delta = if (currentlyLiked) -1L else 1L
        postsFlow.value = postsFlow.value.map {
            if (it.id == post.id) it.copy(likesCount = (it.likesCount + delta).coerceAtLeast(0L)) else it
        }
        saveToDiskLocked()
        Result.success(!currentlyLiked)
    }

    override suspend fun addComment(
        actor: PublicProfile,
        post: Post,
        text: String,
        parentCommentId: String?,
    ): Result<Unit> = mutex.withLock {
        val clean = text.trim().take(500)
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty."))
        val now = Timestamp.now()
        val comment = Comment(
            id = newId("cmt"),
            postId = post.id,
            authorId = guestId,
            authorUsername = actor.username,
            authorDisplayName = actor.displayName,
            parentCommentId = parentCommentId,
            text = clean,
            createdAt = now,
            updatedAt = now
        )
        commentsFlow.value = commentsFlow.value + comment
        postsFlow.value = postsFlow.value.map {
            if (it.id == post.id) it.copy(commentsCount = it.commentsCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun voteOnPoll(post: Post, optionIndex: Int): Result<Unit> = mutex.withLock {
        if (optionIndex !in post.pollOptions.indices) return Result.failure(IllegalArgumentException("Invalid poll option."))
        if (pollVotesFlow.value.containsKey(post.id)) return Result.failure(IllegalStateException("You have already voted on this poll."))
        pollVotesFlow.value = pollVotesFlow.value + (post.id to optionIndex)
        postsFlow.value = postsFlow.value.map { p ->
            if (p.id == post.id) {
                val counts = if (p.pollVoteCounts.size == p.pollOptions.size) p.pollVoteCounts.toMutableList()
                else MutableList(p.pollOptions.size) { 0L }
                counts[optionIndex] = counts[optionIndex] + 1L
                p.copy(pollVoteCounts = counts)
            } else p
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun incrementShare(postId: String): Result<Unit> = mutex.withLock {
        postsFlow.value = postsFlow.value.map {
            if (it.id == postId) it.copy(sharesCount = it.sharesCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun deletePost(postId: String): Result<Unit> = mutex.withLock {
        postsFlow.value = postsFlow.value.filterNot { it.id == postId }
        bookmarksFlow.value = bookmarksFlow.value.filterNot { it.postId == postId }
        saveToDiskLocked()
        Result.success(Unit)
    }

    // ---- OrbitWorldSource ----
    override fun observeWorlds(): Flow<List<World>> = worldsFlow
    override fun observeTopics(): Flow<List<WorldTopic>> = topicsFlow
    override fun observeBranches(): Flow<List<TopicBranch>> = branchesFlow
    override fun observeContributions(): Flow<List<BranchContribution>> = branchContribsFlow
    override suspend fun isFollowingWorld(worldId: String): Boolean = worldId in followedWorldIdsFlow.value

    override suspend fun toggleFollowWorld(world: World): Result<Boolean> = mutex.withLock {
        val joined = world.id !in followedWorldIdsFlow.value
        followedWorldIdsFlow.value = if (joined) followedWorldIdsFlow.value + world.id else followedWorldIdsFlow.value - world.id
        val delta = if (joined) 1L else -1L
        worldsFlow.value = worldsFlow.value.map {
            if (it.id == world.id) it.copy(membersCount = (it.membersCount + delta).coerceAtLeast(0L)) else it
        }
        saveToDiskLocked()
        Result.success(joined)
    }

    override suspend fun createWorld(name: String, description: String, category: String): Result<String> = mutex.withLock {
        val cleanName = name.trim().take(60)
        val cleanDesc = description.trim().take(300)
        if (cleanName.length < 2 || cleanDesc.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter a valid World name and description."))
        }
        val now = Timestamp.now()
        val world = World(
            id = newId("world"),
            name = cleanName,
            description = cleanDesc,
            category = category.trim().ifEmpty { "General" }.take(40),
            coverKey = "tech_banner",
            creatorId = guestId,
            membersCount = 1L,
            topicsCount = 0L,
            createdAt = now,
            updatedAt = now
        )
        worldsFlow.value = listOf(world) + worldsFlow.value
        followedWorldIdsFlow.value = followedWorldIdsFlow.value + world.id
        saveToDiskLocked()
        Result.success(world.id)
    }

    override suspend fun createTopicWithInitialBranches(
        world: World,
        author: PublicProfile,
        title: String,
        summary: String,
        initialBranches: List<Pair<String, String>>,
    ): Result<String> = mutex.withLock {
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.length < 3) return Result.failure(IllegalArgumentException("Topic title must be at least 3 characters."))
        val now = Timestamp.now()
        val cleanBranches = initialBranches.filter { it.first.isNotBlank() }
        val topic = WorldTopic(
            id = newId("topic"),
            worldId = world.id,
            worldName = world.name,
            title = cleanTitle,
            summary = summary.trim().take(400),
            creatorId = guestId,
            creatorUsername = author.username,
            branchesCount = cleanBranches.size.toLong(),
            contributionsCount = 0L,
            createdAt = now,
            updatedAt = now
        )
        topicsFlow.value = listOf(topic) + topicsFlow.value
        worldsFlow.value = worldsFlow.value.map {
            if (it.id == world.id) it.copy(topicsCount = it.topicsCount + 1) else it
        }
        val newBranches = cleanBranches.map { (stance, accent) ->
            TopicBranch(
                id = newId("branch"),
                topicId = topic.id,
                worldId = world.id,
                stanceTitle = stance.trim().take(120),
                description = "Explore and build arguments for this perspective.",
                accentType = accent,
                creatorId = guestId,
                creatorUsername = author.username,
                createdAt = now,
                updatedAt = now
            )
        }
        branchesFlow.value = branchesFlow.value + newBranches
        saveToDiskLocked()
        Result.success(topic.id)
    }

    override suspend fun createBranch(
        topic: WorldTopic,
        author: PublicProfile,
        stanceTitle: String,
        description: String,
        accentType: String,
        parentBranchId: String?,
    ): Result<Unit> = mutex.withLock {
        val cleanStance = stanceTitle.trim().take(120)
        if (cleanStance.length < 2) return Result.failure(IllegalArgumentException("Perspective title must be at least 2 characters."))
        val now = Timestamp.now()
        val branch = TopicBranch(
            id = newId("branch"),
            topicId = topic.id,
            worldId = topic.worldId,
            stanceTitle = cleanStance,
            description = description.trim().take(300),
            accentType = accentType,
            parentBranchId = parentBranchId,
            creatorId = guestId,
            creatorUsername = author.username,
            createdAt = now,
            updatedAt = now
        )
        branchesFlow.value = branchesFlow.value + branch
        topicsFlow.value = topicsFlow.value.map {
            if (it.id == topic.id) it.copy(branchesCount = it.branchesCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun addBranchContribution(
        branch: TopicBranch,
        author: PublicProfile,
        content: String,
    ): Result<Unit> = mutex.withLock {
        val clean = content.trim().take(600)
        if (clean.length < 2) return Result.failure(IllegalArgumentException("Argument must be at least 2 characters."))
        val now = Timestamp.now()
        val contrib = BranchContribution(
            id = newId("bcontrib"),
            branchId = branch.id,
            topicId = branch.topicId,
            worldId = branch.worldId,
            authorId = guestId,
            authorUsername = author.username,
            authorDisplayName = author.displayName,
            content = clean,
            upvotesCount = 0L,
            createdAt = now,
            updatedAt = now
        )
        branchContribsFlow.value = listOf(contrib) + branchContribsFlow.value
        branchesFlow.value = branchesFlow.value.map {
            if (it.id == branch.id) it.copy(contributionsCount = it.contributionsCount + 1) else it
        }
        topicsFlow.value = topicsFlow.value.map {
            if (it.id == branch.topicId) it.copy(contributionsCount = it.contributionsCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun upvoteBranch(branchId: String): Result<Unit> = mutex.withLock {
        branchesFlow.value = branchesFlow.value.map {
            if (it.id == branchId) it.copy(votesCount = it.votesCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun upvoteContribution(contributionId: String): Result<Unit> = mutex.withLock {
        branchContribsFlow.value = branchContribsFlow.value.map {
            if (it.id == contributionId) it.copy(upvotesCount = it.upvotesCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun bootstrapStarterWorlds(author: PublicProfile): Result<Unit> = mutex.withLock {
        if (worldsFlow.value.isEmpty()) {
            seedDefaultWorkspaceLocked(author.displayName, author.username)
            saveToDiskLocked()
        }
        Result.success(Unit)
    }

    // ---- OrbitCommunitySource ----
    override fun observeCircles(): Flow<List<Circle>> = circlesFlow
    override fun observeCircleMembers(circleId: String): Flow<List<CircleMember>> =
        circleMembersFlow.map { list -> list.filter { it.circleId == circleId } }

    override fun observeOpenLoops(): Flow<List<OpenLoop>> = loopsFlow
    override fun observeLoopContributions(loopId: String): Flow<List<LoopContribution>> =
        loopContribsFlow.map { list -> list.filter { it.loopId == loopId } }

    override suspend fun createCircle(
        creator: PublicProfile,
        name: String,
        description: String,
        category: String,
        rules: List<String>,
        privateCircle: Boolean,
    ): Result<String> = mutex.withLock {
        val cleanName = name.trim().take(60)
        val cleanDesc = description.trim().take(300)
        if (cleanName.length < 2 || cleanDesc.length < 2) {
            return Result.failure(IllegalArgumentException("Circle name and description are required."))
        }
        val now = Timestamp.now()
        val circle = Circle(
            id = newId("circle"),
            name = cleanName,
            description = cleanDesc,
            category = category.trim().ifEmpty { "Community" }.take(40),
            rules = rules.map { it.trim() }.filter { it.isNotEmpty() }.take(10),
            creatorId = guestId,
            creatorUsername = creator.username,
            moderatorIds = listOf(guestId),
            privateCircle = privateCircle,
            membersCount = 1L,
            createdAt = now,
            updatedAt = now
        )
        circlesFlow.value = listOf(circle) + circlesFlow.value
        circleMembersFlow.value = circleMembersFlow.value + CircleMember(
            id = "${circle.id}_$guestId",
            circleId = circle.id,
            userId = guestId,
            username = creator.username,
            displayName = creator.displayName,
            role = "owner",
            status = "active",
            createdAt = now
        )
        saveToDiskLocked()
        Result.success(circle.id)
    }

    override suspend fun toggleJoinCircle(circle: Circle, user: PublicProfile, isMember: Boolean): Result<Boolean> = mutex.withLock {
        if (isMember) {
            circleMembersFlow.value = circleMembersFlow.value.filterNot { it.circleId == circle.id && it.userId == guestId }
            circlesFlow.value = circlesFlow.value.map {
                if (it.id == circle.id) it.copy(membersCount = (it.membersCount - 1).coerceAtLeast(0L)) else it
            }
        } else {
            circleMembersFlow.value = circleMembersFlow.value + CircleMember(
                id = "${circle.id}_$guestId",
                circleId = circle.id,
                userId = guestId,
                username = user.username,
                displayName = user.displayName,
                role = "member",
                status = "active",
                createdAt = Timestamp.now()
            )
            circlesFlow.value = circlesFlow.value.map {
                if (it.id == circle.id) it.copy(membersCount = it.membersCount + 1) else it
            }
        }
        saveToDiskLocked()
        Result.success(!isMember)
    }

    override suspend fun updateCircleMemberRole(circleId: String, targetUserId: String, newRole: String): Result<Unit> = mutex.withLock {
        circleMembersFlow.value = circleMembersFlow.value.map {
            if (it.circleId == circleId && it.userId == targetUserId) it.copy(role = newRole) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun removeCircleMember(circle: Circle, targetUserId: String): Result<Unit> = mutex.withLock {
        circleMembersFlow.value = circleMembersFlow.value.filterNot { it.circleId == circle.id && it.userId == targetUserId }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun createOpenLoop(
        creator: PublicProfile,
        title: String,
        prompt: String,
        invitedUsernames: List<String>,
    ): Result<String> = mutex.withLock {
        val cleanTitle = title.trim().take(120)
        val cleanPrompt = prompt.trim().take(600)
        if (cleanTitle.length < 3 || cleanPrompt.length < 3) {
            return Result.failure(IllegalArgumentException("Loop title and prompt must be at least 3 characters."))
        }
        val now = Timestamp.now()
        val loop = OpenLoop(
            id = newId("loop"),
            title = cleanTitle,
            prompt = cleanPrompt,
            creatorId = guestId,
            creatorUsername = creator.username,
            creatorDisplayName = creator.displayName,
            invitedUsernames = invitedUsernames.map { it.trim().removePrefix("@").lowercase() }.filter { it.isNotEmpty() }.take(20),
            contributorsCount = 1L,
            contributionsCount = 0L,
            followersCount = 1L,
            createdAt = now,
            updatedAt = now
        )
        loopsFlow.value = listOf(loop) + loopsFlow.value
        followedLoopIdsFlow.value = followedLoopIdsFlow.value + loop.id
        saveToDiskLocked()
        Result.success(loop.id)
    }

    override suspend fun addLoopContribution(
        loop: OpenLoop,
        author: PublicProfile,
        content: String,
        mediaUrl: String?,
        isNewContributor: Boolean,
    ): Result<Unit> = mutex.withLock {
        val clean = content.trim().take(600)
        if (clean.length < 2) return Result.failure(IllegalArgumentException("Contribution must be at least 2 characters."))
        val contrib = LoopContribution(
            id = newId("lcontrib"),
            loopId = loop.id,
            authorId = guestId,
            authorUsername = author.username,
            authorDisplayName = author.displayName,
            content = clean,
            mediaUrl = mediaUrl,
            votesCount = 0L,
            createdAt = Timestamp.now()
        )
        loopContribsFlow.value = loopContribsFlow.value + contrib
        loopsFlow.value = loopsFlow.value.map {
            if (it.id == loop.id) it.copy(
                contributionsCount = it.contributionsCount + 1,
                contributorsCount = it.contributorsCount + if (isNewContributor) 1L else 0L
            ) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun voteLoopContribution(loopId: String, contributionId: String): Result<Unit> = mutex.withLock {
        loopContribsFlow.value = loopContribsFlow.value.map {
            if (it.loopId == loopId && it.id == contributionId) it.copy(votesCount = it.votesCount + 1) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun isFollowingLoop(loopId: String): Boolean = loopId in followedLoopIdsFlow.value

    override suspend fun toggleFollowLoop(loop: OpenLoop): Result<Boolean> = mutex.withLock {
        val joined = loop.id !in followedLoopIdsFlow.value
        followedLoopIdsFlow.value = if (joined) followedLoopIdsFlow.value + loop.id else followedLoopIdsFlow.value - loop.id
        val delta = if (joined) 1L else -1L
        loopsFlow.value = loopsFlow.value.map {
            if (it.id == loop.id) it.copy(followersCount = (it.followersCount + delta).coerceAtLeast(0L)) else it
        }
        saveToDiskLocked()
        Result.success(joined)
    }

    // ---- OrbitSafetySource ----
    override fun observeNotifications(userId: String): Flow<List<OrbitNotification>> = notificationsFlow

    override suspend fun markNotificationRead(userId: String, notificationId: String): Result<Unit> = mutex.withLock {
        notificationsFlow.value = notificationsFlow.value.map {
            if (it.id == notificationId) it.copy(read = true) else it
        }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun markAllNotificationsRead(userId: String, unreadIds: List<String>): Result<Unit> = mutex.withLock {
        notificationsFlow.value = notificationsFlow.value.map { it.copy(read = true) }
        saveToDiskLocked()
        Result.success(Unit)
    }

    override suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String?,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun checkIsAdmin(): Boolean = false
    override fun observeAdminReports(): Flow<List<SafetyReport>> = MutableStateFlow(emptyList())
    override suspend fun resolveReport(report: SafetyReport, newStatus: String, removeTargetContent: Boolean): Result<Unit> = Result.success(Unit)

    // ---- Disk JSON Serialization ----
    private fun ts(ms: Long): Timestamp = Timestamp(Date(ms))
    private fun Timestamp?.ms(): Long = this?.toDate()?.time ?: System.currentTimeMillis()

    private suspend fun saveToDiskLocked() = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject().apply {
                profileFlow.value?.let { p ->
                    put("profile", JSONObject().apply {
                        put("userId", p.userId)
                        put("username", p.username)
                        put("displayName", p.displayName)
                        put("bio", p.bio ?: "")
                        put("location", p.location ?: "")
                        put("website", p.website ?: "")
                        put("interests", JSONArray(p.interests))
                        put("avatarUrl", p.avatarUrl ?: "")
                        put("followersCount", p.followersCount)
                        put("followingCount", p.followingCount)
                        put("postsCount", p.postsCount)
                        put("showLikesPublicly", p.showLikesPublicly)
                        put("privateAccount", p.privateAccount)
                        put("deactivated", p.deactivated)
                        put("createdAtMs", p.createdAt.ms())
                    })
                }
                put("likedPostIds", JSONArray(likedPostIdsFlow.value.toList()))
                put("followedWorldIds", JSONArray(followedWorldIdsFlow.value.toList()))
                put("followedLoopIds", JSONArray(followedLoopIdsFlow.value.toList()))
                put("pollVotes", JSONObject().apply {
                    pollVotesFlow.value.forEach { (k, v) -> put(k, v) }
                })
                put("bookmarks", JSONArray().apply {
                    bookmarksFlow.value.forEach { b ->
                        put(JSONObject().apply {
                            put("postId", b.postId)
                            put("createdAtMs", b.createdAt.ms())
                        })
                    }
                })
                put("posts", JSONArray().apply {
                    postsFlow.value.forEach { p ->
                        put(JSONObject().apply {
                            put("id", p.id)
                            put("authorId", p.authorId)
                            put("authorUsername", p.authorUsername)
                            put("authorDisplayName", p.authorDisplayName)
                            put("authorAvatarUrl", p.authorAvatarUrl ?: "")
                            put("postType", p.postType)
                            put("text", p.text)
                            put("mediaUrl", p.mediaUrl ?: "")
                            put("worldId", p.worldId ?: "")
                            put("worldName", p.worldName ?: "")
                            put("circleId", p.circleId ?: "")
                            put("circleName", p.circleName ?: "")
                            put("likesCount", p.likesCount)
                            put("commentsCount", p.commentsCount)
                            put("sharesCount", p.sharesCount)
                            put("pollQuestion", p.pollQuestion ?: "")
                            put("pollOptions", JSONArray(p.pollOptions))
                            put("pollVoteCounts", JSONArray(p.pollVoteCounts))
                            put("createdAtMs", p.createdAt.ms())
                        })
                    }
                })
                put("comments", JSONArray().apply {
                    commentsFlow.value.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("postId", c.postId)
                            put("authorId", c.authorId)
                            put("authorUsername", c.authorUsername)
                            put("authorDisplayName", c.authorDisplayName)
                            put("parentCommentId", c.parentCommentId ?: "")
                            put("text", c.text)
                            put("createdAtMs", c.createdAt.ms())
                        })
                    }
                })
                put("worlds", JSONArray().apply {
                    worldsFlow.value.forEach { w ->
                        put(JSONObject().apply {
                            put("id", w.id)
                            put("name", w.name)
                            put("description", w.description)
                            put("category", w.category)
                            put("creatorId", w.creatorId)
                            put("membersCount", w.membersCount)
                            put("topicsCount", w.topicsCount)
                            put("createdAtMs", w.createdAt.ms())
                        })
                    }
                })
                put("topics", JSONArray().apply {
                    topicsFlow.value.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("worldId", t.worldId)
                            put("worldName", t.worldName)
                            put("title", t.title)
                            put("summary", t.summary)
                            put("creatorId", t.creatorId)
                            put("creatorUsername", t.creatorUsername)
                            put("branchesCount", t.branchesCount)
                            put("contributionsCount", t.contributionsCount)
                            put("createdAtMs", t.createdAt.ms())
                        })
                    }
                })
                put("branches", JSONArray().apply {
                    branchesFlow.value.forEach { b ->
                        put(JSONObject().apply {
                            put("id", b.id)
                            put("topicId", b.topicId)
                            put("worldId", b.worldId)
                            put("stanceTitle", b.stanceTitle)
                            put("description", b.description)
                            put("accentType", b.accentType)
                            put("parentBranchId", b.parentBranchId ?: "")
                            put("creatorId", b.creatorId)
                            put("creatorUsername", b.creatorUsername)
                            put("votesCount", b.votesCount)
                            put("contributionsCount", b.contributionsCount)
                            put("createdAtMs", b.createdAt.ms())
                        })
                    }
                })
                put("branchContribs", JSONArray().apply {
                    branchContribsFlow.value.forEach { bc ->
                        put(JSONObject().apply {
                            put("id", bc.id)
                            put("branchId", bc.branchId)
                            put("topicId", bc.topicId)
                            put("worldId", bc.worldId)
                            put("authorId", bc.authorId)
                            put("authorUsername", bc.authorUsername)
                            put("authorDisplayName", bc.authorDisplayName)
                            put("content", bc.content)
                            put("upvotesCount", bc.upvotesCount)
                            put("createdAtMs", bc.createdAt.ms())
                        })
                    }
                })
                put("circles", JSONArray().apply {
                    circlesFlow.value.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("name", c.name)
                            put("description", c.description)
                            put("category", c.category)
                            put("rules", JSONArray(c.rules))
                            put("creatorId", c.creatorId)
                            put("creatorUsername", c.creatorUsername)
                            put("privateCircle", c.privateCircle)
                            put("membersCount", c.membersCount)
                            put("createdAtMs", c.createdAt.ms())
                        })
                    }
                })
                put("circleMembers", JSONArray().apply {
                    circleMembersFlow.value.forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("circleId", m.circleId)
                            put("userId", m.userId)
                            put("username", m.username)
                            put("displayName", m.displayName)
                            put("role", m.role)
                            put("createdAtMs", m.createdAt.ms())
                        })
                    }
                })
                put("loops", JSONArray().apply {
                    loopsFlow.value.forEach { l ->
                        put(JSONObject().apply {
                            put("id", l.id)
                            put("title", l.title)
                            put("prompt", l.prompt)
                            put("creatorId", l.creatorId)
                            put("creatorUsername", l.creatorUsername)
                            put("creatorDisplayName", l.creatorDisplayName)
                            put("invitedUsernames", JSONArray(l.invitedUsernames))
                            put("contributorsCount", l.contributorsCount)
                            put("contributionsCount", l.contributionsCount)
                            put("followersCount", l.followersCount)
                            put("createdAtMs", l.createdAt.ms())
                        })
                    }
                })
                put("loopContribs", JSONArray().apply {
                    loopContribsFlow.value.forEach { lc ->
                        put(JSONObject().apply {
                            put("id", lc.id)
                            put("loopId", lc.loopId)
                            put("authorId", lc.authorId)
                            put("authorUsername", lc.authorUsername)
                            put("authorDisplayName", lc.authorDisplayName)
                            put("content", lc.content)
                            put("mediaUrl", lc.mediaUrl ?: "")
                            put("votesCount", lc.votesCount)
                            put("createdAtMs", lc.createdAt.ms())
                        })
                    }
                })
                put("notifications", JSONArray().apply {
                    notificationsFlow.value.forEach { n ->
                        put(JSONObject().apply {
                            put("id", n.id)
                            put("recipientId", n.recipientId)
                            put("actorId", n.actorId)
                            put("actorUsername", n.actorUsername)
                            put("actorDisplayName", n.actorDisplayName)
                            put("type", n.type)
                            put("targetId", n.targetId)
                            put("message", n.message)
                            put("read", n.read)
                            put("createdAtMs", n.createdAt.ms())
                        })
                    }
                })
            }
            file.writeText(root.toString())
        }
    }

    private fun loadFromDiskLocked(): Boolean {
        return runCatching {
            val root = JSONObject(file.readText())
            val pObj = root.optJSONObject("profile") ?: return false
            val loadedProfile = PublicProfile(
                id = pObj.optString("userId", guestId),
                userId = pObj.optString("userId", guestId),
                username = pObj.optString("username", "orbit_guest"),
                displayName = pObj.optString("displayName", "Orbit Guest"),
                bio = pObj.optString("bio").takeIf { it.isNotBlank() },
                location = pObj.optString("location").takeIf { it.isNotBlank() },
                website = pObj.optString("website").takeIf { it.isNotBlank() },
                interests = pObj.optJSONArray("interests").toStringList(),
                avatarUrl = pObj.optString("avatarUrl").takeIf { it.isNotBlank() },
                followersCount = pObj.optLong("followersCount"),
                followingCount = pObj.optLong("followingCount"),
                postsCount = pObj.optLong("postsCount"),
                showLikesPublicly = pObj.optBoolean("showLikesPublicly"),
                privateAccount = pObj.optBoolean("privateAccount"),
                deactivated = pObj.optBoolean("deactivated"),
                createdAt = ts(pObj.optLong("createdAtMs", System.currentTimeMillis())),
                updatedAt = Timestamp.now()
            )
            profileFlow.value = loadedProfile
            otherProfilesFlow.value = listOf(loadedProfile)
            settingsFlow.value = UserSettings(id = guestId, userId = guestId, createdAt = loadedProfile.createdAt)
            likedPostIdsFlow.value = root.optJSONArray("likedPostIds").toStringList().toSet()
            followedWorldIdsFlow.value = root.optJSONArray("followedWorldIds").toStringList().toSet()
            followedLoopIdsFlow.value = root.optJSONArray("followedLoopIds").toStringList().toSet()

            val pvObj = root.optJSONObject("pollVotes")
            pollVotesFlow.value = buildMap {
                if (pvObj != null) {
                    pvObj.keys().forEach { k -> put(k, pvObj.optInt(k)) }
                }
            }
            bookmarksFlow.value = root.optJSONArray("bookmarks").mapObjects { o ->
                Bookmark(id = o.optString("postId"), postId = o.optString("postId"), createdAt = ts(o.optLong("createdAtMs")))
            }
            postsFlow.value = root.optJSONArray("posts").mapObjects { o ->
                Post(
                    id = o.optString("id"),
                    authorId = o.optString("authorId"),
                    authorUsername = o.optString("authorUsername"),
                    authorDisplayName = o.optString("authorDisplayName"),
                    authorAvatarUrl = o.optString("authorAvatarUrl").takeIf { it.isNotBlank() },
                    postType = o.optString("postType", "text"),
                    text = o.optString("text"),
                    mediaUrl = o.optString("mediaUrl").takeIf { it.isNotBlank() },
                    worldId = o.optString("worldId").takeIf { it.isNotBlank() },
                    worldName = o.optString("worldName").takeIf { it.isNotBlank() },
                    circleId = o.optString("circleId").takeIf { it.isNotBlank() },
                    circleName = o.optString("circleName").takeIf { it.isNotBlank() },
                    likesCount = o.optLong("likesCount"),
                    commentsCount = o.optLong("commentsCount"),
                    sharesCount = o.optLong("sharesCount"),
                    pollQuestion = o.optString("pollQuestion").takeIf { it.isNotBlank() },
                    pollOptions = o.optJSONArray("pollOptions").toStringList(),
                    pollVoteCounts = o.optJSONArray("pollVoteCounts").toLongList(),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            commentsFlow.value = root.optJSONArray("comments").mapObjects { o ->
                Comment(
                    id = o.optString("id"),
                    postId = o.optString("postId"),
                    authorId = o.optString("authorId"),
                    authorUsername = o.optString("authorUsername"),
                    authorDisplayName = o.optString("authorDisplayName"),
                    parentCommentId = o.optString("parentCommentId").takeIf { it.isNotBlank() },
                    text = o.optString("text"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            worldsFlow.value = root.optJSONArray("worlds").mapObjects { o ->
                World(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    description = o.optString("description"),
                    category = o.optString("category"),
                    creatorId = o.optString("creatorId"),
                    membersCount = o.optLong("membersCount"),
                    topicsCount = o.optLong("topicsCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            topicsFlow.value = root.optJSONArray("topics").mapObjects { o ->
                WorldTopic(
                    id = o.optString("id"),
                    worldId = o.optString("worldId"),
                    worldName = o.optString("worldName"),
                    title = o.optString("title"),
                    summary = o.optString("summary"),
                    creatorId = o.optString("creatorId"),
                    creatorUsername = o.optString("creatorUsername"),
                    branchesCount = o.optLong("branchesCount"),
                    contributionsCount = o.optLong("contributionsCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            branchesFlow.value = root.optJSONArray("branches").mapObjects { o ->
                TopicBranch(
                    id = o.optString("id"),
                    topicId = o.optString("topicId"),
                    worldId = o.optString("worldId"),
                    stanceTitle = o.optString("stanceTitle"),
                    description = o.optString("description"),
                    accentType = o.optString("accentType", "pro"),
                    parentBranchId = o.optString("parentBranchId").takeIf { it.isNotBlank() },
                    creatorId = o.optString("creatorId"),
                    creatorUsername = o.optString("creatorUsername"),
                    votesCount = o.optLong("votesCount"),
                    contributionsCount = o.optLong("contributionsCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            branchContribsFlow.value = root.optJSONArray("branchContribs").mapObjects { o ->
                BranchContribution(
                    id = o.optString("id"),
                    branchId = o.optString("branchId"),
                    topicId = o.optString("topicId"),
                    worldId = o.optString("worldId"),
                    authorId = o.optString("authorId"),
                    authorUsername = o.optString("authorUsername"),
                    authorDisplayName = o.optString("authorDisplayName"),
                    content = o.optString("content"),
                    upvotesCount = o.optLong("upvotesCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            circlesFlow.value = root.optJSONArray("circles").mapObjects { o ->
                Circle(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    description = o.optString("description"),
                    category = o.optString("category"),
                    rules = o.optJSONArray("rules").toStringList(),
                    creatorId = o.optString("creatorId"),
                    creatorUsername = o.optString("creatorUsername"),
                    moderatorIds = listOf(o.optString("creatorId")),
                    privateCircle = o.optBoolean("privateCircle"),
                    membersCount = o.optLong("membersCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            circleMembersFlow.value = root.optJSONArray("circleMembers").mapObjects { o ->
                CircleMember(
                    id = o.optString("id"),
                    circleId = o.optString("circleId"),
                    userId = o.optString("userId"),
                    username = o.optString("username"),
                    displayName = o.optString("displayName"),
                    role = o.optString("role", "member"),
                    createdAt = ts(o.optLong("createdAtMs"))
                )
            }
            loopsFlow.value = root.optJSONArray("loops").mapObjects { o ->
                OpenLoop(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    prompt = o.optString("prompt"),
                    creatorId = o.optString("creatorId"),
                    creatorUsername = o.optString("creatorUsername"),
                    creatorDisplayName = o.optString("creatorDisplayName"),
                    invitedUsernames = o.optJSONArray("invitedUsernames").toStringList(),
                    contributorsCount = o.optLong("contributorsCount"),
                    contributionsCount = o.optLong("contributionsCount"),
                    followersCount = o.optLong("followersCount"),
                    createdAt = ts(o.optLong("createdAtMs")),
                    updatedAt = ts(o.optLong("createdAtMs"))
                )
            }
            loopContribsFlow.value = root.optJSONArray("loopContribs").mapObjects { o ->
                LoopContribution(
                    id = o.optString("id"),
                    loopId = o.optString("loopId"),
                    authorId = o.optString("authorId"),
                    authorUsername = o.optString("authorUsername"),
                    authorDisplayName = o.optString("authorDisplayName"),
                    content = o.optString("content"),
                    mediaUrl = o.optString("mediaUrl").takeIf { it.isNotBlank() },
                    votesCount = o.optLong("votesCount"),
                    createdAt = ts(o.optLong("createdAtMs"))
                )
            }
            notificationsFlow.value = root.optJSONArray("notifications").mapObjects { o ->
                OrbitNotification(
                    id = o.optString("id"),
                    recipientId = o.optString("recipientId"),
                    actorId = o.optString("actorId"),
                    actorUsername = o.optString("actorUsername"),
                    actorDisplayName = o.optString("actorDisplayName"),
                    type = o.optString("type", "world"),
                    targetId = o.optString("targetId"),
                    message = o.optString("message"),
                    read = o.optBoolean("read"),
                    createdAt = ts(o.optLong("createdAtMs"))
                )
            }
            true
        }.getOrDefault(false)
    }

    private fun JSONArray?.toStringList(): List<String> = buildList {
        if (this@toStringList == null) return@buildList
        for (i in 0 until length()) add(optString(i))
    }

    private fun JSONArray?.toLongList(): List<Long> = buildList {
        if (this@toLongList == null) return@buildList
        for (i in 0 until length()) add(optLong(i))
    }

    private inline fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> = buildList {
        if (this@mapObjects == null) return@buildList
        for (i in 0 until length()) {
            optJSONObject(i)?.let { add(transform(it)) }
        }
    }
}
