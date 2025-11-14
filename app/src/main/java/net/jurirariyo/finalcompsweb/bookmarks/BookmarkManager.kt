package net.jurirariyo.finalcompsweb.bookmarks

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object BookmarkManager {

    private val gson = Gson()

    fun launchFilePicker(filePickerLauncher: ActivityResultLauncher<Intent>) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
        }
        filePickerLauncher.launch(intent)
    }

    fun launchFileSaver(fileSaverLauncher: ActivityResultLauncher<Intent>) {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "bookmarks.json")
        }
        fileSaverLauncher.launch(intent)
    }

    fun importBookmarks(context: Context, uri: Uri): List<Bookmark> {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val json = inputStream.bufferedReader().use { it.readText() }
                val type = object : TypeToken<List<Bookmark>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun exportBookmarks(context: Context, uri: Uri, bookmarks: List<Bookmark>) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.bufferedWriter().use {
                    gson.toJson(bookmarks, it)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}