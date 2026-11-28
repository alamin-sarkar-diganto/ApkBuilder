package com.dev.alamin.tgdrive.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tgdrive_settings"
)

/**
 * Every settings field in the app has a matching key here.
 * api_id / api_hash are the user's own Telegram account keys — they are stored
 * only on this device, never hardcoded, never sent anywhere except to TDLib
 * on this phone, and never pasted into a chat.
 */
class SettingsStore(private val context: Context) {

    companion object {
        val KEY_API_ID = stringPreferencesKey("api_id")
        val KEY_API_HASH = stringPreferencesKey("api_hash")
        val KEY_AUTO_BACKUP = booleanPreferencesKey("auto_backup")
        val KEY_ENCRYPTION_ENABLED = booleanPreferencesKey("encryption_enabled")
        val KEY_PASSPHRASE_HASH = stringPreferencesKey("passphrase_hash")
        val KEY_PASSPHRASE_SALT = stringPreferencesKey("passphrase_salt")
        val KEY_WEB_ENABLED = booleanPreferencesKey("web_enabled")
        val KEY_WEB_TOKEN = stringPreferencesKey("web_token")
        val KEY_LAST_BACKUP = longPreferencesKey("last_backup_time")
        val KEY_LAST_BACKUP_STATUS = stringPreferencesKey("last_backup_status")
        val KEY_CHANNEL_PHOTOS = longPreferencesKey("channel_photos")
        val KEY_CHANNEL_VIDEOS = longPreferencesKey("channel_videos")
        val KEY_CHANNEL_DOCUMENTS = longPreferencesKey("channel_documents")
        val KEY_CHANNEL_MUSIC = longPreferencesKey("channel_music")
        val KEY_CHANNEL_APKS = longPreferencesKey("channel_apks")
        val KEY_CHANNELS_READY = booleanPreferencesKey("channels_ready")
        val KEY_FOLDER_ID = intPreferencesKey("tgdrive_folder_id")

        fun channelKey(category: String) = when (category) {
            Category.PHOTOS -> KEY_CHANNEL_PHOTOS
            Category.VIDEOS -> KEY_CHANNEL_VIDEOS
            Category.DOCUMENTS -> KEY_CHANNEL_DOCUMENTS
            Category.MUSIC -> KEY_CHANNEL_MUSIC
            Category.APKS -> KEY_CHANNEL_APKS
            else -> KEY_CHANNEL_DOCUMENTS
        }
    }

    val apiId: Flow<String> = context.settingsDataStore.data.map { it[KEY_API_ID] ?: "" }
    val apiHash: Flow<String> = context.settingsDataStore.data.map { it[KEY_API_HASH] ?: "" }
    val autoBackup: Flow<Boolean> =
        context.settingsDataStore.data.map { it[KEY_AUTO_BACKUP] ?: false }
    val encryptionEnabled: Flow<Boolean> =
        context.settingsDataStore.data.map { it[KEY_ENCRYPTION_ENABLED] ?: false }
    val webEnabled: Flow<Boolean> =
        context.settingsDataStore.data.map { it[KEY_WEB_ENABLED] ?: false }
    val webToken: Flow<String> = context.settingsDataStore.data.map { it[KEY_WEB_TOKEN] ?: "" }
    val lastBackupTime: Flow<Long> =
        context.settingsDataStore.data.map { it[KEY_LAST_BACKUP] ?: 0L }
    /** Human-readable last auto-backup result, e.g. "3 files · 12:30" or "Failed: …". */
    val lastBackupStatus: Flow<String> =
        context.settingsDataStore.data.map { it[KEY_LAST_BACKUP_STATUS] ?: "" }
    val channelsReady: Flow<Boolean> =
        context.settingsDataStore.data.map { it[KEY_CHANNELS_READY] ?: false }

    suspend fun apiIdValue(): String = apiId.first()
    suspend fun apiHashValue(): String = apiHash.first()
    suspend fun passphraseHash(): String =
        context.settingsDataStore.data.map { it[KEY_PASSPHRASE_HASH] ?: "" }.first()
    suspend fun passphraseSalt(): String =
        context.settingsDataStore.data.map { it[KEY_PASSPHRASE_SALT] ?: "" }.first()
    suspend fun channelId(category: String): Long =
        context.settingsDataStore.data.map { it[channelKey(category)] ?: 0L }.first()
    suspend fun folderIdValue(): Int =
        context.settingsDataStore.data.map { it[KEY_FOLDER_ID] ?: 0 }.first()
    suspend fun lastBackupValue(): Long = lastBackupTime.first()
    suspend fun webTokenValue(): String = webToken.first()

    suspend fun saveApiCredentials(apiId: String, apiHash: String) {
        context.settingsDataStore.edit {
            it[KEY_API_ID] = apiId.trim()
            it[KEY_API_HASH] = apiHash.trim()
        }
    }

    suspend fun setAutoBackup(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_AUTO_BACKUP] = enabled }
    }

    suspend fun setEncryptionEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_ENCRYPTION_ENABLED] = enabled }
    }

    suspend fun savePassphrase(hashBase64: String, saltBase64: String) {
        context.settingsDataStore.edit {
            it[KEY_PASSPHRASE_HASH] = hashBase64
            it[KEY_PASSPHRASE_SALT] = saltBase64
        }
    }

    suspend fun setWebEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_WEB_ENABLED] = enabled }
    }

    suspend fun saveWebToken(token: String) {
        context.settingsDataStore.edit { it[KEY_WEB_TOKEN] = token }
    }

    suspend fun saveChannelId(category: String, chatId: Long) {
        context.settingsDataStore.edit { it[channelKey(category)] = chatId }
    }

    suspend fun saveFolderId(folderId: Int) {
        context.settingsDataStore.edit { it[KEY_FOLDER_ID] = folderId }
    }

    suspend fun setChannelsReady(ready: Boolean) {
        context.settingsDataStore.edit { it[KEY_CHANNELS_READY] = ready }
    }

    suspend fun saveLastBackup(timeMillis: Long) {
        context.settingsDataStore.edit { it[KEY_LAST_BACKUP] = timeMillis }
    }

    suspend fun saveLastBackupStatus(status: String) {
        context.settingsDataStore.edit { it[KEY_LAST_BACKUP_STATUS] = status }
    }

    suspend fun clearCredentials() {
        context.settingsDataStore.edit {
            it.remove(KEY_API_ID)
            it.remove(KEY_API_HASH)
            it.remove(KEY_CHANNELS_READY)
            it.remove(KEY_CHANNEL_PHOTOS)
            it.remove(KEY_CHANNEL_VIDEOS)
            it.remove(KEY_CHANNEL_DOCUMENTS)
            it.remove(KEY_CHANNEL_MUSIC)
            it.remove(KEY_CHANNEL_APKS)
        }
    }
}
