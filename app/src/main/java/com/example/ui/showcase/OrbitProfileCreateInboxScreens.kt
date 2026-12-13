package com.example.ui.showcase

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HowToVote
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.OrbitOrbitalAvatar
import com.example.ui.theme.OrbitCoral
import com.example.ui.theme.OrbitCreamCard
import com.example.ui.theme.OrbitCreamInk
import com.example.ui.theme.OrbitCreamInkMuted
import com.example.ui.theme.OrbitCreamOutline
import com.example.ui.theme.OrbitMidnight
import com.example.ui.theme.OrbitMidnightElevated
import com.example.ui.theme.OrbitMidnightOutline
import com.example.ui.theme.OrbitMidnightSurface
import com.example.ui.theme.OrbitPeach
import com.example.ui.theme.OrbitPeachSoft
import com.example.ui.theme.OrbitSoftPink
import com.example.ui.theme.OrbitSoftPinkLight
import com.example.ui.theme.OrbitSunsetOrange
import com.example.ui.theme.OrbitWarmCream
import com.example.ui.theme.OrbitWarmInk
import com.example.ui.theme.OrbitWarmInkMuted

// =========================================================================
// D. USER PROFILE SCREEN
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrbitProfileScreen(
    state: OrbitShowcaseState,
) {
    val profile = state.profile
    var showEditDialog by remember { mutableStateOf(false) }
    var zoomedImageRes by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitWarmCream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Immersive dark sunset-themed profile header + overlapping orbital avatar
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_profile_sunset_header_1796741246747),
                            contentDescription = "Dark sunset profile header",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to OrbitMidnight.copy(alpha = 0.55f),
                                        1.0f to OrbitMidnight.copy(alpha = 0.25f)
                                    )
                                )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 140.dp, start = 20.dp, end = 20.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = OrbitWarmCream,
                            modifier = Modifier.padding(2.dp)
                        ) {
                            OrbitOrbitalAvatar(
                                displayName = profile.displayName,
                                drawableRes = R.drawable.img_feed_sunset_studio_1796741247716,
                                size = 86.dp,
                                hasActiveRing = true
                            )
                        }

                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, OrbitCreamOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = OrbitCreamCard,
                                contentColor = OrbitWarmInk
                            ),
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Name, Verification, Username & Bio
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrbitWarmInk
                        )
                        if (profile.isVerified) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified creator",
                                tint = OrbitSunsetOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OrbitCoral,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OrbitWarmInkMuted
                    )
                }
            }

            // Posts, Followers, Following Stats Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = OrbitCreamCard,
                    border = BorderStroke(1.dp, OrbitCreamOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatColumn("${profile.postsCount}", "Posts")
                        ProfileStatColumn(profile.followersLabel, "Followers")
                        ProfileStatColumn("${profile.followingCount}", "Following")
                    }
                }
            }

            // Interest Tags
            item {
                FlowRow(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profile.interests.forEachIndexed { idx, tag ->
                        val isCoralTint = idx % 2 == 0
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isCoralTint) OrbitPeachSoft else OrbitSoftPinkLight,
                            border = BorderStroke(
                                1.dp,
                                if (isCoralTint) OrbitPeach else OrbitSoftPink.copy(alpha = 0.65f)
                            )
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium,
                                color = OrbitWarmInk,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Photo Grid Heading + 3-column Photo Grid
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Orbit Gallery",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrbitWarmInk
                        )
                        Text(
                            text = "${state.profileGridImages.size} moments",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrbitWarmInkMuted
                        )
                    }

                    val rows = state.profileGridImages.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { resId ->
                                    Image(
                                        painter = painterResource(id = resId),
                                        contentDescription = "Profile gallery photo",
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { zoomedImageRes = resId },
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(profile.displayName) }
        var userInput by remember { mutableStateOf(profile.username) }
        var bioInput by remember { mutableStateOf(profile.bio) }
        var interestsInput by remember { mutableStateOf(profile.interests.joinToString(", ")) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = OrbitWarmCream,
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(40) },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = userInput,
                        onValueChange = { userInput = it.take(24) },
                        label = { Text("Username") },
                        prefix = { Text("@") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it.take(180) },
                        label = { Text("Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = interestsInput,
                        onValueChange = { interestsInput = it },
                        label = { Text("Interests (comma separated)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tags = interestsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(8)
                        state.updateProfile(nameInput, userInput, bioInput, tags)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (zoomedImageRes != null) {
        AlertDialog(
            onDismissRequest = { zoomedImageRes = null },
            containerColor = OrbitMidnight,
            text = {
                Image(
                    painter = painterResource(id = zoomedImageRes!!),
                    contentDescription = "Zoomed gallery photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            },
            confirmButton = {
                Button(
                    onClick = { zoomedImageRes = null },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange)
                ) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = OrbitWarmInk
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = OrbitWarmInkMuted
        )
    }
}

// =========================================================================
// E. CREATE POST SCREEN
// =========================================================================

@Composable
fun OrbitCreatePostScreen(
    onBack: () -> Unit,
    onNextPublish: (text: String, mode: String, audience: String, previewRes: Int?, pickedUri: String?) -> Unit,
) {
    var postText by rememberSaveable { mutableStateOf("") }
    var selectedMode by rememberSaveable { mutableStateOf("Photo") }
    var selectedAudience by rememberSaveable { mutableStateOf("Public") }
    var audienceMenuExpanded by remember { mutableStateOf(false) }
    var previewDrawable by remember { mutableStateOf<Int?>(R.drawable.img_feed_sunset_studio_1796741247716) }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }
    val pollChoices = remember { mutableStateListOf("Terracotta Studio", "Twilight Listening Bar") }

    val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri.toString()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitWarmCream),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar: Back, Create Post heading, Coral Next button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("create_back_button")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close Create Post", tint = OrbitWarmInk)
                }

                Text(
                    text = "Create Post",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrbitWarmInk
                )

                Button(
                    onClick = {
                        onNextPublish(postText, selectedMode, selectedAudience, previewDrawable, pickedPhotoUri)
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrbitCoral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("create_next_button")
                ) {
                    Text("Next", fontWeight = FontWeight.Bold)
                }
            }

            // Public Audience Selector Pill
            Box {
                Surface(
                    onClick = { audienceMenuExpanded = true },
                    shape = RoundedCornerShape(999.dp),
                    color = OrbitPeachSoft,
                    border = BorderStroke(1.dp, OrbitPeach)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Public, contentDescription = null, tint = OrbitSunsetOrange, modifier = Modifier.size(16.dp))
                        Text(
                            text = selectedAudience,
                            style = MaterialTheme.typography.labelLarge,
                            color = OrbitWarmInk,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = OrbitWarmInk, modifier = Modifier.size(16.dp))
                    }
                }
                DropdownMenu(
                    expanded = audienceMenuExpanded,
                    onDismissRequest = { audienceMenuExpanded = false }
                ) {
                    listOf("Public", "Followers", "Parallel World").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedAudience = option
                                audienceMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // Minimal Text Input Area
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = OrbitCreamCard,
                border = BorderStroke(1.dp, OrbitCreamOutline)
            ) {
                OutlinedTextField(
                    value = postText,
                    onValueChange = { if (it.length <= 600) postText = it },
                    placeholder = {
                        Text(
                            "What's glowing in your orbit today?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = OrbitWarmInkMuted
                        )
                    },
                    minLines = 4,
                    maxLines = 8,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = OrbitCreamCard,
                        unfocusedContainerColor = OrbitCreamCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .testTag("create_caption_input")
                )
            }

            // Photo, Video, Poll, Room Options
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val modes = listOf(
                    Triple("Photo", Icons.Outlined.Image, R.drawable.img_feed_sunset_studio_1796741247716),
                    Triple("Video", Icons.Outlined.Videocam, R.drawable.img_feed_neon_dusk_1796741247576),
                    Triple("Poll", Icons.Outlined.HowToVote, null),
                    Triple("Room", Icons.Outlined.GraphicEq, R.drawable.img_parallel_worlds_banner_1796741246578),
                )
                items(modes) { (mode, icon, defaultRes) ->
                    val active = selectedMode == mode
                    Surface(
                        onClick = {
                            selectedMode = mode
                            previewDrawable = defaultRes
                            if (mode == "Photo") {
                                // Keep sample visual ready and let user tap media card to pick from device
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) OrbitMidnight else OrbitCreamCard,
                        border = BorderStroke(1.dp, if (active) OrbitMidnight else OrbitCreamOutline),
                        modifier = Modifier.testTag("create_option_$mode")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode,
                                tint = if (active) OrbitPeach else OrbitSunsetOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) OrbitCreamInk else OrbitWarmInk
                            )
                        }
                    }
                }
            }

            // Large Media Preview OR Poll Builder
            if (selectedMode == "Poll") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = OrbitCreamCard,
                    border = BorderStroke(1.dp, OrbitCreamOutline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Interactive Poll Choices", style = MaterialTheme.typography.titleSmall, color = OrbitWarmInk)
                        pollChoices.forEachIndexed { idx, choice ->
                            OutlinedTextField(
                                value = choice,
                                onValueChange = { pollChoices[idx] = it.take(60) },
                                label = { Text("Option ${idx + 1}") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(OrbitCreamCard)
                        .clickable {
                            val type = if (selectedMode == "Video") {
                                ActivityResultContracts.PickVisualMedia.VideoOnly
                            } else {
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            }
                            mediaPicker.launch(PickVisualMediaRequest(type))
                        }
                ) {
                    when {
                        pickedPhotoUri != null -> {
                            AsyncImage(
                                model = pickedPhotoUri,
                                contentDescription = "Selected media preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        previewDrawable != null -> {
                            Image(
                                painter = painterResource(id = previewDrawable!!),
                                contentDescription = "Media preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OrbitMidnight.copy(alpha = 0.78f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = if (selectedMode == "Room") "Live Audio Room Preview" else "Tap to choose from gallery",
                            style = MaterialTheme.typography.labelSmall,
                            color = OrbitPeach,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// F. INBOX SCREEN (Midnight Black Theme)
// =========================================================================

@Composable
fun OrbitInboxScreen(
    state: OrbitShowcaseState,
) {
    var selectedTab by rememberSaveable(state.inboxInitialTab) { mutableIntStateOf(state.inboxInitialTab) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeChatItem by remember { mutableStateOf<ShowcaseInboxItem?>(null) }
    var showComposeDialog by remember { mutableStateOf(false) }

    val tabs = listOf("All", "Messages", "Notifications")
    val filteredItems = remember(state.inboxItems.toList(), selectedTab, searchQuery) {
        val byTab = when (selectedTab) {
            1 -> state.inboxItems.filter { !it.isNotification }
            2 -> state.inboxItems.filter { it.isNotification }
            else -> state.inboxItems.toList()
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) byTab
        else byTab.filter { it.name.contains(q, true) || it.preview.contains(q, true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitMidnight),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Midnight Header: Inbox heading + Search & Compose icons
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Inbox",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = OrbitCreamInk
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = OrbitMidnightElevated,
                                border = BorderStroke(1.dp, OrbitMidnightOutline)
                            ) {
                                IconButton(
                                    onClick = { showSearch = !showSearch },
                                    modifier = Modifier.testTag("inbox_search_button")
                                ) {
                                    Icon(Icons.Outlined.Search, contentDescription = "Search Inbox", tint = OrbitCreamInk)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = OrbitSunsetOrange.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, OrbitSunsetOrange.copy(alpha = 0.5f))
                            ) {
                                IconButton(
                                    onClick = { showComposeDialog = true },
                                    modifier = Modifier.testTag("inbox_compose_button")
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "New Message", tint = OrbitPeach)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search messages or notifications...", color = OrbitCreamInkMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OrbitCreamInk,
                                unfocusedTextColor = OrbitCreamInk,
                                focusedContainerColor = OrbitMidnightSurface,
                                unfocusedContainerColor = OrbitMidnightSurface,
                                focusedBorderColor = OrbitSunsetOrange,
                                unfocusedBorderColor = OrbitMidnightOutline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        )
                    }
                }
            }

            // All, Messages, Notifications Tabs
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val selected = selectedTab == idx
                        Surface(
                            onClick = {
                                selectedTab = idx
                                state.inboxInitialTab = idx
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) OrbitSunsetOrange else OrbitMidnightSurface,
                            border = BorderStroke(1.dp, if (selected) OrbitSunsetOrange else OrbitMidnightOutline),
                            modifier = Modifier.testTag("inbox_tab_$label")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else OrbitCreamInkMuted,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // Conversation & Notification List
            items(filteredItems, key = { it.id }) { item ->
                val hasUnread = item.unreadCount > 0
                Surface(
                    onClick = {
                        state.markInboxRead(item.id)
                        activeChatItem = item
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = if (hasUnread) OrbitMidnightElevated else OrbitMidnightSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasUnread) OrbitSunsetOrange.copy(alpha = 0.45f) else OrbitMidnightOutline.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box {
                            OrbitOrbitalAvatar(
                                displayName = item.name,
                                drawableRes = item.avatarRes,
                                size = 48.dp,
                                hasActiveRing = hasUnread
                            )
                            if (hasUnread) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(OrbitCoral)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold,
                                    color = OrbitCreamInk
                                )
                                Text(
                                    text = item.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasUnread) OrbitPeach else OrbitCreamInkMuted
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasUnread) OrbitCreamInk else OrbitCreamInkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (hasUnread) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = OrbitCoral
                                    ) {
                                        Text(
                                            text = "${item.unreadCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeChatItem != null) {
        val item = activeChatItem!!
        var replyText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeChatItem = null },
            containerColor = OrbitMidnightElevated,
            titleContentColor = OrbitCreamInk,
            textContentColor = OrbitCreamInk,
            title = { Text("${item.name} (${item.handle})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = OrbitMidnightSurface,
                        border = BorderStroke(1.dp, OrbitMidnightOutline)
                    ) {
                        Text(
                            text = item.preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrbitCreamInk,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = { Text("Write a quick reply...", color = OrbitCreamInkMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OrbitCreamInk,
                            unfocusedTextColor = OrbitCreamInk,
                            focusedBorderColor = OrbitSunsetOrange,
                            unfocusedBorderColor = OrbitMidnightOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            val idx = state.inboxItems.indexOfFirst { it.id == item.id }
                            if (idx >= 0) {
                                state.inboxItems[idx] = state.inboxItems[idx].copy(
                                    preview = "You: ${replyText.trim()}",
                                    timestamp = "Now",
                                    unreadCount = 0
                                )
                            }
                        }
                        activeChatItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral)
                ) {
                    Text(if (replyText.isNotBlank()) "Send" else "Done")
                }
            }
        )
    }

    if (showComposeDialog) {
        var recipient by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showComposeDialog = false },
            containerColor = OrbitMidnightElevated,
            titleContentColor = OrbitCreamInk,
            textContentColor = OrbitCreamInk,
            title = { Text("New Message") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = recipient,
                        onValueChange = { recipient = it },
                        label = { Text("To (@handle or name)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OrbitCreamInk,
                            unfocusedTextColor = OrbitCreamInk,
                            focusedBorderColor = OrbitSunsetOrange,
                            unfocusedBorderColor = OrbitMidnightOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Message") },
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OrbitCreamInk,
                            unfocusedTextColor = OrbitCreamInk,
                            focusedBorderColor = OrbitSunsetOrange,
                            unfocusedBorderColor = OrbitMidnightOutline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (recipient.isNotBlank() && body.isNotBlank()) {
                            state.inboxItems.add(
                                0,
                                ShowcaseInboxItem(
                                    id = "msg_${System.currentTimeMillis()}",
                                    name = recipient.trim().removePrefix("@"),
                                    handle = "@${recipient.trim().lowercase().removePrefix("@")}",
                                    preview = "You: ${body.trim()}",
                                    timestamp = "Now",
                                    unreadCount = 0
                                )
                            )
                        }
                        showComposeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange)
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComposeDialog = false }) {
                    Text("Cancel", color = OrbitCreamInkMuted)
                }
            }
        )
    }
}
