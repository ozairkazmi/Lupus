package com.example.data.repository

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
import kotlinx.coroutines.flow.Flow

data class GuestSessionInfo(
    val active: Boolean = false,
    val userId: String = "guest_local",
    val displayName: String = "Orbit Guest",
    val username: String = "orbit_guest",
)

data class PostDraft(
    val id: String,
    val postType: String,
    val text: String,
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis(),
)

data class OrbitNote(
    val id: String,
    val title: String,
    val content: String,
    val tag: String = "Idea",
    val pinned: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

interface OrbitProfileSource {
    fun observeMyProfile(userId: String): Flow<PublicProfile?>
    fun observeAllProfiles(): Flow<List<PublicProfile>>
    fun observeMySettings(userId: String): Flow<UserSettings?>
    fun observeFollowing(userId: String): Flow<List<UserRelation>>
    fun observeBlocks(userId: String): Flow<List<UserRelation>>
    fun observeMutes(userId: String): Flow<List<UserRelation>>
    fun observeBookmarks(userId: String): Flow<List<Bookmark>>

    suspend fun ensureInitialProfile(
        displayNameInput: String,
        usernameInput: String,
        bioInput: String?,
        interestsInput: List<String>,
    ): Result<Unit>

    suspend fun updateProfile(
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
    ): Result<Unit>

    suspend fun toggleFollow(
        myProfile: PublicProfile,
        targetProfile: PublicProfile,
        currentlyFollowing: Boolean,
    ): Result<Unit>

    suspend fun toggleBlock(targetUser: PublicProfile, currentlyBlocked: Boolean): Result<Unit>
    suspend fun toggleMute(targetUser: PublicProfile, currentlyMuted: Boolean): Result<Unit>
    suspend fun toggleBookmark(postId: String, currentlyBookmarked: Boolean): Result<Unit>

    suspend fun updateSettings(
        notifyMentions: Boolean,
        notifyFollows: Boolean,
        notifyLikesComments: Boolean,
        notifyWorldActivity: Boolean,
        themeMode: ThemeMode,
    ): Result<Unit>

    suspend fun setDeactivated(deactivated: Boolean): Result<Unit>
    suspend fun deleteAccountData(username: String): Result<Unit>
}

interface OrbitFeedSource {
    fun observePublicPosts(): Flow<List<Post>>
    fun observePostComments(postId: String): Flow<List<Comment>>
    suspend fun hasUserLikedPost(postId: String): Boolean
    suspend fun getUserPollVote(postId: String): Int?

    suspend fun createPost(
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
    ): Result<Unit>

    suspend fun editPost(postId: String, newText: String): Result<Unit>
    suspend fun toggleLike(actor: PublicProfile, post: Post): Result<Boolean>
    suspend fun addComment(
        actor: PublicProfile,
        post: Post,
        text: String,
        parentCommentId: String? = null,
    ): Result<Unit>

    suspend fun voteOnPoll(post: Post, optionIndex: Int): Result<Unit>
    suspend fun incrementShare(postId: String): Result<Unit>
    suspend fun deletePost(postId: String): Result<Unit>
}

interface OrbitWorldSource {
    fun observeWorlds(): Flow<List<World>>
    fun observeTopics(): Flow<List<WorldTopic>>
    fun observeBranches(): Flow<List<TopicBranch>>
    fun observeContributions(): Flow<List<BranchContribution>>
    suspend fun isFollowingWorld(worldId: String): Boolean
    suspend fun toggleFollowWorld(world: World): Result<Boolean>
    suspend fun createWorld(name: String, description: String, category: String): Result<String>
    suspend fun createTopicWithInitialBranches(
        world: World,
        author: PublicProfile,
        title: String,
        summary: String,
        initialBranches: List<Pair<String, String>>,
    ): Result<String>

    suspend fun createBranch(
        topic: WorldTopic,
        author: PublicProfile,
        stanceTitle: String,
        description: String,
        accentType: String,
        parentBranchId: String? = null,
    ): Result<Unit>

    suspend fun addBranchContribution(
        branch: TopicBranch,
        author: PublicProfile,
        content: String,
    ): Result<Unit>

    suspend fun upvoteBranch(branchId: String): Result<Unit>
    suspend fun upvoteContribution(contributionId: String): Result<Unit>
    suspend fun bootstrapStarterWorlds(author: PublicProfile): Result<Unit>
}

interface OrbitCommunitySource {
    fun observeCircles(): Flow<List<Circle>>
    fun observeCircleMembers(circleId: String): Flow<List<CircleMember>>
    fun observeOpenLoops(): Flow<List<OpenLoop>>
    fun observeLoopContributions(loopId: String): Flow<List<LoopContribution>>

    suspend fun createCircle(
        creator: PublicProfile,
        name: String,
        description: String,
        category: String,
        rules: List<String>,
        privateCircle: Boolean,
    ): Result<String>

    suspend fun toggleJoinCircle(circle: Circle, user: PublicProfile, isMember: Boolean): Result<Boolean>
    suspend fun updateCircleMemberRole(circleId: String, targetUserId: String, newRole: String): Result<Unit>
    suspend fun removeCircleMember(circle: Circle, targetUserId: String): Result<Unit>

    suspend fun createOpenLoop(
        creator: PublicProfile,
        title: String,
        prompt: String,
        invitedUsernames: List<String>,
    ): Result<String>

    suspend fun addLoopContribution(
        loop: OpenLoop,
        author: PublicProfile,
        content: String,
        mediaUrl: String? = null,
        isNewContributor: Boolean,
    ): Result<Unit>

    suspend fun voteLoopContribution(loopId: String, contributionId: String): Result<Unit>
    suspend fun isFollowingLoop(loopId: String): Boolean
    suspend fun toggleFollowLoop(loop: OpenLoop): Result<Boolean>
}

interface OrbitSafetySource {
    fun observeNotifications(userId: String): Flow<List<OrbitNotification>>
    suspend fun markNotificationRead(userId: String, notificationId: String): Result<Unit>
    suspend fun markAllNotificationsRead(userId: String, unreadIds: List<String>): Result<Unit>
    suspend fun submitReport(
        targetType: String,
        targetId: String,
        reason: String,
        details: String?,
    ): Result<Unit>

    suspend fun checkIsAdmin(): Boolean
    fun observeAdminReports(): Flow<List<SafetyReport>>
    suspend fun resolveReport(report: SafetyReport, newStatus: String, removeTargetContent: Boolean): Result<Unit>
}
