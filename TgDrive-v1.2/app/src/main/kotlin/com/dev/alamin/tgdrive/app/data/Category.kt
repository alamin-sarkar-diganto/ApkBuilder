package com.dev.alamin.tgdrive.app.data

/** The five storage categories. Each one maps to its own private Telegram channel. */
object Category {
    const val PHOTOS = "Photos"
    const val VIDEOS = "Videos"
    const val DOCUMENTS = "Documents"
    const val MUSIC = "Music"
    const val APKS = "APKs"

    val ALL = listOf(PHOTOS, VIDEOS, DOCUMENTS, MUSIC, APKS)

    fun channelTitle(category: String) = "TGDrive $category"
}
