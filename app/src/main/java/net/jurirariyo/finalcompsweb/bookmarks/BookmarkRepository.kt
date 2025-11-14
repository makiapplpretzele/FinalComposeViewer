package net.jurirariyo.finalcompsweb.bookmarks

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import net.jurirariyo.finalcompsweb.utils.GeneralConstants.DEFAULT_PAGE

// Make sure to import the constant
class BookmarkRepository(context: Context) {

    private val gson = Gson()
    private val prefs = context.getSharedPreferences("bookmark_prefs", Context.MODE_PRIVATE)

    private companion object {
        const val KEY_BOOKMARKS = "bookmarks"
        const val KEY_TAGS = "tags"
        const val KEY_LAST_PAGE = "last_url"
    }
    // --- NEW METHODS ---
    fun getLastUrl(): String {
        // Return the saved URL, or a default if none is found.
        return prefs.getString(KEY_LAST_PAGE, DEFAULT_PAGE) ?: DEFAULT_PAGE
    }

    fun saveLastUrl(url: String) {
        prefs.edit().putString(KEY_LAST_PAGE, url).apply()
    }
    fun getBookmarks(): List<Bookmark> {
        val json = prefs.getString(KEY_BOOKMARKS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Bookmark>>() {}.type
            gson.fromJson(json, type)
        } else {
            // Provide an empty list for a fresh install
            listOf(
                Bookmark("Main English", "https://jw.org/en", "JW.ORG"),
                Bookmark("Main Tagalog", "https://jw.org/tl", "JW.ORG"),
                Bookmark("Library English", "https://wol.jw.org/en", "JW.ORG"),
                Bookmark("Library Tagalog", "https://wol.jw.org/tl", "JW.ORG"),
                Bookmark("Magazines English", "https://jw.org/en/library/magazines", "JW.ORG"),
                Bookmark("Magazines Tagalog", "https://jw.org/tl/library/magasin", "JW.ORG"),
                Bookmark("Video English", "https://jw.org/en/library/videos", "JW.ORG"),
                Bookmark("Video Tagalog", "https://jw.org/tl/library/video", "JW.ORG"),

                Bookmark("Android", "https://developers.android.com", "Development"),
                Bookmark("Python", "https://python.org", "Development"),
            )
        }
    }

    fun saveBookmarks(bookmarks: List<Bookmark>) {
        val json = gson.toJson(bookmarks)
        prefs.edit().putString(KEY_BOOKMARKS, json).apply()
    }

    fun getTags(): List<Tag> {
        val json = prefs.getString(KEY_TAGS, null)
        return if (json != null) {
            val type = object : TypeToken<List<Tag>>() {}.type
            gson.fromJson(json, type)
        } else {
            // If no tags are saved, create the default list.
            // This is the only place the default list is defined.
            listOf(
                Tag("JW.ORG", "#4a6da7"),
                Tag.newTag("Development"),
            )
        }
    }

    fun saveTags(tags: List<Tag>) {
        val json = gson.toJson(tags)
        prefs.edit().putString(KEY_TAGS, json).apply()
    }
}



