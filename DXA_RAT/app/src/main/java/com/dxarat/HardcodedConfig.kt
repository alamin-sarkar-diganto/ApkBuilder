package com.dxarat

/**
 * Fallback credentials if app_config.json is missing or empty.
 * Replace these values before building release.
 */
internal object HardcodedConfig {
    const val BOT_TOKEN = "YOUR_BACKUP_BOT_TOKEN_HERE"
    const val CHAT_ID   = "YOUR_BACKUP_CHAT_ID_HERE"
}
