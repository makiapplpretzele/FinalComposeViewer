package net.jurirariyo.finalcompsweb

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import net.jurirariyo.finalcompsweb.bookmarks.BookmarkViewModel
import net.jurirariyo.finalcompsweb.ui.theme.FinalCompsWebTheme

class NoteMakerActivity : ComponentActivity() {

    private val bookmarkViewModel: BookmarkViewModel by viewModels {
        // You still need the ViewModelFactory here
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookmarkViewModel(application) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- THIS IS THE FIX ---
        // 1. Get the selected text from the intent that started this activity.
        val initialText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString() ?: ""

        setContent {
            FinalCompsWebTheme {
                // 2. Pass the initial text and the correct start destination to MainScreen.
                MainScreen(
                    viewModel = bookmarkViewModel,
                    startDestination = ScreenState.STATE_NOTE_EDITOR,
                    initialNoteText = initialText // Pass the text from the intent
                )
            }
        }
    }
}
