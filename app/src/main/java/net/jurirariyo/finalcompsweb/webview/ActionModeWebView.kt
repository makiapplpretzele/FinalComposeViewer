package net.jurirariyo.finalcompsweb.webview

import android.content.Context
import android.graphics.Rect
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.WebView
import net.jurirariyo.finalcompsweb.R

class ActionModeWebView(
    context: Context,
    private val onTextSelected: (String, WebView) -> Unit
) : WebView(context) {

    // This is the correct, non-deprecated method signature for a View.
    override fun startActionMode(
        originalCallback: ActionMode.Callback?,
        type: Int
    ): ActionMode? {

        // We only want to modify the floating toolbar for text selection.
        if (type == ActionMode.TYPE_FLOATING) {
            // --- THIS IS THE FIX: Use ActionMode.Callback2 ---
            val customCallback = object : ActionMode.Callback2() {

                // This is the key method to position the menu.
                override fun onGetContentRect(mode: ActionMode, view: View, outRect: Rect) {
                    // The original callback is likely a Callback2 internally.
                    // We delegate the responsibility of calculating the rectangle
                    // to it, which knows the selection's coordinates.
                    (originalCallback as? ActionMode.Callback2)?.onGetContentRect(mode, view, outRect)
                }

                override fun onCreateActionMode(mode: ActionMode?, menu: Menu?): Boolean {
                    originalCallback?.onCreateActionMode(mode, menu)
                    // menu?.add(0, R.id.make_note, 0, "📝")
                    return true
                }

                override fun onPrepareActionMode(mode: ActionMode?, menu: Menu?): Boolean {
                    originalCallback?.onPrepareActionMode(mode, menu)
                    return false
                }

                override fun onActionItemClicked(mode: ActionMode?, item: MenuItem?): Boolean {
                    return when (item?.itemId) {
                        R.id.make_note -> {
                            // Our custom action
                        evaluateJavascript("(function(){return window.getSelection().toString()})()") { selectedText ->
                                val cleanText = selectedText.removeSurrounding("\"")
                                if (cleanText.isNotBlank()) {
                                    onTextSelected(cleanText, this@ActionModeWebView)
                                }
                            }
                            mode?.finish() // Close the menu
                            true // We consumed the event
                        }
                        else -> {
                            // For all other actions (Copy, Share, etc.), delegate to the original callback.
                            originalCallback?.onActionItemClicked(mode, item) ?: false
                        }
                    }
                }

                override fun onDestroyActionMode(mode: ActionMode?) {
                    originalCallback?.onDestroyActionMode(mode)
                }
            }
            // We start the action mode with *our custom callback* that wraps the original one.
            return super.startActionMode(customCallback, type)
        }

        // For any other type of action mode, don't interfere.
        return super.startActionMode(originalCallback, type)
    }
}
