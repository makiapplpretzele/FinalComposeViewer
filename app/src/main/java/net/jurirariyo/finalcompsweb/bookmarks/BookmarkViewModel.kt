package net.jurirariyo.finalcompsweb.bookmarks

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.jurirariyo.finalcompsweb.utils.GeneralConstants.GENERAL_TAG_NAME

// Use AndroidViewModel to get access to the application context
class BookmarkViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BookmarkRepository(application)


    // Make currentUrl a MutableStateFlow and load initial value from repository
    var currentUrl = MutableStateFlow(repository.getLastUrl())
        private set

    private val _tags = MutableStateFlow<List<Tag>>(emptyList())
    val tags = _tags.asStateFlow()

    private val _blockedUrlEvent = MutableStateFlow<String?>(null)
    val blockedUrlEvent = _blockedUrlEvent.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks = _bookmarks.asStateFlow()

    private val _toolbarColor = MutableStateFlow<Color?>(null)
    val toolbarColor = _toolbarColor.asStateFlow()

    val whitelistedDomains = listOf(
        "*.akamaihd.net",
        "*.jw.org",
        "*.jw-cdn.org",
        "developers.android.com",
        "*.python.org",
        "kotlinlang.org",
        "react.dev",
        "*.readthedocs.io",
        "www3.nhk.or.jp",
        "mail.google.com",
        "zoom.us",
        "localhost:*",
        "localhost",
        "0.0.0.0",
        "0.0.0.0:*"
    )

    init {
        // Load initial data from the repository
        _bookmarks.value = repository.getBookmarks()
        _tags.value = repository.getTags()

        // Observe changes and save them automatically
        _bookmarks.onEach { repository.saveBookmarks(it) }.launchIn(viewModelScope)
        _tags.onEach { repository.saveTags(it) }.launchIn(viewModelScope)

        currentUrl.onEach { repository.saveLastUrl(it) }.launchIn(viewModelScope)

    }

        // --- NEW: Function to process the favicon and extract the color ---
     fun updateToolbarColorFromFavicon(favicon: Bitmap?) {
         if (favicon == null) {
             _toolbarColor.value = null // Reset color if no favicon
             return
         }

         // Palette generation can be slow, so run it on a background thread.
         viewModelScope.launch {
             val vibrantColor = withContext(Dispatchers.Default) {
                 // Generate the palette synchronously on the background thread.
                 val palette = Palette.from(favicon).generate()
                 // Try to get a vibrant color, fallback to a muted one, then dark vibrant.
                 palette.getVibrantColor(0)
                     .takeIf { it != 0 }
                     ?: palette.getMutedColor(0)
                         .takeIf { it != 0 }
                     ?: palette.getDarkVibrantColor(0)
             }

             if (vibrantColor != 0) {
                 _toolbarColor.value = Color(vibrantColor)
             } else {
                 _toolbarColor.value = null // Reset if no suitable color found
             }
         }
     }

     // Function to reset the color when navigating away or to a page with no icon
     fun resetToolbarColor() {
         _toolbarColor.value = null
     }

    fun addBookmark(title: String, url: String, tagName: String) {
        val tagToUse = tagName.takeIf { it.isNotBlank() } ?: GENERAL_TAG_NAME
        if (_tags.value.none { it.name.equals(tagToUse, ignoreCase = true) }) {
            _tags.update { it + Tag.newTag(tagToUse) }
        }

        val newBookmark = Bookmark(title, url, tagToUse)
        if (!_bookmarks.value.any { it.url == newBookmark.url }) {
            _bookmarks.update { (it + newBookmark).sortedBy { b -> b.tag } }
        }
    }

    fun editBookmark(originalUrl: String, newTitle: String, newUrl: String, newTag: String) {
        val tagToUse = newTag.takeIf { it.isNotBlank() } ?: GENERAL_TAG_NAME
        if (_tags.value.none { it.name.equals(tagToUse, ignoreCase = true) }) {
            _tags.update { it + Tag.newTag(tagToUse) }
        }

        val editedBookmark = Bookmark(title = newTitle, url = newUrl, tag = tagToUse)
        val originalIndex = _bookmarks.value.indexOfFirst { it.url == originalUrl }
        val olTag = _bookmarks.value[originalIndex].tag

        if (originalIndex != -1) {
            _bookmarks.update { currentList ->
                currentList.toMutableList().apply {
                    this[originalIndex] = editedBookmark
                }.sortedBy { it.tag }
            }
        }

        // After removal, check if the tag is now orphaned.
        val isTagOrphaned = _bookmarks.value.none { it.tag == olTag }

        // If the tag is orphaned and it's not the "General" tag, remove it.
        if (isTagOrphaned && olTag != GENERAL_TAG_NAME) {
            _tags.update { currentTags -> currentTags.filterNot { it.name == olTag } }
        }
    }

    fun deleteTag(tagToDelete: Tag) {
        if (_tags.value.size < 1 || tagToDelete.name == GENERAL_TAG_NAME) return

        _bookmarks.update { currentBookmarks ->
            currentBookmarks.map {
                if (it.tag.equals(tagToDelete.name, ignoreCase = true)) {
                    it.copy(tag = GENERAL_TAG_NAME)
                } else {
                    it
                }
            }
        }
        _tags.update { it - tagToDelete }
    }


    // --- FIX #1: Corrected removeBookmark logic ---
    // The logic is now cleaner and more robust.
    fun removeBookmark(bookmark: Bookmark) {
        // First, remove the bookmark from the list.
        _bookmarks.update { it - bookmark }

        // After removal, check if the tag is now orphaned.
        val isTagOrphaned = _bookmarks.value.none { it.tag == bookmark.tag }

        // If the tag is orphaned and it's not the "General" tag, remove it.
        if (isTagOrphaned && bookmark.tag != GENERAL_TAG_NAME) {
            _tags.update { currentTags -> currentTags.filterNot { it.name == bookmark.tag } }
        }
    }

    // Updated to handle both Merge and Override
    fun onBookmarksImported(importedBookmarks: List<Bookmark>, mode: ImportMode) {
        val newTags = importedBookmarks
            .map { it.tag }
            .distinct()
            .filter { tagName -> _tags.value.none { it.name.equals(tagName, ignoreCase = true) } }
            .map { Tag.newTag(it) }

        if (newTags.isNotEmpty()) {
            _tags.update { (it + newTags).distinctBy { t -> t.name } }
        }

        when (mode) {
            ImportMode.MERGE -> {
                _bookmarks.update {
                    (it + importedBookmarks).distinctBy { b -> b.url }.sortedBy { b -> b.tag }
                }
            }
            ImportMode.OVERRIDE -> {
                _bookmarks.value = importedBookmarks.sortedBy { it.tag }
            }
        }
    }

    fun checkUrlInWhitelist(url: String) : Boolean {
        val host = try {
            url.toUri().host
        } catch (e: Exception) {
            null
        }

        // Convert wildcard domains to Regex for proper matching.
        val regexList = whitelistedDomains.let { list ->
            list.map {
                val pattern = it.replace(".", "\\.").replace("*", ".*")
                Regex(pattern)
            } + list.mapNotNull {
                if(it.contains(Regex("^*\\."))) {
                    val pattern = it.substring(2).replace(".", "\\.").replace("*", ".*")
                    Regex(pattern)
                } else {
                    null
                }
            }
        }

        // Perform the whitelist check HERE.
        return host != null && regexList.any { it.matches(host) }
    }
    // --- FIX #2: Corrected loadUrl to enforce whitelist ---
    // This is the gatekeeper function for all URL loading.
    fun loadUrl(url: String) {
       if(checkUrlInWhitelist(url)) {
            // If whitelisted, update the URL state to trigger navigation.
            currentUrl.value = url
        } else {
            // If not whitelisted, emit an event for the UI to show a Snackbar.
            _blockedUrlEvent.value = url.toUri().host ?: url
        }
    }

    // Add this helper function to reset the event state after the UI has handled it.
    fun onBlockedUrlEventConsumed() {
        _blockedUrlEvent.value = null
    }

}

// Define the import modes
enum class ImportMode {
    MERGE, OVERRIDE
}
