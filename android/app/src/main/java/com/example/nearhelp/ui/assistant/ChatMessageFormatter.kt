package com.example.nearhelp.ui.assistant

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

sealed interface ChatTextBlock {
    data class Heading(val text: String) : ChatTextBlock
    data class Paragraph(val text: String) : ChatTextBlock
    data class BulletItem(val text: String) : ChatTextBlock
    data class NumberedItem(val number: String, val text: String) : ChatTextBlock
}

data class ParsedChatMessage(
    val blocks: List<ChatTextBlock>,
    val inlineSources: List<String>,
)

private val SOURCE_TAG_REGEX = Regex("""\[Source:\s*([^\]]+)\]""", RegexOption.IGNORE_CASE)
private val HEADING_REGEX = Regex("""^\s*#{1,3}\s+(.+)$""")
private val NUMBERED_REGEX = Regex("""^\s*(\d+)[.)]\s+(.+)$""")
private val BULLET_REGEX = Regex("""^\s*[-*•]\s+(.+)$""")

/**
 * Parses an AI or user chat message into structured blocks (headings, paragraphs, lists) and
 * extracts trailing or inline `[Source: ...]` tags so they can be shown as compact chips.
 */
fun parseChatMessage(rawText: String, extractSources: Boolean = true): ParsedChatMessage {
    val sources = mutableListOf<String>()
    val cleanedText = if (extractSources) {
        SOURCE_TAG_REGEX.replace(rawText) { match ->
            match.groupValues[1]
                .split("•")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { src -> if (src !in sources) sources.add(src) }
            ""
        }.trim()
    } else {
        rawText.trim()
    }

    if (cleanedText.isEmpty()) {
        return ParsedChatMessage(emptyList(), sources)
    }

    val lines = cleanedText.lines()
    val blocks = mutableListOf<ChatTextBlock>()
    val paragraphBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            blocks.add(ChatTextBlock.Paragraph(paragraphBuffer.joinToString("\n")))
            paragraphBuffer.clear()
        }
    }

    for (index in lines.indices) {
        val rawLine = lines[index]
        val trimmed = rawLine.trim()
        if (trimmed.isEmpty()) {
            flushParagraph()
            continue
        }

        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            flushParagraph()
            blocks.add(ChatTextBlock.Heading(headingMatch.groupValues[1].trim()))
            continue
        }

        val numberedMatch = NUMBERED_REGEX.matchEntire(trimmed)
        if (numberedMatch != null) {
            flushParagraph()
            blocks.add(ChatTextBlock.NumberedItem(numberedMatch.groupValues[1], numberedMatch.groupValues[2].trim()))
            continue
        }

        val bulletMatch = BULLET_REGEX.matchEntire(trimmed)
        if (bulletMatch != null) {
            flushParagraph()
            blocks.add(ChatTextBlock.BulletItem(bulletMatch.groupValues[1].trim()))
            continue
        }

        // Treat a short standalone line ending in ":" right before a blank line or list as a heading.
        val nextNonEmpty = lines.drop(index + 1).firstOrNull { it.isNotBlank() }?.trim()
        val followedByList = nextNonEmpty != null &&
            (NUMBERED_REGEX.matches(nextNonEmpty) || BULLET_REGEX.matches(nextNonEmpty))
        val isStandaloneTitle = paragraphBuffer.isEmpty() &&
            trimmed.endsWith(":") &&
            trimmed.length <= 72 &&
            followedByList
        if (isStandaloneTitle) {
            blocks.add(ChatTextBlock.Heading(trimmed.removeSuffix(":").trim()))
            continue
        }

        paragraphBuffer.add(trimmed)
    }
    flushParagraph()

    return ParsedChatMessage(blocks, sources)
}

/**
 * Formats inline markdown (`**bold**`, `__bold__`, `*italic*`, `` `code` ``) into an
 * [AnnotatedString] without dropping text on unmatched markers.
 */
fun formatInlineMarkdown(text: String, codeBackground: Color = Color.Unspecified): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(formatInlineMarkdown(text.substring(i + 2, end), codeBackground))
                        }
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                text.startsWith("__", i) -> {
                    val end = text.indexOf("__", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(formatInlineMarkdown(text.substring(i + 2, end), codeBackground))
                        }
                        i = end + 2
                    } else {
                        append("__")
                        i += 2
                    }
                }
                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end != -1 && end > i + 1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = codeBackground
                            )
                        ) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append('`')
                        i++
                    }
                }
                text[i] == '*' && !text.startsWith("**", i) -> {
                    val end = findClosingSingleStar(text, i + 1)
                    if (end != -1 && end > i + 1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(formatInlineMarkdown(text.substring(i + 1, end), codeBackground))
                        }
                        i = end + 1
                    } else {
                        append('*')
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}

private fun findClosingSingleStar(text: String, start: Int): Int {
    var idx = start
    while (idx < text.length) {
        if (text[idx] == '*') {
            val prevIsStar = idx > 0 && text[idx - 1] == '*'
            val nextIsStar = idx + 1 < text.length && text[idx + 1] == '*'
            if (!prevIsStar && !nextIsStar) return idx
        }
        idx++
    }
    return -1
}

/**
 * Formats a list item so a leading `Label: description` prefix gets subtle semi-bold emphasis
 * if it isn't already explicitly formatted with markdown.
 */
fun formatListItemText(text: String, codeBackground: Color = Color.Unspecified): AnnotatedString {
    val colonIdx = text.indexOf(':')
    if (colonIdx in 1..28) {
        val prefix = text.substring(0, colonIdx)
        val hasMarkers = prefix.contains('*') || prefix.contains('`') || prefix.contains('_')
        val wordCount = prefix.trim().split(Regex("\\s+")).size
        if (!hasMarkers && wordCount <= 4 && !prefix.contains("http", ignoreCase = true)) {
            return buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                    append(prefix)
                    append(':')
                }
                append(formatInlineMarkdown(text.substring(colonIdx + 1), codeBackground))
            }
        }
    }
    return formatInlineMarkdown(text, codeBackground)
}
