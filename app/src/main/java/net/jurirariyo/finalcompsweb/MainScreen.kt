package net.jurirariyo.finalcompsweb

import android.app.Activity
import android.app.DownloadManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.webkit.WebView
import androidx.activity.compose.BackHandler
// Import the necessary launcher composable
import androidx.activity.compose.rememberLauncherForActivityResult
// Import the contract for starting activities
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.jurirariyo.finalcompsweb.bookmarks.*
import net.jurirariyo.finalcompsweb.utils.GeneralConstants.GENERAL_TAG_NAME
import net.jurirariyo.finalcompsweb.webview.LinkLongPressDialog
import net.jurirariyo.finalcompsweb.webview.WebViewComponent
import net.jurirariyo.finalcompsweb.webview.rememberWebViewHolder
import net.jurirariyo.finalcompsweb.ui.NoteEditorScreen
import net.jurirariyo.finalcompsweb.ui.ProceduralBackground
import net.jurirariyo.finalcompsweb.ui.ProceduralBackgrounds
import net.jurirariyo.finalcompsweb.ui.UrlDialog
import net.jurirariyo.finalcompsweb.ui.rememberPaintersForBackgrounds
import net.jurirariyo.finalcompsweb.utils.TextToBitmapGenerator
import net.jurirariyo.finalcompsweb.utils.parseSimpleMarkdownToHtml
import net.jurirariyo.finalcompsweb.webview.NoteImageDialog


import org.json.JSONArray

const val PKGJWLIBRARY = "org.jw.jwlibrary.mobile"

object ScreenState {
    const val STATE_WEBVIEW = "webview"
    const val STATE_BOOKMARKS = "bookmarks"
    const val STATE_NOTE_EDITOR = "note_editor"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun MainScreen(
    viewModel: BookmarkViewModel,
    startDestination: String = ScreenState.STATE_WEBVIEW,
    initialNoteText : String = "") {
    val context = LocalContext.current

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: startDestination

    val bookmarks by viewModel.bookmarks.collectAsState()
    val tags by viewModel.tags.collectAsState()
    val currentUrl by viewModel.currentUrl.collectAsState()

    var showDropdownMenu by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importedFileUri by remember { mutableStateOf<Uri?>(null) }
    var showAddBookmarkDialog by remember { mutableStateOf(false) }
    var loadingProgress by remember { mutableIntStateOf(100) }
    var bookmarkToEdit by remember { mutableStateOf<Bookmark?>(null) }
    var selectedTag by remember { mutableStateOf<Tag?>(null) }
    var tagToDelete by remember { mutableStateOf<Tag?>(null) }

    val toolbarColor by viewModel.toolbarColor.collectAsState()
    val blockedUrl by viewModel.blockedUrlEvent.collectAsState()
    var titleWebpage by remember { mutableStateOf("") }

    val densityForEditor = LocalDensity.current
    val painters = rememberPaintersForBackgrounds()

    var noteEditorBackground by remember { mutableStateOf<ProceduralBackground>(
        ProceduralBackgrounds.all(painters, densityForEditor).first()
    ) }
    var noteEditorText by remember { mutableStateOf(initialNoteText) }
    var noteEditorTextSize by remember { mutableStateOf(40f) }

    var showUrlDialog by remember { mutableStateOf(false) }

    var generatedNoteBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var checkedShareLink by remember { mutableStateOf(false) }
    var wtShareUrl by remember { mutableStateOf<String?>(null) }

    val webViewHolder = if (startDestination == ScreenState.STATE_WEBVIEW) {
        rememberWebViewHolder(context) { selectedText, wv ->
            val jsScript = """
                (function() {
                    var selection = '$selectedText';
                    var titleElement = document.getElementsByClassName('pubNavTitle')[0]; // Change 'article-title' to whatever ID you want to find
                    if (titleElement) {
                        return selection + "\n\n*" + titleElement.innerText + "*";
                    }
                    return selection;
                })();
            """.trimIndent()

            wv.evaluateJavascript(jsScript) { result ->
                val fullNoteText =
                    result.removeSurrounding("\"").replace("\\n", "\n").replace("\\\"", "\"")
                noteEditorText = fullNoteText // Store the full text for the filename
                navController.navigate(ScreenState.STATE_NOTE_EDITOR)
            }
        }
    } else {
        null
    }

    var longPressedUrl by remember {mutableStateOf<String?>(null)}
    var longPressedType by remember { mutableStateOf<Int?>(null) }

    val clipboard = LocalClipboardManager.current // aaaaaaaa, deprecated
    val dlManager = context.getSystemService(DownloadManager::class.java)

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun saveFilesInPage(extension : String, subDirectory : String? = null, filter : String = ".*") {
        val jsScript = """
            (function() {
                let links = [];
                document.querySelectorAll('a').forEach(function(anchor) {
                    if (anchor.href && anchor.href.endsWith('${extension}')) {
                        links.push(anchor.href);
                    }
                });
                return JSON.stringify(links);
            })();
        """.trimIndent()

        // 2. Execute the script in the WebView
        webViewHolder?.webView?.evaluateJavascript(jsScript) { result ->
            // 3. Handle the result
            try {
                val jsonArray = JSONArray(result.removeSurrounding("\"").replace("\\\"", "\""))

                val regFilter = Regex(filter)

                val urlList =  List<String>(jsonArray.length()) { jsonArray.getString(it)
                }.filter {
                    regFilter.matches(URLUtil.guessFileName(it, null, null))
                }

                if (urlList.isEmpty()) {
                    scope.launch { snackbarHostState.showSnackbar("No ${extension.uppercase()} links found on this page.") }
                    return@evaluateJavascript
                }

                val subPath = subDirectory?:
                    currentUrl.substring(0, currentUrl.length - (if(currentUrl.last() == '/') 1 else 0)).substringAfterLast('/')
                // 4. Enqueue all found links for download

                scope.launch { snackbarHostState.showSnackbar("Starting download of ${urlList.size} ${extension.uppercase()} files to Downl.../${subPath}") }

                urlList.forEach { fileUrl ->

                    val fileName = URLUtil.guessFileName(
                        fileUrl,
                        null,
                        null
                    )

                    if(regFilter.matches(fileName)) {
                        val request = DownloadManager.Request(fileUrl.toUri())
                            .setTitle(URLUtil.guessFileName(fileUrl, null, null))
                            .setDestinationInExternalPublicDir(
                                Environment.DIRECTORY_DOWNLOADS,
                                subPath + "/" + fileName
                            )
                            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                            .setAllowedOverMetered(true)
                            .setAllowedOverRoaming(true)
                        dlManager.enqueue(request)
                    }
                }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Error finding links: ${e.message}") }
            }
        }
    }

    LaunchedEffect(blockedUrl) {
        blockedUrl?.let {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Blocked: $it is not in the whitelist.",
                    withDismissAction = true
                )
            }
            viewModel.onBlockedUrlEventConsumed()
        }
    }

    /*LaunchedEffect(Unit) {
        if (startDestination == ScreenState.STATE_NOTE_EDITOR) {
            navController.navigate(ScreenState.STATE_NOTE_EDITOR)
        }
    }*/


    // --- FIX: Re-implementing the missing launchers ---

    // This launcher handles the result of picking a file to import.
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            importedFileUri = uri
            showImportDialog = true
        }
    }

    // This launcher handles the result of creating a file to export to.
    val fileSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            BookmarkManager.exportBookmarks(context, uri, bookmarks)
        }
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { destinationUri ->
            val bitmapToSave = generatedNoteBitmap ?: return@let
            try {
                context.contentResolver.openOutputStream(destinationUri).use { outputStream ->
                    if(outputStream != null) {
                        bitmapToSave.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                    } else {
                        scope.launch { snackbarHostState.showSnackbar("Failed to save note: No output") }
                    }
                }
                scope.launch { snackbarHostState.showSnackbar("Note saved successfully") }
            } catch (e: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Failed to save note: ${e.message}") }
            }
        }
        generatedNoteBitmap = null
    }

    generatedNoteBitmap?.let { bitmap ->
        NoteImageDialog(
            bitmap = bitmap,
            onDismissRequest = {
                generatedNoteBitmap = null
            },
            onShare = { /* ... your existing sharing logic ... */ },
            onSave = {
                val name = noteEditorText.lowercase().replace(Regex("[^\\w\n]"), "_") ?: "NOTE_${System.currentTimeMillis()}"
                if(name.length > 25) {
                    var cut = 25
                    for(i in 0 until name.length) {
                        val c = name[i]
                        if(i >= 25 && i <= 30 && c == '_') {
                            cut = i - 1
                        }
                    }
                    name.substring(0, cut)
                }
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/png"
                    putExtra(Intent.EXTRA_TITLE, "${name}.png")
                }
                saveFileLauncher.launch(intent)
            }
        )
    }
    // --- Dialog Logic Section ---
    if(showUrlDialog) {
        UrlDialog(
            initialUrl = currentUrl,
            onDismissRequest = {
                showUrlDialog = false
            },
            onUrlSubmit = {
                val uri = it.toUri()
                var url = uri.toString()

                if(url[0] == ':') {
                    val cmd = url.substring(1).split("/")

                    when(cmd[0]) {
                        "save","s" ->
                            if(cmd.size <= 1) {
                                scope.launch { snackbarHostState.showSnackbar("not enough. :save/<format>/<matcher:default \".*\">[/[format](/)subpath(/)in(/)dl(/)dir]")}
                            } else {
                                try {
                                    saveFilesInPage(
                                        cmd[1],
                                        if (cmd.size > 3) {
                                            cmd.slice(3..cmd.size - 1).joinToString(
                                                "/",
                                                prefix = cmd[1].uppercase() + "/"
                                            )
                                        } else {
                                            null
                                        },
                                        if (cmd[2] == "") ".*" else cmd[2]
                                    )
                                } catch (e : Exception) {
                                    scope.launch { snackbarHostState.showSnackbar("Error saving files: ${e.message}") }
                                }
                            }
                        "reload", "r" -> webViewHolder?.webView?.reload() // encapsulate
                        "quit" -> (context as Activity).finish()
                        else -> scope.launch { snackbarHostState.showSnackbar("unknown: ${cmd}") }
                    }
                    return@UrlDialog
                }

                if(uri.host == "localhost") {

                } else if(uri.scheme == "http") {
                    url = url.replace(Regex("^http://"), "https://")
                } else if (uri.scheme == null) {
                    url = "https://${url}"
                }

                viewModel.loadUrl(url)
            })
    }
    // 1. Logic for the Import Option Dialog
    if (showImportDialog && importedFileUri != null) {
        ImportOptionDialog(
            onDismissRequest = { showImportDialog = false },
            onConfirm = { importMode ->
                val importedBookmarks = BookmarkManager.importBookmarks(context, importedFileUri!!)
                viewModel.onBookmarksImported(importedBookmarks, importMode)
                showImportDialog = false
                importedFileUri = null
            }
        )
    }

    // 2. Logic for the Add/Edit Bookmark Dialog
    val isBMDialogShown = showAddBookmarkDialog || bookmarkToEdit != null

    if (isBMDialogShown) {
        val bookmarkToProcess = bookmarkToEdit ?: Bookmark(
            title = webViewHolder?.webView?.title ?: "Unknown Title",
            url = webViewHolder?.webView?.url ?: "",
            tag = tags.firstOrNull()?.name ?: GENERAL_TAG_NAME
        )

        AddBookmarkDialog(
            initialTitle = bookmarkToProcess.title,
            initialUrl = bookmarkToProcess.url,
            initialTag = bookmarkToProcess.tag,
            availableTags = tags,
            onDismissRequest = {
                showAddBookmarkDialog = false
                bookmarkToEdit = null
            },
            onConfirm = { title, url, tag ->
                if (bookmarkToEdit != null && bookmarks.any { it.url == bookmarkToEdit!!.url }) {
                    viewModel.editBookmark(bookmarkToEdit!!.url, title, url, tag)
                } else {
                    viewModel.addBookmark(title, url, tag)
                }
                showAddBookmarkDialog = false
                bookmarkToEdit = null
            }
        )
    }



    // 3. Logic for the Delete Tag Dialog
    tagToDelete?.let { tag ->
        DeleteTagDialog(
            tagName = tag.name,
            onDismissRequest = { tagToDelete = null },
            onConfirm = {
                if(selectedTag == tag) selectedTag = null
                viewModel.deleteTag(tag)
                tagToDelete = null
            }
        )
    }

    if(longPressedUrl != null)  {
        val isImage = longPressedType == WebView.HitTestResult.IMAGE_TYPE

        LinkLongPressDialog(
            url = longPressedUrl!!,
            onDismissRequest = {
                longPressedUrl = null
                longPressedType = null
            },
            bookmarkEnabled = !isImage,
            copyEnabled = !isImage,
            onCopyLink = {
                clipboard.setText(AnnotatedString(longPressedUrl!!))
                scope.launch {
                    snackbarHostState.showSnackbar("Link copied to clipboard")
                }
            },
            onShareLink = {
                val i = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, longPressedUrl)
                }
                context.startActivity(Intent.createChooser(i, "Share Link"))
            },
            onSaveLink = {
                val urlToDownload = longPressedUrl!!
            val urlUri = urlToDownload.toUri()
            val fileName = urlUri.lastPathSegment?:urlUri.host?:URLUtil.guessFileName(urlToDownload, null, "text/plain")

            try {
                val request = DownloadManager.Request(urlUri)
                    .setTitle("Downloading $fileName")
                    .setDescription(urlToDownload)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        fileName
                    )

                val queue = dlManager.enqueue(request)
            } catch(e : Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar("Download failed: ${e.message}")
                }
            }
            },
            onBookmarkLink = {
                var substitute = longPressedUrl!!.removeSuffix("/").substringAfterLast("/")
                if(substitute == "") {
                    substitute = longPressedUrl!!.toUri().host?: ""
                }

                bookmarkToEdit = Bookmark(
                    substitute,
                    longPressedUrl!!,
                    GENERAL_TAG_NAME
                )

                showAddBookmarkDialog = true
            },
            onOpenLink = {
                viewModel.loadUrl(longPressedUrl!!)
            }
        )
    }

    // --- UI Section ---

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            val topAppBarColors = TopAppBarDefaults.topAppBarColors(
                containerColor = toolbarColor ?: TopAppBarDefaults.topAppBarColors().containerColor,
                titleContentColor = if (toolbarColor != null) Color.White else TopAppBarDefaults.topAppBarColors().titleContentColor,
                actionIconContentColor = if (toolbarColor != null) Color.White else TopAppBarDefaults.topAppBarColors().actionIconContentColor,
                navigationIconContentColor = if (toolbarColor != null) Color.White else TopAppBarDefaults.topAppBarColors().navigationIconContentColor
            )

            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = when(currentRoute) {
                                ScreenState.STATE_BOOKMARKS -> "Bookmarks"
                                ScreenState.STATE_NOTE_EDITOR -> "Make Note"
                                else -> titleWebpage
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable(true) {
                                if (currentRoute == ScreenState.STATE_WEBVIEW) {
                                    showUrlDialog = true
                                }
                            }
                        )
                    },
                    colors = if(currentRoute == ScreenState.STATE_WEBVIEW) topAppBarColors else  TopAppBarDefaults.topAppBarColors(),
                    navigationIcon = {
                        IconButton(onClick = {
                            if (navController.previousBackStackEntry != null) {
                                navController.popBackStack()
                            } else if (webViewHolder?.webView?.canGoBack() == true) {
                                webViewHolder.webView.goBack()
                            } else {
                                (context as? Activity)?.finish()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (currentRoute == ScreenState.STATE_BOOKMARKS) {
                            selectedTag?.let {
                                IconButton(onClick = {
                                    tagToDelete = it
                                }) {
                                    Icon(Icons.Default.Close, "Delete Tag")
                                }
                            }
                        }

                        if (currentRoute == ScreenState.STATE_WEBVIEW) {
                            IconButton(onClick = {
                                webViewHolder?.webView?.reload()
                                navController.popBackStack()
                            }) {
                                Icon(Icons.Default.Refresh, "Refresh")
                            }

                            DropdownMenu(showDropdownMenu, onDismissRequest = { showDropdownMenu = false } ) {
                                if (webViewHolder?.webView?.canGoForward() == true) {
                                    DropdownMenuItem  (
                                        leadingIcon = { Icon(Icons.AutoMirrored.Default.ArrowForward, "Forward") },
                                        text = { Text("Go Forward") },
                                        onClick = { webViewHolder.webView.goForward()}
                                    )
                                }

                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Default.Bookmark, "Bookmarks") },
                                    text = { Text("Show bookmarks") },
                                    onClick = {
                                        scope.launch {
                                            delay(500)
                                            navController.navigate(ScreenState.STATE_BOOKMARKS)
                                        }
                                    }
                                )

                            }
                        }

                        if (currentRoute == ScreenState.STATE_NOTE_EDITOR) {
                            IconButton(onClick = {
                                // Get the painters and density in the current composable scope.
                                val background = noteEditorBackground

                                if (background != null) {
                                    val textColor = if (background.darkOnLight) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                                    val bitmap = TextToBitmapGenerator.create(
                                        htmlText = parseSimpleMarkdownToHtml(noteEditorText),
                                        textSize = noteEditorTextSize,
                                        textColor = textColor,
                                        drawBackground = { bmp, canvas -> // Receive bmp and canvas
                                            val painter = when (background.id) {
                                                "quote" -> painters.getOrNull(0)
                                                else -> null
                                            }
                                            background.draw(bmp, canvas, painter, densityForEditor)
                                        }
                                    )
                                    generatedNoteBitmap = bitmap
                                }
                                if(startDestination != ScreenState.STATE_NOTE_EDITOR) navController.popBackStack()
                            }) {
                                Icon(Icons.Default.Check, "Close")
                            }
                        }
                    }
                )
                if (loadingProgress < 100 && currentRoute == ScreenState.STATE_WEBVIEW) {
                    LinearProgressIndicator(progress = { loadingProgress / 100f }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        // --- NEW: Add the FloatingActionButton ---
        floatingActionButton = {
            // Only show the FAB on the WebView screen
            if (currentRoute == ScreenState.STATE_WEBVIEW && wtShareUrl != null) {
                FloatingActionButton(
                    onClick = {
                        try {
                            // 3. Create an ACTION_VIEW intent with the special URL
                            if(wtShareUrl != null) {
                                val intent = Intent(Intent.ACTION_VIEW, wtShareUrl!!.toUri())
                                intent.setPackage(PKGJWLIBRARY)
                                context.startActivity(intent)
                            }
                        } catch (e: Exception) {
                            scope.launch { snackbarHostState.showSnackbar("Could not open link: ${e.message}") }
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Default.OpenInNew, contentDescription = "Open Special Link")
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(ScreenState.STATE_WEBVIEW) {
                if (webViewHolder != null) {
                    // LAGGING
                    var isRefreshing by remember { mutableStateOf(false) }
                    PullToRefreshBox(
                        onRefresh = {
                            isRefreshing = true
                            webViewHolder.webView.reload()
                            scope.launch {
                                delay(200)
                                isRefreshing = false
                            }
                        },
                        isRefreshing = isRefreshing
                    ) {
                        Spacer(Modifier.height(2.dp))
                        WebViewComponent(
                            webView = webViewHolder.webView,
                            url = currentUrl,
                            whitelistedDomains = viewModel.whitelistedDomains,
                            onProgressChanged = { progress ->
                                loadingProgress = progress
                                if (progress > 80) {
                                    if (!checkedShareLink) {
                                        val jsScript = """
                                (function() {
                                    var shareUrl = document.getElementById('shareBaseUrl');
                                    if (shareUrl) {
                                        return shareUrl.value; // Return the href attribute
                                    }
                                    return null; // Return null if not found
                                })();
                            """.trimIndent()

                                        // 2. Execute the script
                                        webViewHolder.webView.evaluateJavascript(jsScript) { result ->
                                            val hasLibrary = context.packageManager.getPackageInfo(PKGJWLIBRARY,
                                                PackageManager.GET_GIDS) != null
                                            result?.removeSurrounding("\"").let {
                                                if (it != null && it != "null" && hasLibrary ) {
                                                    wtShareUrl = it
                                                }
                                            }

                                        }
                                        checkedShareLink = true
                                    }
                                } else {
                                    checkedShareLink = false
                                    wtShareUrl = null
                                }
                            },
                            onTitleChanged = { titleWebpage = it },
                            onUrlChanged = { newUrl -> viewModel.loadUrl(newUrl) },
                            onFaviconReceive = { favicon ->
                                viewModel.updateToolbarColorFromFavicon(
                                    favicon
                                )
                            },
                            onUrlRequested = { url ->
                                !viewModel.checkUrlInWhitelist(url)
                            },
                            onLongClick = { url, type ->
                                longPressedUrl = url
                                longPressedType = type
                            },
                            onDownloadRequest = { downloadUrl, userAgent, contentDisposition, mimetype, contentLength ->
                                val request = DownloadManager.Request(Uri.parse(downloadUrl))
                                    .setTitle(
                                        URLUtil.guessFileName(
                                            downloadUrl,
                                            contentDisposition,
                                            mimetype
                                        )
                                    )
                                    .addRequestHeader("User-Agent", userAgent)
                                    .addRequestHeader(
                                        "Cookie",
                                        android.webkit.CookieManager.getInstance()
                                            .getCookie(downloadUrl)
                                    )
                                    .setDestinationInExternalPublicDir(
                                        Environment.DIRECTORY_DOWNLOADS,
                                        URLUtil.guessFileName(downloadUrl, contentDisposition, mimetype)
                                    )
                                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    .setAllowedOverMetered(true)
                                    .setAllowedOverRoaming(true)
                                dlManager.enqueue(request)
                                scope.launch { snackbarHostState.showSnackbar("Download started...") }
                            },
                            modifier = Modifier.fillMaxSize()
                            // modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState(), enabled = true)
                        )
                    }
                }
            }
            composable(ScreenState.STATE_BOOKMARKS) {
                BookmarkScreen(
                    bookmarks = bookmarks,
                    tags = tags,
                    selectedTag = selectedTag,
                    onBookmarkClicked = { bookmark ->
                        viewModel.loadUrl(bookmark.url)
                        navController.popBackStack()
                    },
                    onDeleteBookmark = { viewModel.removeBookmark(it) },
                    onEditBookmark = { bookmarkToEdit = it },
                    onSelectTag = { selectedTag = it },
                    onImportClicked = { BookmarkManager.launchFilePicker(filePickerLauncher) },
                    onExportClicked = { BookmarkManager.launchFileSaver(fileSaverLauncher) }
                )
            }
            composable(ScreenState.STATE_NOTE_EDITOR) {
                NoteEditorScreen (
                    initialText = noteEditorText,
                    initialBackground = noteEditorBackground,
                    initialTextSize = noteEditorTextSize,
                    onTextChange = { noteEditorText = it },
                    onSelectedBackground = { noteEditorBackground = it },
                    onTextSizeChange = { noteEditorTextSize = it }
                )
            }
        }
    }

    BackHandler {
        if (navController.currentDestination?.route == ScreenState.STATE_BOOKMARKS) {
            navController.popBackStack()
        } else if (webViewHolder?.webView?.canGoBack() == true) {
            webViewHolder.webView.goBack()
        } else {
            (context as? Activity)?.finish()
        }
    }
}
