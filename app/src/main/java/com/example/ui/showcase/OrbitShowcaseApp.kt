package com.example.ui.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OrbitCoral
import com.example.ui.theme.OrbitCreamElevated
import com.example.ui.theme.OrbitSunsetOrange
import com.example.ui.theme.OrbitWarmCream
import com.example.ui.theme.OrbitWarmInk
import com.example.ui.theme.OrbitWarmInkMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrbitShowcaseApp() {
    val context = LocalContext.current
    val state = remember { OrbitShowcaseState() }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        state.initializeFromContext(context)
    }

    BackHandler(enabled = state.currentDestination != OrbitDestination.WELCOME) {
        when (state.currentDestination) {
            OrbitDestination.CREATE -> state.navigateTo(state.previousTab)
            OrbitDestination.HOME -> state.navigateTo(OrbitDestination.WELCOME)
            else -> state.navigateTo(OrbitDestination.HOME)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.currentDestination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "orbit_screen_transition"
        ) { destination ->
            when (destination) {
                OrbitDestination.WELCOME -> {
                    OrbitWelcomeScreen(
                        currentRegisteredName = state.profile.displayName,
                        onContinueWithName = { name ->
                            state.signInOrRegisterHuman(name, context)
                        }
                    )
                }

                OrbitDestination.HOME -> {
                    OrbitHomeFeedScreen(
                        state = state,
                        onOpenNotifications = { state.openNotificationsInInbox() },
                        onOpenComments = { post -> activeCommentPostId = post.id },
                        onOpenProfile = { state.navigateTo(OrbitDestination.PROFILE) },
                        onOpenExplore = { state.navigateTo(OrbitDestination.EXPLORE) }
                    )
                }

                OrbitDestination.EXPLORE -> {
                    OrbitExploreScreen(
                        state = state,
                        onOpenComments = { post -> activeCommentPostId = post.id },
                        onOpenProfile = { state.navigateTo(OrbitDestination.PROFILE) }
                    )
                }

                OrbitDestination.CREATE -> {
                    OrbitCreatePostScreen(
                        onBack = { state.navigateTo(state.previousTab) },
                        onNextPublish = { text, mode, audience, res, uri, pollOptions ->
                            state.publishNewPost(text, mode, audience, res, uri, pollOptions, context)
                        }
                    )
                }

                OrbitDestination.INBOX -> {
                    OrbitInboxScreen(state = state)
                }

                OrbitDestination.PROFILE -> {
                    OrbitProfileScreen(state = state)
                }
            }
        }

        // Consistent Floating Bottom Navigation Bar on Home, Explore, Inbox, and Profile
        val showFloatingNav = state.currentDestination in listOf(
            OrbitDestination.HOME,
            OrbitDestination.EXPLORE,
            OrbitDestination.INBOX,
            OrbitDestination.PROFILE
        )
        if (showFloatingNav) {
            OrbitFloatingBottomBar(
                currentDestination = state.currentDestination,
                unreadInboxCount = state.unreadTotal,
                darkSurface = state.currentDestination == OrbitDestination.INBOX,
                onSelect = { dest -> state.navigateTo(dest) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    val commentPost = activeCommentPostId?.let { id -> state.feedPosts.firstOrNull { it.id == id } }
    if (commentPost != null) {
        var newComment by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { activeCommentPostId = null },
            containerColor = OrbitWarmCream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Comments (${commentPost.comments})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrbitWarmInk
                )
                commentPost.sampleComments.forEach { (user, msg) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = OrbitCreamElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("@$user", style = MaterialTheme.typography.labelMedium, color = OrbitSunsetOrange, fontWeight = FontWeight.Bold)
                            Text(msg, style = MaterialTheme.typography.bodyMedium, color = OrbitWarmInk)
                        }
                    }
                }
                if (commentPost.sampleComments.isEmpty()) {
                    Text(
                        "No comments yet • Be the first to share a warm note.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OrbitWarmInkMuted
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newComment,
                        onValueChange = { newComment = it.take(240) },
                        placeholder = { Text("Add a comment...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newComment.isNotBlank()) {
                                state.addComment(commentPost.id, newComment, context)
                                newComment = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral)
                    ) {
                        Text("Post")
                    }
                }
            }
        }
    }
}
