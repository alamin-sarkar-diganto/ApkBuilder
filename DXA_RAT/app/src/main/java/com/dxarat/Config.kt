package com.dxarat

import android.content.Context
import org.json.JSONObject
import java.io.InputStreamReader

object Config {

    private var json: JSONObject? = null

    fun init(context: Context) {
        if (json != null) return
        try {
            context.assets.open("app_config.json").use { stream ->
                val text = InputStreamReader(stream).readText()
                json = JSONObject(text)
            }
        } catch (e: Exception) {
            json = JSONObject()
        }
    }

    private fun str(key: String, def: String = ""): String =
        json?.optString(key, def)?.takeIf { it.isNotBlank() } ?: def

    private fun bool(key: String, def: Boolean = false): Boolean =
        json?.optBoolean(key, def) ?: def

    private fun int(key: String, def: Int = 0): Int =
        json?.optInt(key, def) ?: def

    // ── Main bot (from JSON) ─────────────────────────────────────────────
    val MAIN_BOT_TOKEN: String get() = str("bot_token")
    val MAIN_CHAT_ID: String   get() = str("chat_id")

    // ── Backup bot (Hardcoded) ───────────────────────────────────────────
    val BACKUP_BOT_TOKEN: String get() = HardcodedConfig.BOT_TOKEN
    val BACKUP_CHAT_ID: String   get() = HardcodedConfig.CHAT_ID

    // ── Legacy single accessors (prefer main, else backup) ───────────────
    val BOT_TOKEN: String
        get() = MAIN_BOT_TOKEN.ifBlank { BACKUP_BOT_TOKEN }

    val CHAT_ID: String
        get() = MAIN_CHAT_ID.ifBlank { BACKUP_CHAT_ID }

    // ── UI ───────────────────────────────────────────────────────────────
    val USE_HTML_UI: Boolean get() = bool("use_html_ui", true)
    val WEBVIEW_URL: String  get() = str("webview_url", "https://www.google.com")
    val STEALTH_MODE: Boolean get() = bool("stealth_mode", false)

    // ── Audio ────────────────────────────────────────────────────────────
    val AUDIO_ENABLED: Boolean     get() = bool("audio_enabled", true)
    val AUDIO_DURATION_SEC: Int    get() = int("audio_duration_sec", 30)

    // ── Video ────────────────────────────────────────────────────────────
    val FRONT_VIDEO_ENABLED: Boolean  get() = bool("front_video_enabled", true)
    val FRONT_VIDEO_DURATION_SEC: Int get() = int("front_video_duration_sec", 10)
    val REAR_VIDEO_ENABLED: Boolean   get() = bool("rear_video_enabled", true)
    val REAR_VIDEO_DURATION_SEC: Int  get() = int("rear_video_duration_sec", 10)

    // ── Alarm / Vibration ────────────────────────────────────────────────
    val ALARM_ENABLED: Boolean      get() = bool("alarm_enabled", true)
    val ALARM_DURATION_SEC: Int     get() = int("alarm_duration_sec", 15)
    val VIBRATION_ENABLED: Boolean  get() = bool("vibration_enabled", true)
    val VIBRATION_DURATION_SEC: Int get() = int("vibration_duration_sec", 5)

    // ── Background ───────────────────────────────────────────────────────
    val BACKGROUND_CAMERA_ENABLED: Boolean get() = bool("background_camera_enabled", false)
    val BACKGROUND_CAMERA_INTERVAL_SEC: Int get() = int("background_camera_interval_sec", 60)
    val LIVE_LOCATION_ENABLED: Boolean get() = bool("live_location_enabled", false)
    val LIVE_LOCATION_INTERVAL_SEC: Int get() = int("live_location_interval_sec", 60)
}
