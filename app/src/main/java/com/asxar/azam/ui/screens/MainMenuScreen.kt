package com.asxar.azam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asxar.azam.data.AsxarState
import com.asxar.azam.launcher.BrawlStarsLauncher
import com.asxar.azam.launcher.LaunchOutcome
import com.asxar.azam.overlay.FloatingPanelService
import com.asxar.azam.ui.components.AsxarCard
import com.asxar.azam.ui.components.AsxarPrimaryButton
import com.asxar.azam.ui.theme.AsxarColors
import com.asxar.azam.ui.theme.primaryAccentFor
import com.asxar.azam.ui.theme.secondaryAccentFor

@Composable
fun MainMenuScreen(
    state: AsxarState,
    hasOverlayPermission: Boolean,
    brawlStarsInstalled: Boolean,
    onOpenGamePanel: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val primary = primaryAccentFor(state.accentTheme)
    val secondary = secondaryAccentFor(state.accentTheme)

    var showInstallDialog by remember { mutableStateOf(false) }
    var launchErrorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsxarColors.DeepBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0E162B),
                            Color(0xFF15122B),
                            Color(0xFF0A101E)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(primary, secondary)),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primary.copy(alpha = 0.14f))
                            .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ASXAR_AZAM",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = AsxarColors.TextPrimary
                        )
                        Text(
                            text = "Tactical Companion · Fair-Play Overlay",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = primary
                        )
                    }
                }

                // Live Runtime Status Line
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusTextItem(
                        label = "Brawl Stars",
                        value = if (brawlStarsInstalled) "Installed" else "Not Found",
                        valueColor = if (brawlStarsInstalled) AsxarColors.NeonEmerald else AsxarColors.NeonAmber
                    )
                    StatusTextItem(
                        label = "Overlay Perm",
                        value = if (hasOverlayPermission) "Granted" else "Required",
                        valueColor = if (hasOverlayPermission) primary else AsxarColors.NeonAmber
                    )
                    StatusTextItem(
                        label = "Floating HUD",
                        value = if (state.overlayRunning) "Active" else "Standby",
                        valueColor = if (state.overlayRunning) secondary else AsxarColors.TextMuted
                    )
                }
            }
        }

        // Primary Launch Button: PLAY BRAWL STARS
        AsxarPrimaryButton(
            text = "PLAY BRAWL STARS",
            icon = Icons.Default.PlayArrow,
            primaryColor = primary,
            secondaryColor = secondary,
            onClick = {
                when (val result = BrawlStarsLauncher.launchBrawlStars(context)) {
                    LaunchOutcome.Launched -> Unit
                    LaunchOutcome.NotInstalled -> showInstallDialog = true
                    is LaunchOutcome.Error -> launchErrorMsg = result.message
                }
            }
        )

        if (!hasOverlayPermission && state.autoLaunchOverlayWithGame) {
            AsxarCard(
                borderColor = AsxarColors.NeonAmber.copy(alpha = 0.45f),
                onClick = { BrawlStarsLauncher.openOverlayPermissionSettings(context) }
            ) {
                Text(
                    text = "Grant Floating Overlay Permission",
                    style = MaterialTheme.typography.titleMedium,
                    color = AsxarColors.NeonAmber
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap to allow ASXAR_AZAM to display its draggable transparent panel over Brawl Stars.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = AsxarColors.TextSecondary
                )
            }
        }

        // Quick Floating Overlay Toggle Card
        AsxarCard(
            borderColor = if (state.overlayRunning) secondary.copy(alpha = 0.6f) else AsxarColors.CardBorder,
            onClick = {
                if (!hasOverlayPermission) {
                    BrawlStarsLauncher.openOverlayPermissionSettings(context)
                } else if (state.overlayRunning) {
                    FloatingPanelService.stop(context)
                } else {
                    FloatingPanelService.start(context)
                }
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.overlayRunning) "Floating Panel: ON" else "Floating Panel: OFF",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (state.overlayRunning) secondary else AsxarColors.TextPrimary
                    )
                    Text(
                        text = "Tap to ${if (state.overlayRunning) "stop" else "launch"} the draggable overlay HUD",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = AsxarColors.TextSecondary
                    )
                }
                Text(
                    text = if (state.overlayRunning) "STOP" else "START",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary
                )
            }
        }

        // Main Menu Navigation Items
        MenuRowButton(
            title = "GAME PANEL",
            subtitle = "Legit Mode, AI Screen Analysis, Visual Overlay, Aim Training & 4 more tools",
            icon = Icons.Default.Dashboard,
            accent = primary,
            onClick = onOpenGamePanel
        )

        MenuRowButton(
            title = "SETTINGS",
            subtitle = "Overlay permissions, auto-launch behavior, opacity & telemetry preferences",
            icon = Icons.Default.Settings,
            accent = secondary,
            onClick = onOpenSettings
        )

        MenuRowButton(
            title = "ABOUT",
            subtitle = "Fair-play policy, Android permissions & architecture details",
            icon = Icons.Default.Info,
            accent = AsxarColors.TextSecondary,
            onClick = onOpenAbout
        )

        MenuRowButton(
            title = "EXIT",
            subtitle = "Stop active overlay and close ASXAR_AZAM cleanly",
            icon = Icons.Default.ExitToApp,
            accent = AsxarColors.NeonCrimson,
            onClick = onExitApp
        )
    }

    if (showInstallDialog) {
        AlertDialog(
            onDismissRequest = { showInstallDialog = false },
            containerColor = AsxarColors.CardSurface,
            title = {
                Text(
                    text = "Brawl Stars Not Installed",
                    color = AsxarColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "Official package (com.supercell.brawlstars) was not detected on this device. Would you like to open Google Play to install it?",
                    color = AsxarColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showInstallDialog = false
                        BrawlStarsLauncher.openPlayStoreListing(context)
                    }
                ) {
                    Text("Open Play Store", color = primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showInstallDialog = false }) {
                    Text("Cancel", color = AsxarColors.TextSecondary)
                }
            }
        )
    }

    if (launchErrorMsg != null) {
        AlertDialog(
            onDismissRequest = { launchErrorMsg = null },
            containerColor = AsxarColors.CardSurface,
            title = { Text("Launch Error", color = AsxarColors.NeonCrimson) },
            text = { Text(launchErrorMsg ?: "", color = AsxarColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = { launchErrorMsg = null }) {
                    Text("OK", color = primary)
                }
            }
        )
    }
}

@Composable
private fun StatusTextItem(
    label: String,
    value: String,
    valueColor: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
            color = AsxarColors.TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
    }
}

@Composable
private fun MenuRowButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    AsxarCard(
        borderColor = accent.copy(alpha = 0.28f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    ),
                    color = AsxarColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = AsxarColors.TextSecondary
                )
            }
        }
    }
}
