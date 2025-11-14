package net.jurirariyo.finalcompsweb.webview

import android.content.Context
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// A holder class to manage a single WebView instance.
class WebViewHolder(val webView: WebView)

@Composable
fun rememberWebViewHolder(context: Context, onTextSelected: (String, WebView) -> Unit): WebViewHolder {
    return remember {
        WebViewHolder(ActionModeWebView(context, onTextSelected))
    }
}