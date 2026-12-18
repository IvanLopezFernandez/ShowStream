package com.showstream.app.util

// Limpia las etiquetas HTML y entidades básicas que trae el summary de TV Maze
object HtmlCleaner {

    private val paragraphEnd = Regex("(?i)</p>|<br\\s*/?>")
    private val tag = Regex("<[^>]*>")
    private val spaces = Regex("[ \\t]+")
    private val manyNewLines = Regex("\\n{3,}")

    fun clean(html: String): String {
        return html
            .replace(paragraphEnd, "\n\n")
            .replace(tag, "")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&") // &amp; al final para no decodificar dos veces
            .replace(spaces, " ")
            .lines()
            .joinToString("\n") { it.trim() }
            .replace(manyNewLines, "\n\n")
            .trim()
    }
}
