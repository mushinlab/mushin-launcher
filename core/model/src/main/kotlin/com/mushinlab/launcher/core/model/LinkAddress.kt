package com.mushinlab.launcher.core.model

/** Web addresses a link widget may open: only http and https, so a link never starts another kind of intent. */
object LinkAddress {
    /** [raw] as a full http(s) address, with https added when no scheme is typed; null when it is not one. */
    fun normalize(raw: String): String? {
        val text = raw.trim()
        val full = when (text.substringBefore("://", "").lowercase()) {
            "" -> "https://$text"
            "http", "https" -> text
            else -> null
        }
        return full?.takeIf { text.isNotEmpty() && text.none(Char::isWhitespace) && validHost(host(it)) }
    }

    private fun host(url: String): String = url.substringAfter("://").substringBefore('/').substringBefore('?')
        .substringBefore('#').substringAfterLast('@').substringBefore(':')

    private fun validHost(host: String): Boolean = host.isNotEmpty() && host.none { it in FORBIDDEN }

    private const val FORBIDDEN = "\\<>\"{}|^`"
}
