package com.asxar.azam.ui.screens.panels

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asxar.azam.data.AppPreferences
import com.asxar.azam.data.AsxarState
import com.asxar.azam.ui.components.AsxarCard
import com.asxar.azam.ui.components.AsxarScreenHeader
import com.asxar.azam.ui.components.AsxarToggleRow
import com.asxar.azam.ui.theme.AsxarColors
import com.asxar.azam.ui.theme.primaryAccentFor
import com.asxar.azam.ui.theme.secondaryAccentFor
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun TriggerBotSimPanel(
    state: AsxarState,
    prefs: AppPreferences,
    onBack: () -> Unit
) {
    val primary = primaryAccentFor(state.accentTheme)
    val secondary = secondaryAccentFor(state.accentTheme)
    val botEnabled = state.triggerBotSimEnabled
    val sensitivity = state.triggerBotSensitivity

    var arenaSize by remember { mutableStateOf(IntSize(640, 420)) }
    var enemyX by remember { mutableFloatStateOf(160f) }
    var enemyY by remember { mutableFloatStateOf(210f) }
    var velX by remember { mutableFloatStateOf(230f) }
    var velY by remember { mutableFloatStateOf(145f) }

    var enemyDetected by remember { mutableStateOf(false) }
    var autoShootFiring by remember { mutableStateOf(false) }
    var lastShotFlashAt by remember { mutableLongStateOf(0L) }
    var lastAutoShotCooldownAt by remember { mutableLongStateOf(0L) }
    var simHits by remember { mutableIntStateOf(0) }
    var simScans by remember { mutableIntStateOf(0) }

    fun respawnEnemy(w: Int, h: Int) {
        val margin = 48f
        val maxW = (w - margin * 2).coerceAtLeast(60f)
        val maxH = (h - margin * 2).coerceAtLeast(60f)
        val spawnLeft = Random.nextBoolean()
        enemyX = if (spawnLeft) margin else (w - margin).coerceAtLeast(margin + 40f)
        enemyY = margin + Random.nextFloat() * maxH
        val angle = if (spawnLeft) {
            (Random.nextFloat() - 0.5f) * 1.1f
        } else {
            Math.PI.toFloat() + (Random.nextFloat() - 0.5f) * 1.1f
        }
        val speed = 220f + Random.nextFloat() * 110f
        velX = cos(angle) * speed
        velY = sin(angle) * speed
    }

    LaunchedEffect(botEnabled, sensitivity) {
        var lastFrameMs = SystemClock.elapsedRealtime()
        while (true) {
            withFrameMillis {
                val now = SystemClock.elapsedRealtime()
                val dt = ((now - lastFrameMs) / 1000f).coerceIn(0f, 0.05f)
                lastFrameMs = now

                val w = arenaSize.width.toFloat().coerceAtLeast(240f)
                val h = arenaSize.height.toFloat().coerceAtLeast(200f)
                val centerX = w / 2f
                val centerY = h / 2f

                // Move simulated enemy target inside sandbox arena
                enemyX += velX * dt
                enemyY += velY * dt
                val pad = 34f
                if (enemyX < pad) {
                    enemyX = pad
                    velX = abs(velX)
                } else if (enemyX > w - pad) {
                    enemyX = w - pad
                    velX = -abs(velX)
                }
                if (enemyY < pad) {
                    enemyY = pad
                    velY = abs(velY)
                } else if (enemyY > h - pad) {
                    enemyY = h - pad
                    velY = -abs(velY)
                }

                // Detection cone radius driven by Detection Sensitivity slider
                val detectRadius = 42f + sensitivity * 115f
                val distToReticle = hypot(enemyX - centerX, enemyY - centerY)
                val inZone = distToReticle <= detectRadius + 24f

                if (inZone && !enemyDetected) {
                    simScans++
                }
                enemyDetected = inZone

                if (botEnabled && inZone && now - lastAutoShotCooldownAt >= 480L) {
                    lastAutoShotCooldownAt = now
                    lastShotFlashAt = now
                    autoShootFiring = true
                    simHits++
                    respawnEnemy(arenaSize.width, arenaSize.height)
                } else {
                    autoShootFiring = (now - lastShotFlashAt) < 220L
                }
            }
        }
    }

    val statusColor by animateColorAsState(
        targetValue = if (botEnabled) AsxarColors.NeonEmerald else AsxarColors.NeonCrimson,
        animationSpec = tween(180),
        label = "botStatusColor"
    )

    val detectionColor by animateColorAsState(
        targetValue = when {
            !botEnabled -> AsxarColors.TextMuted
            enemyDetected -> AsxarColors.NeonCrimson
            else -> primary
        },
        animationSpec = tween(140),
        label = "detectionColor"
    )

    val shootColor by animateColorAsState(
        targetValue = if (autoShootFiring && botEnabled) primary else AsxarColors.TextMuted,
        animationSpec = tween(120),
        label = "shootColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsxarColors.DeepBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AsxarScreenHeader(
            title = "TRIGGER BOT",
            subtitle = "Offline Test Simulator · Zero Real-Game Automation",
            onBack = onBack
        )

        // Status Header Card: BOT ACTIVE / BOT DISABLED
        AsxarCard(borderColor = statusColor.copy(alpha = 0.65f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (botEnabled) "BOT ACTIVE" else "BOT DISABLED",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = statusColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Runs strictly inside the sandbox simulator below. Does not touch or control Brawl Stars.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = AsxarColors.TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.16f))
                        .border(1.dp, statusColor, RoundedCornerShape(10.dp))
                        .clickable {
                            val next = !botEnabled
                            prefs.update { it.copy(triggerBotSimEnabled = next) }
                            prefs.appendLog(
                                if (next) "Trigger Bot Simulator: BOT ACTIVE"
                                else "Trigger Bot Simulator: BOT DISABLED"
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (botEnabled) "DISABLE" else "ENABLE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
            }
        }

        // ENABLE / DISABLE Switch
        AsxarToggleRow(
            title = "Trigger Bot Simulator",
            subtitle = "ENABLE / DISABLE simulated auto-shoot when a bot target enters the center reticle",
            checked = botEnabled,
            accentColor = AsxarColors.NeonEmerald,
            onCheckedChange = { enabled ->
                prefs.update { it.copy(triggerBotSimEnabled = enabled) }
                prefs.appendLog(
                    if (enabled) "Trigger Bot Simulator ENABLED"
                    else "Trigger Bot Simulator DISABLED"
                )
            }
        )

        // Live Dual Indicators: Enemy Detection & Auto Shoot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsxarCard(
                modifier = Modifier.weight(1f),
                borderColor = detectionColor.copy(alpha = 0.55f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(detectionColor)
                    )
                    Text(
                        text = "Enemy Detection",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = AsxarColors.TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when {
                        !botEnabled -> "STANDBY"
                        enemyDetected -> "TARGET LOCKED"
                        else -> "SCANNING"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = detectionColor
                )
            }

            AsxarCard(
                modifier = Modifier.weight(1f),
                borderColor = shootColor.copy(alpha = 0.55f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(shootColor)
                    )
                    Text(
                        text = "Auto Shoot",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = AsxarColors.TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (botEnabled && autoShootFiring) "FIRING" else "READY",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = shootColor
                )
            }
        }

        // Detection Sensitivity Slider
        AsxarCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Detection Sensitivity",
                    style = MaterialTheme.typography.titleMedium,
                    color = AsxarColors.TextPrimary
                )
                Text(
                    text = "${(sensitivity * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary
                )
            }
            Slider(
                value = sensitivity,
                onValueChange = { value ->
                    prefs.update { it.copy(triggerBotSensitivity = value) }
                },
                valueRange = 0.2f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = primary,
                    activeTrackColor = primary,
                    inactiveTrackColor = AsxarColors.SurfaceDark
                )
            )
            Text(
                text = "Controls the simulated reticle detection radius inside the test arena.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = AsxarColors.TextSecondary
            )
        }

        // Interactive Test Simulator Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF060912))
                .border(
                    width = 1.dp,
                    color = if (botEnabled) statusColor.copy(alpha = 0.6f) else AsxarColors.CardBorder,
                    shape = RoundedCornerShape(16.dp)
                )
                .onSizeChanged { arenaSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val dist = hypot(offset.x - enemyX, offset.y - enemyY)
                        if (dist <= 40f) {
                            simHits++
                            lastShotFlashAt = SystemClock.elapsedRealtime()
                            respawnEnemy(arenaSize.width, arenaSize.height)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 48f
                var gx = step
                while (gx < size.width) {
                    drawLine(
                        color = primary.copy(alpha = 0.07f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height),
                        strokeWidth = 1f
                    )
                    gx += step
                }
                var gy = step
                while (gy < size.height) {
                    drawLine(
                        color = primary.copy(alpha = 0.07f),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1f
                    )
                    gy += step
                }

                val cx = size.width / 2f
                val cy = size.height / 2f
                val detectRadius = 42f + sensitivity * 115f

                // Sensitivity Detection Cone
                drawCircle(
                    color = if (botEnabled) {
                        if (enemyDetected) AsxarColors.NeonCrimson.copy(alpha = 0.14f)
                        else primary.copy(alpha = 0.08f)
                    } else {
                        AsxarColors.TextMuted.copy(alpha = 0.06f)
                    },
                    radius = detectRadius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = if (botEnabled) {
                        if (enemyDetected) AsxarColors.NeonCrimson else primary.copy(alpha = 0.6f)
                    } else {
                        AsxarColors.TextMuted.copy(alpha = 0.4f)
                    },
                    radius = detectRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2f)
                )

                // Center Crosshair
                drawLine(primary, Offset(cx - 12f, cy), Offset(cx + 12f, cy), strokeWidth = 2f)
                drawLine(primary, Offset(cx, cy - 12f), Offset(cx, cy + 12f), strokeWidth = 2f)

                // Simulated Tracer Line when Auto Shoot fires
                if (botEnabled && autoShootFiring) {
                    drawLine(
                        color = Color(0xFF00D2FF),
                        start = Offset(cx, cy),
                        end = Offset(enemyX, enemyY),
                        strokeWidth = 4f
                    )
                }

                // Simulated Enemy Bot Target + ESP Box
                val targetColor = if (enemyDetected && botEnabled) AsxarColors.NeonCrimson else secondary
                drawCircle(
                    color = targetColor.copy(alpha = 0.25f),
                    radius = 32f,
                    center = Offset(enemyX, enemyY)
                )
                drawCircle(
                    color = targetColor,
                    radius = 20f,
                    center = Offset(enemyX, enemyY)
                )
                drawRect(
                    color = targetColor,
                    topLeft = Offset(enemyX - 26f, enemyY - 26f),
                    size = Size(52f, 52f),
                    style = Stroke(width = 2f)
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TEST ARENA · HITS: $simHits · LOCKS: $simScans",
                    style = MaterialTheme.typography.labelMedium,
                    color = AsxarColors.TextPrimary
                )
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelMedium,
                    color = primary,
                    modifier = Modifier.clickable {
                        simHits = 0
                        simScans = 0
                    }
                )
            }
        }
    }
}
