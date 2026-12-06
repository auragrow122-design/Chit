package com.asxar.azam.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AccentTheme(val label: String) {
    RED_BLUE("Red & Blue"),
    NEON_BLUE("Neon Blue"),
    NEON_PURPLE("Neon Purple"),
    DUAL_CYBER("Dual Cyber")
}

data class AsxarState(
    val legitModeEnabled: Boolean = true,
    val safeTouchZonesEnabled: Boolean = true,
    val readOnlyTelemetryOnly: Boolean = true,
    val overlayRunning: Boolean = false,
    val autoLaunchOverlayWithGame: Boolean = true,
    val overlayAlpha: Float = 0.86f,
    val overlayStartCollapsed: Boolean = false,
    val showFpsInOverlay: Boolean = true,
    val showRamInOverlay: Boolean = true,
    val showBatteryInOverlay: Boolean = true,
    val accentTheme: AccentTheme = AccentTheme.RED_BLUE,
    val neonGlowIntensity: Float = 0.85f,
    val cornerRadiusDp: Int = 16,
    val compactTextScale: Float = 1.0f,
    val autoCollapseSeconds: Int = 0,
    val touchPassthroughLocked: Boolean = false,
    val fps120ModeEnabled: Boolean = false,
    val force120FpsEnabled: Boolean = false,
    val experimental60HzMode: Boolean = false,
    val performanceModeEnabled: Boolean = false,
    val gameModeEnabled: Boolean = false,
    val triggerBotSimEnabled: Boolean = false,
    val triggerBotAutoShootEnabled: Boolean = true,
    val triggerBotSensitivity: Float = 0.65f,
    val triggerBotReactionDelayMs: Int = 90,
    val screenDetectionRunning: Boolean = false,
    val enemyDetectionEnabled: Boolean = true,
    val enemyHighlightEnabled: Boolean = true,
    val detectionAlertEnabled: Boolean = true,
    val visionSensitivity: Float = 0.65f,
    val visionScanIntervalMs: Int = 160,
    val screenDetectionsTotal: Int = 0,
    val lastDetectedEnemyCount: Int = 0,
    val lastVisionProcessMs: Int = 0,
    val lastVisionStatus: String = "Standby",
    val gameLaunchCount: Int = 0,
    val screensAnalyzedCount: Int = 0,
    val aimDrillsCompleted: Int = 0,
    val bestAimReactionMs: Int = 0,
    val bestAimAccuracy: Int = 0,
    val loggedWins: Int = 0,
    val loggedLosses: Int = 0,
    val trophyDelta: Int = 0,
    val eventLogs: List<String> = emptyList()
)

class AppPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadFromPrefs())
    val state: StateFlow<AsxarState> = _state.asStateFlow()

    private fun loadFromPrefs(): AsxarState {
        val themeName = prefs.getString(KEY_ACCENT_THEME, AccentTheme.RED_BLUE.name)
        val theme = runCatching { AccentTheme.valueOf(themeName ?: "") }
            .getOrDefault(AccentTheme.RED_BLUE)

        val savedLogs = prefs.getString(KEY_EVENT_LOGS, "")
            ?.split("\n")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        return AsxarState(
            legitModeEnabled = prefs.getBoolean(KEY_LEGIT_MODE, true),
            safeTouchZonesEnabled = prefs.getBoolean(KEY_SAFE_ZONES, true),
            readOnlyTelemetryOnly = prefs.getBoolean(KEY_READ_ONLY, true),
            overlayRunning = prefs.getBoolean(KEY_OVERLAY_RUNNING, false),
            autoLaunchOverlayWithGame = prefs.getBoolean(KEY_AUTO_OVERLAY, true),
            overlayAlpha = prefs.getFloat(KEY_OVERLAY_ALPHA, 0.86f).coerceIn(0.35f, 0.96f),
            overlayStartCollapsed = prefs.getBoolean(KEY_START_COLLAPSED, false),
            showFpsInOverlay = prefs.getBoolean(KEY_SHOW_FPS, true),
            showRamInOverlay = prefs.getBoolean(KEY_SHOW_RAM, true),
            showBatteryInOverlay = prefs.getBoolean(KEY_SHOW_BATTERY, true),
            accentTheme = theme,
            neonGlowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.85f),
            cornerRadiusDp = prefs.getInt(KEY_CORNER_RADIUS, 16),
            compactTextScale = prefs.getFloat(KEY_TEXT_SCALE, 1.0f),
            autoCollapseSeconds = prefs.getInt(KEY_AUTO_COLLAPSE, 0),
            touchPassthroughLocked = prefs.getBoolean(KEY_TOUCH_LOCKED, false),
            fps120ModeEnabled = prefs.getBoolean(KEY_FPS_120_MODE, false),
            force120FpsEnabled = prefs.getBoolean(KEY_FORCE_120_FPS, false),
            experimental60HzMode = prefs.getBoolean(KEY_EXP_60HZ_MODE, false),
            performanceModeEnabled = prefs.getBoolean(KEY_PERFORMANCE_MODE, false),
            gameModeEnabled = prefs.getBoolean(KEY_GAME_MODE, false),
            triggerBotSimEnabled = prefs.getBoolean(KEY_TRIGGER_SIM_ENABLED, false),
            triggerBotAutoShootEnabled = prefs.getBoolean(KEY_TRIGGER_AUTO_SHOOT, true),
            triggerBotSensitivity = prefs.getFloat(KEY_TRIGGER_SIM_SENS, 0.65f).coerceIn(0.2f, 1.0f),
            triggerBotReactionDelayMs = prefs.getInt(KEY_TRIGGER_REACTION_DELAY, 90).coerceIn(0, 400),
            screenDetectionRunning = false,
            enemyDetectionEnabled = prefs.getBoolean(KEY_ENEMY_DETECTION, true),
            enemyHighlightEnabled = prefs.getBoolean(KEY_ENEMY_HIGHLIGHT, true),
            detectionAlertEnabled = prefs.getBoolean(KEY_DETECTION_ALERT, true),
            visionSensitivity = prefs.getFloat(KEY_VISION_SENSITIVITY, 0.65f).coerceIn(0.2f, 1.0f),
            visionScanIntervalMs = prefs.getInt(KEY_VISION_INTERVAL_MS, 160).coerceIn(100, 350),
            screenDetectionsTotal = prefs.getInt(KEY_SCREEN_DETECTIONS_TOTAL, 0),
            gameLaunchCount = prefs.getInt(KEY_LAUNCH_COUNT, 0),
            screensAnalyzedCount = prefs.getInt(KEY_SCANS_COUNT, 0),
            aimDrillsCompleted = prefs.getInt(KEY_AIM_DRILLS, 0),
            bestAimReactionMs = prefs.getInt(KEY_BEST_REACTION, 0),
            bestAimAccuracy = prefs.getInt(KEY_BEST_ACCURACY, 0),
            loggedWins = prefs.getInt(KEY_WINS, 0),
            loggedLosses = prefs.getInt(KEY_LOSSES, 0),
            trophyDelta = prefs.getInt(KEY_TROPHY_DELTA, 0),
            eventLogs = savedLogs
        )
    }

    fun update(transform: (AsxarState) -> AsxarState) {
        val next = transform(_state.value)
        _state.value = next
        saveToPrefs(next)
    }

    fun appendLog(message: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$time] $message"
        update { current ->
            val merged = (listOf(entry) + current.eventLogs).take(30)
            current.copy(eventLogs = merged)
        }
    }

    fun recordAimDrill(reactionMs: Int, accuracyPct: Int) {
        update { current ->
            val nextBestReaction = when {
                reactionMs <= 0 -> current.bestAimReactionMs
                current.bestAimReactionMs == 0 -> reactionMs
                else -> minOf(current.bestAimReactionMs, reactionMs)
            }
            val nextBestAccuracy = maxOf(current.bestAimAccuracy, accuracyPct)
            current.copy(
                aimDrillsCompleted = current.aimDrillsCompleted + 1,
                bestAimReactionMs = nextBestReaction,
                bestAimAccuracy = nextBestAccuracy
            )
        }
        appendLog("Aim drill completed: ${accuracyPct}% accuracy, ${reactionMs}ms avg")
    }

    fun recordMatchOutcome(win: Boolean, trophies: Int) {
        update { current ->
            current.copy(
                loggedWins = if (win) current.loggedWins + 1 else current.loggedWins,
                loggedLosses = if (!win) current.loggedLosses + 1 else current.loggedLosses,
                trophyDelta = current.trophyDelta + trophies
            )
        }
        appendLog(if (win) "Logged match win (+$trophies trophies)" else "Logged match loss ($trophies trophies)")
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _state.value = AsxarState()
        appendLog("Preferences reset to factory defaults")
    }

    private fun saveToPrefs(s: AsxarState) {
        prefs.edit()
            .putBoolean(KEY_LEGIT_MODE, s.legitModeEnabled)
            .putBoolean(KEY_SAFE_ZONES, s.safeTouchZonesEnabled)
            .putBoolean(KEY_READ_ONLY, s.readOnlyTelemetryOnly)
            .putBoolean(KEY_OVERLAY_RUNNING, s.overlayRunning)
            .putBoolean(KEY_AUTO_OVERLAY, s.autoLaunchOverlayWithGame)
            .putFloat(KEY_OVERLAY_ALPHA, s.overlayAlpha)
            .putBoolean(KEY_START_COLLAPSED, s.overlayStartCollapsed)
            .putBoolean(KEY_SHOW_FPS, s.showFpsInOverlay)
            .putBoolean(KEY_SHOW_RAM, s.showRamInOverlay)
            .putBoolean(KEY_SHOW_BATTERY, s.showBatteryInOverlay)
            .putString(KEY_ACCENT_THEME, s.accentTheme.name)
            .putFloat(KEY_GLOW_INTENSITY, s.neonGlowIntensity)
            .putInt(KEY_CORNER_RADIUS, s.cornerRadiusDp)
            .putFloat(KEY_TEXT_SCALE, s.compactTextScale)
            .putInt(KEY_AUTO_COLLAPSE, s.autoCollapseSeconds)
            .putBoolean(KEY_TOUCH_LOCKED, s.touchPassthroughLocked)
            .putBoolean(KEY_FPS_120_MODE, s.fps120ModeEnabled)
            .putBoolean(KEY_FORCE_120_FPS, s.force120FpsEnabled)
            .putBoolean(KEY_EXP_60HZ_MODE, s.experimental60HzMode)
            .putBoolean(KEY_PERFORMANCE_MODE, s.performanceModeEnabled)
            .putBoolean(KEY_GAME_MODE, s.gameModeEnabled)
            .putBoolean(KEY_TRIGGER_SIM_ENABLED, s.triggerBotSimEnabled)
            .putBoolean(KEY_TRIGGER_AUTO_SHOOT, s.triggerBotAutoShootEnabled)
            .putFloat(KEY_TRIGGER_SIM_SENS, s.triggerBotSensitivity)
            .putInt(KEY_TRIGGER_REACTION_DELAY, s.triggerBotReactionDelayMs)
            .putBoolean(KEY_ENEMY_DETECTION, s.enemyDetectionEnabled)
            .putBoolean(KEY_ENEMY_HIGHLIGHT, s.enemyHighlightEnabled)
            .putBoolean(KEY_DETECTION_ALERT, s.detectionAlertEnabled)
            .putFloat(KEY_VISION_SENSITIVITY, s.visionSensitivity)
            .putInt(KEY_VISION_INTERVAL_MS, s.visionScanIntervalMs)
            .putInt(KEY_SCREEN_DETECTIONS_TOTAL, s.screenDetectionsTotal)
            .putInt(KEY_LAUNCH_COUNT, s.gameLaunchCount)
            .putInt(KEY_SCANS_COUNT, s.screensAnalyzedCount)
            .putInt(KEY_AIM_DRILLS, s.aimDrillsCompleted)
            .putInt(KEY_BEST_REACTION, s.bestAimReactionMs)
            .putInt(KEY_BEST_ACCURACY, s.bestAimAccuracy)
            .putInt(KEY_WINS, s.loggedWins)
            .putInt(KEY_LOSSES, s.loggedLosses)
            .putInt(KEY_TROPHY_DELTA, s.trophyDelta)
            .putString(KEY_EVENT_LOGS, s.eventLogs.joinToString("\n"))
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "asxar_azam_prefs"
        private const val KEY_LEGIT_MODE = "legit_mode"
        private const val KEY_SAFE_ZONES = "safe_zones"
        private const val KEY_READ_ONLY = "read_only"
        private const val KEY_OVERLAY_RUNNING = "overlay_running"
        private const val KEY_AUTO_OVERLAY = "auto_overlay"
        private const val KEY_OVERLAY_ALPHA = "overlay_alpha"
        private const val KEY_START_COLLAPSED = "start_collapsed"
        private const val KEY_SHOW_FPS = "show_fps"
        private const val KEY_SHOW_RAM = "show_ram"
        private const val KEY_SHOW_BATTERY = "show_battery"
        private const val KEY_ACCENT_THEME = "accent_theme"
        private const val KEY_GLOW_INTENSITY = "glow_intensity"
        private const val KEY_CORNER_RADIUS = "corner_radius"
        private const val KEY_TEXT_SCALE = "text_scale"
        private const val KEY_AUTO_COLLAPSE = "auto_collapse"
        private const val KEY_TOUCH_LOCKED = "touch_locked"
        private const val KEY_FPS_120_MODE = "fps_120_mode"
        private const val KEY_FORCE_120_FPS = "force_120_fps"
        private const val KEY_EXP_60HZ_MODE = "exp_60hz_mode"
        private const val KEY_PERFORMANCE_MODE = "performance_mode"
        private const val KEY_GAME_MODE = "game_mode"
        private const val KEY_TRIGGER_SIM_ENABLED = "trigger_sim_enabled"
        private const val KEY_TRIGGER_AUTO_SHOOT = "trigger_auto_shoot"
        private const val KEY_TRIGGER_SIM_SENS = "trigger_sim_sens"
        private const val KEY_TRIGGER_REACTION_DELAY = "trigger_reaction_delay"
        private const val KEY_ENEMY_DETECTION = "enemy_detection"
        private const val KEY_ENEMY_HIGHLIGHT = "enemy_highlight"
        private const val KEY_DETECTION_ALERT = "detection_alert"
        private const val KEY_VISION_SENSITIVITY = "vision_sensitivity"
        private const val KEY_VISION_INTERVAL_MS = "vision_interval_ms"
        private const val KEY_SCREEN_DETECTIONS_TOTAL = "screen_detections_total"
        private const val KEY_LAUNCH_COUNT = "launch_count"
        private const val KEY_SCANS_COUNT = "scans_count"
        private const val KEY_AIM_DRILLS = "aim_drills"
        private const val KEY_BEST_REACTION = "best_reaction"
        private const val KEY_BEST_ACCURACY = "best_accuracy"
        private const val KEY_WINS = "wins"
        private const val KEY_LOSSES = "losses"
        private const val KEY_TROPHY_DELTA = "trophy_delta"
        private const val KEY_EVENT_LOGS = "event_logs"

        @Volatile
        private var instance: AppPreferences? = null

        fun getInstance(context: Context): AppPreferences {
            return instance ?: synchronized(this) {
                instance ?: AppPreferences(context).also { instance = it }
            }
        }
    }
}
