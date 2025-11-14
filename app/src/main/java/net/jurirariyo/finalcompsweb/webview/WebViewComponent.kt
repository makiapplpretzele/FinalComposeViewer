package net.jurirariyo.finalcompsweb.webview

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.children
import androidx.lifecycle.viewmodel.compose.viewModel

import net.jurirariyo.finalcompsweb.R

@Composable
fun WebViewComponent(
    modifier: Modifier = Modifier,
    webView: WebView, // Accept the WebView instance directly
    url: String,
    whitelistedDomains: List<String>,
    onProgressChanged: (Int) -> Unit,
    onTitleChanged: (String) -> Unit,
    onUrlChanged: (String) -> Unit,
    onFaviconReceive: (Bitmap?) -> Unit,
    onUrlRequested: (String) -> Boolean,
    onDownloadRequest: (String, String, String, String, Long) -> Unit,
    onLongClick: (String, Int) -> Unit,
) {
    val activity = LocalActivity.current

    // We use LaunchedEffect to set up the clients and settings only once
    // or when a key (like the webView instance) changes.
    LaunchedEffect(webView) {
        webView.apply {
            settings.apply {
                javaScriptEnabled = true

                domStorageEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN

                allowContentAccess = true

                useWideViewPort = true
                loadWithOverviewMode = true
            }

            setOnLongClickListener {
                val hitTestResult = webView.hitTestResult

                if(hitTestResult.type.let {
                    it == WebView.HitTestResult.SRC_ANCHOR_TYPE ||
                        it == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE ||
                        it == WebView.HitTestResult.IMAGE_TYPE}) {
                    onLongClick(hitTestResult.extra?: "about:blank", hitTestResult.type)
                    return@setOnLongClickListener false
                }

                return@setOnLongClickListener false

            }
 setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
                onDownloadRequest(url, userAgent, contentDisposition, mimetype, contentLength)
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    onProgressChanged(0)
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
                    return onUrlRequested(request.url.toString())
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    url?.let(onUrlChanged)
                    onProgressChanged(100)
                }

            }

            webChromeClient = object : WebChromeClient() {
                private var customView: View? = null

                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    onProgressChanged(newProgress)
                }

                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (customView != null) {
                        onHideCustomView()
                        return
                    }
                    customView = view
                    (activity?.window?.decorView as ViewGroup).addView(customView)
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    super.onReceivedTitle(view, title)
                    onTitleChanged(title?:"-")
                }

                override fun onReceivedIcon(view: WebView?, icon: Bitmap?) {
                    super.onReceivedIcon(view, icon)
                    onFaviconReceive(icon)
                }

                override fun onHideCustomView() {
                    (activity?.window?.decorView as ViewGroup).removeView(customView)
                    customView = null
                }
            }

            reload()
        }
    }

    // AndroidView now just *attaches* the already existing WebView.
    // The factory lambda simply returns the instance we passed in.
    AndroidView(
        factory = {
            FrameLayout(it).apply{
                if(webView.parent != null) {
                    (webView.parent as ViewGroup).removeView(webView)
                }
                addView(webView)
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { view ->
        // The update block is used to load a new URL when the `url` state changes.
        if ((view.children.first() as WebView).url != url) {
            (view.children.first() as WebView).loadUrl(url)
        }
    }
}
