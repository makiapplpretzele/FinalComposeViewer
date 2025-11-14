package net.jurirariyo.finalcompsweb.utils

/**
 * A simple Markdown to HTML converter.
 * It handles bold (**text**), italics (*text* or _text_), and newlines.
 */
fun parseSimpleMarkdownToHtml(markdown: String): String {
    var html = markdown
    // Escape existing HTML tags to prevent interference
    html = html.replace("<", "&lt;").replace(">", "&gt;")

    // Handle bold text: **text** -> <b>text</b>
    // Use a non-greedy match '(.*?)' to handle multiple bolds on one line.
    html = html.replace(Regex("\\*\\*(.*?)\\*\\*")) { "<b>${it.groupValues[1]}</b>" }

    // Handle italic text: *text* -> <i>text</i>
    // This regex avoids matching the bold syntax.
    html =
        html.replace(Regex("(?<!\\*)\\*(?!\\*)(.*?)(?<!\\*)\\*(?!\\*)")) { "<i>${it.groupValues[1]}</i>" }

    // Handle italic text with underscores: _text_ -> <i>text</i>
    html = html.replace(Regex("_(.*?)_")) { "<i>${it.groupValues[1]}</i>" }

    // Convert Markdown newlines (two spaces at end of line or a blank line) to <br> tags
    // For simplicity here, we'll just convert all standard newlines.
    //html = html.replace("\n", "<br>")

    return html
}