package com.example.ui.showcase

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.OrbitLogoMark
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
import com.example.ui.theme.OrbitSoftPink
import com.example.ui.theme.OrbitSunsetOrange
import com.example.ui.theme.OrbitWarmInk
import com.example.ui.theme.OrbitWarmInkMuted

@Composable
fun OrbitWelcomeScreen(
    currentRegisteredName: String,
    onContinueWithName: (String) -> Unit,
) {
    var showNamePrompt by remember { mutableStateOf(false) }
    var inputName by rememberSaveable { mutableStateOf(currentRegisteredName) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(currentRegisteredName) {
        if (inputName.isBlank() && currentRegisteredName.isNotBlank()) {
            inputName = currentRegisteredName
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrbitMidnight)
    ) {
        // Full-bleed sunset cityscape artwork with atmospheric midnight fades
        Image(
            painter = painterResource(id = R.drawable.img_orbit_sunset_city_1796741245343),
            contentDescription = "ORBIT sunset skyline",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to OrbitMidnight.copy(alpha = 0.72f),
                        0.38f to Color.Transparent,
                        0.68f to OrbitMidnight.copy(alpha = 0.78f),
                        1.0f to OrbitMidnight
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = OrbitMidnightSurface.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, OrbitPeach.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "STRICTLY HUMAN-ONLY PLATFORM",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = OrbitPeach,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }

            // Center Hero ORBIT Logo with orbital ring
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OrbitLogoMark(size = 96.dp)
                Text(
                    text = "ORBIT",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        letterSpacing = 8.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = OrbitCreamInk
                )
                Text(
                    text = "Connect • Create • Belong",
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.2.sp),
                    color = OrbitPeach,
                    textAlign = TextAlign.Center
                )
            }

            // Bottom Actions Card
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (currentRegisteredName.isNotBlank())
                        "Welcome back, $currentRegisteredName. Ready to step into your orbit?"
                    else
                        "Authentic human connections, zero AI bots, and vibrant community worlds.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrbitCreamInkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(Modifier.height(4.dp))

                // Prominent Get Started gradient button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = OrbitSunsetOrange,
                            spotColor = OrbitCoral
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(OrbitSunsetOrange, OrbitCoral, OrbitSoftPink)
                            )
                        )
                        .clickable {
                            if (currentRegisteredName.isNotBlank()) {
                                onContinueWithName(currentRegisteredName)
                            } else {
                                showNamePrompt = true
                            }
                        }
                        .testTag("welcome_get_started_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (currentRegisteredName.isNotBlank()) "Enter Orbit" else "Get Started",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Subtle Sign In option / Switch account
                Surface(
                    onClick = { showNamePrompt = true },
                    shape = RoundedCornerShape(28.dp),
                    color = OrbitMidnightElevated.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, OrbitPeach.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("welcome_sign_in_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (currentRegisteredName.isNotBlank()) "Switch Account" else "Sign In with Name",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrbitCreamInk
                        )
                    }
                }
            }
        }

        // Frictionless Name-Only Account Creation & Sign-In Dialog
        if (showNamePrompt) {
            AlertDialog(
                onDismissRequest = { showNamePrompt = false },
                containerColor = OrbitMidnightElevated,
                titleContentColor = OrbitCreamInk,
                textContentColor = OrbitCreamInk,
                shape = RoundedCornerShape(26.dp),
                title = {
                    Text(
                        text = "Join ORBIT",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrbitCreamInk
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "A strictly human-only platform. Enter your name to create your account or open an existing one — no password or email required.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OrbitCreamInkMuted
                        )
                        OutlinedTextField(
                            value = inputName,
                            onValueChange = {
                                inputName = it
                                errorMessage = null
                            },
                            label = { Text("Your Name", color = OrbitPeach) },
                            placeholder = { Text("e.g. Sarah Chen", color = OrbitCreamInkMuted) },
                            singleLine = true,
                            isError = errorMessage != null,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = OrbitCreamInk,
                                unfocusedTextColor = OrbitCreamInk,
                                focusedBorderColor = OrbitSunsetOrange,
                                unfocusedBorderColor = OrbitMidnightOutline,
                                errorBorderColor = OrbitCoral
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("welcome_name_input")
                        )
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitCoral
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val clean = inputName.trim()
                            if (clean.length < 2) {
                                errorMessage = "Please enter your name (at least 2 letters)."
                            } else {
                                showNamePrompt = false
                                onContinueWithName(clean)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrbitSunsetOrange),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.testTag("welcome_continue_button")
                    ) {
                        Text("Continue", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNamePrompt = false }) {
                        Text("Cancel", color = OrbitCreamInkMuted)
                    }
                }
            )
        }
    }
}

@Composable
fun OrbitFloatingBottomBar(
    currentDestination: OrbitDestination,
    unreadInboxCount: Int,
    darkSurface: Boolean,
    onSelect: (OrbitDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barBg = if (darkSurface) OrbitMidnightElevated.copy(alpha = 0.96f) else OrbitCreamCard.copy(alpha = 0.97f)
    val barBorder = if (darkSurface) OrbitMidnightOutline else OrbitCreamOutline
    val unselectedTint = if (darkSurface) OrbitCreamInkMuted else OrbitWarmInkMuted

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = barBg,
                border = BorderStroke(1.dp, barBorder),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavSlot(
                        label = "Home",
                        selected = currentDestination == OrbitDestination.HOME,
                        selectedIcon = Icons.Filled.Home,
                        unselectedIcon = Icons.Outlined.Home,
                        unselectedTint = unselectedTint,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_home"),
                        onClick = { onSelect(OrbitDestination.HOME) }
                    )
                    BottomNavSlot(
                        label = "Explore",
                        selected = currentDestination == OrbitDestination.EXPLORE,
                        selectedIcon = Icons.Filled.Explore,
                        unselectedIcon = Icons.Outlined.Explore,
                        unselectedTint = unselectedTint,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_explore"),
                        onClick = { onSelect(OrbitDestination.EXPLORE) }
                    )

                    // Spacer for central floating Create (+) button
                    Spacer(Modifier.width(72.dp))

                    BottomNavSlot(
                        label = "Inbox",
                        selected = currentDestination == OrbitDestination.INBOX,
                        selectedIcon = Icons.Filled.Mail,
                        unselectedIcon = Icons.Outlined.MailOutline,
                        unselectedTint = unselectedTint,
                        badgeCount = unreadInboxCount,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_inbox"),
                        onClick = { onSelect(OrbitDestination.INBOX) }
                    )
                    BottomNavSlot(
                        label = "Profile",
                        selected = currentDestination == OrbitDestination.PROFILE,
                        selectedIcon = Icons.Filled.Person,
                        unselectedIcon = Icons.Outlined.PersonOutline,
                        unselectedTint = unselectedTint,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_profile"),
                        onClick = { onSelect(OrbitDestination.PROFILE) }
                    )
                }
            }

            // Larger circular glowing sunset-orange/coral Central Create (+) button
            Box(
                modifier = Modifier
                    .offset(y = (-10).dp)
                    .size(62.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = OrbitSunsetOrange,
                        spotColor = OrbitCoral
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(OrbitPeach, OrbitSunsetOrange, OrbitCoral)
                        )
                    )
                    .border(2.5.dp, if (darkSurface) OrbitMidnight else Color.White, CircleShape)
                    .clickable { onSelect(OrbitDestination.CREATE) }
                    .testTag("nav_create"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Create Post",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    unselectedTint: Color,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val iconColor by animateColorAsState(
        targetValue = if (selected) OrbitSunsetOrange else unselectedTint,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_color"
    )
    val indicatorWidth by animateDpAsState(
        targetValue = if (selected) 20.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_indicator"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(23.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-2).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(OrbitCoral)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = iconColor,
            maxLines = 1
        )
        if (selected) {
            Spacer(Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .width(indicatorWidth)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.horizontalGradient(listOf(OrbitSunsetOrange, OrbitCoral)))
            )
        }
    }
}
