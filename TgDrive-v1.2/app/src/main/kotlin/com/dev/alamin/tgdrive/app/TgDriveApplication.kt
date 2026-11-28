package com.dev.alamin.tgdrive.app

import android.app.Application
import android.content.Context
import com.dev.alamin.tgdrive.app.data.SettingsStore
import com.dev.alamin.tgdrive.app.data.crypto.CryptoManager
import com.dev.alamin.tgdrive.app.data.db.AppDatabase
import com.dev.alamin.tgdrive.app.data.repo.DriveRepository
import com.dev.alamin.tgdrive.app.data.telegram.TdlibClient
import com.dev.alamin.tgdrive.app.data.telegram.TelegramClient
import com.dev.alamin.tgdrive.app.data.thumb.ThumbnailProvider
import com.dev.alamin.tgdrive.app.data.web.WebServer
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Manual dependency container — no DI framework, so every dependency is
 * visible in one place and the worker can reach the same instances.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val settings = SettingsStore(appContext)
    val database = AppDatabase.get(appContext)
    val crypto = CryptoManager()
    val telegram: TelegramClient = TdlibClient(appContext)
    val repository = DriveRepository(appContext, database, settings, telegram, crypto)
    val thumbnails = ThumbnailProvider(appContext, telegram)

    @Volatile
    var webServer: WebServer? = null
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Start or stop the local web server to match the Settings toggle. */
    fun applyWebAccess(enabled: Boolean, token: String) {
        scope.launch {
            if (enabled) {
                if (webServer?.isAlive == true) return@launch
                val server = WebServer(
                    token = token,
                    listFiles = { database.driveFileDao().getAll().first() },
                    downloadFile = { file ->
                        repository.downloadFile(
                            file,
                            File(appContext.cacheDir, "web")
                        ) { _, _ -> }
                    }
                )
                runCatching { server.start() }.onSuccess { webServer = server }
            } else {
                webServer?.stop()
                webServer = null
            }
        }
    }
}

class TgDriveApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Trash older than 30 days is purged on every app start.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { container.repository.purgeOldTrash() }
        }
    }
}
