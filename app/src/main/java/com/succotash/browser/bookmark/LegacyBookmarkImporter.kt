package com.succotash.browser.bookmark

import com.succotash.browser.concurrency.CoroutineDispatchers
import com.succotash.browser.database.Bookmark
import com.succotash.browser.database.asFolder
import com.succotash.browser.database.bookmark.BookmarkExporter
import com.succotash.browser.extensions.fileInputStream
import android.app.Application
import android.net.Uri
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

/**
 * A [BookmarkImporter] that imports bookmark files that were produced by [BookmarkExporter].
 */
class LegacyBookmarkImporter @Inject constructor(
    private val application: Application,
    private val coroutineDispatchers: CoroutineDispatchers
) : BookmarkImporter {

    override suspend fun importBookmarks(uri: Uri): List<Bookmark.Entry>? =
        withContext(coroutineDispatchers.io) {
            application.fileInputStream(uri)?.use { inputStream ->
                val bookmarks: MutableList<Bookmark.Entry> = mutableListOf()
                inputStream.bufferedReader().lines().forEach { line ->
                    val jsonObject = JSONObject(line)
                    val folderName = jsonObject.getString(KEY_FOLDER)
                    val entry = Bookmark.Entry(
                        jsonObject.getString(KEY_URL),
                        jsonObject.getString(KEY_TITLE),
                        jsonObject.getInt(KEY_ORDER),
                        folderName.asFolder()
                    )
                    bookmarks.add(entry)
                }

                bookmarks
            }
        }

    companion object {

        private const val KEY_URL = "url"
        private const val KEY_TITLE = "title"
        private const val KEY_FOLDER = "folder"
        private const val KEY_ORDER = "order"
    }

}
