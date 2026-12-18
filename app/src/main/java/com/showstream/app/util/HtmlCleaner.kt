package com.showstream.app.util

/**
 * El campo "summary" de TV Maze viene con HTML, por ejemplo "<p><b>Under the Dome</b> is...</p>".
 * Quitamos las etiquetas y traducimos las entidades más comunes (&amp; → &) para mostrar texto limpio.
 * Es Kotlin puro (sin clases de Android), así se puede probar con un test unitario normal.
 */
object HtmlCleaner {

    private val paragraphEnd = Regex("(?i)</p>|<br\\s*/?>")
    private val tag = Regex("<[^>]*>")
    private val spaces = Regex("[ \\t]+")
    private val manyNewLines = Regex("\\n{3,}")

    fun clean(html: String): String {
        return html
            .replace(paragraphEnd, "\n\n")   // separamos párrafos
            .replace(tag, "")                 // fuera el resto de etiquetas
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")            // la última, para no decodificar dos veces
            .replace(spaces, " ")
            .lines()
            .joinToString("\n") { it.trim() }
            .replace(manyNewLines, "\n\n")
            .trim()
    }
}
