package net.jurirariyo.finalcompsweb

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.jurirariyo.finalcompsweb.bookmarks.AddBookmarkDialog
import net.jurirariyo.finalcompsweb.bookmarks.BookmarkManager
import net.jurirariyo.finalcompsweb.bookmarks.BookmarkScreen
import net.jurirariyo.finalcompsweb.bookmarks.BookmarkViewModel
import net.jurirariyo.finalcompsweb.ui.theme.FinalCompsWebTheme
import net.jurirariyo.finalcompsweb.webview.WebViewComponent

class MainActivity : ComponentActivity() {

    private val bookmarkViewModel: BookmarkViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookmarkViewModel(application) as T // make application wide
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FinalCompsWebTheme {
                MainScreen(bookmarkViewModel)
            }
        }
    }

    // Handle new intents if the activity is already running (due to launchMode="singleTask")
    override fun onNewIntent(intent: Intent) {
            super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        // Check if the activity was launched with an ACTION_VIEW intent and has data
        if ((intent?.action == Intent.ACTION_VIEW || intent?.action == Intent.ACTION_SEND) && intent.data != null) {
            val url = intent.dataString
            if (url != null) {
                bookmarkViewModel.loadUrl(url) // SEEMS NOT WORKING?
            }
        }
    }
}
