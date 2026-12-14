package com.example.nearhelp.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.example.nearhelp.R
import java.util.Locale

/**
 * Resource-backed rendering adapter for the existing Care component API. Domain values (symptom
 * IDs, profile values, status codes) remain unchanged; only their presentation is localized.
 * Unknown strings, including user messages and provider place names, are preserved verbatim.
 */
object UiTranslations {
    private data class Entry(val id: Int, val english: String, val matcher: Regex?)
    private data class Catalog(val exactIds: Map<String, Int>, val templates: List<Entry>)

    @Volatile private var cachedCatalog: Catalog? = null
    private val translationCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    private fun catalog(context: Context): Catalog = cachedCatalog ?: synchronized(this) {
        cachedCatalog ?: run {
            val english = context.applicationContext.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) })
            val array = english.resources.obtainTypedArray(R.array.ui_text_resources)
            val exactIds = HashMap<String, Int>(array.length())
            val templates = ArrayList<Entry>()
            try {
                for (index in 0 until array.length()) {
                    val id = array.getResourceId(index, 0)
                    val text = english.getString(id)
                    val segments = text.split(Regex("%\\d+\\\$s"))
                    if (segments.size == 1) {
                        exactIds[text] = id
                    } else {
                        val pattern = Regex(segments.joinToString("(.+?)") { Regex.escape(it) }, RegexOption.DOT_MATCHES_ALL)
                        templates.add(Entry(id, text, pattern))
                    }
                }
            } finally { array.recycle() }
            Catalog(exactIds, templates)
        }.also { cachedCatalog = it }
    }

    fun text(context: Context, value: String): String {
        val localeTag = context.resources.configuration.locales[0].toLanguageTag()
        if (localeTag.startsWith("en")) return value
        val cacheKey = "$localeTag\u0000$value"
        translationCache[cacheKey]?.let { return it }

        val catalog = catalog(context)
        val resolved = catalog.exactIds[value]?.let { context.getString(it) } ?: run {
            var matched: String? = null
            for (entry in catalog.templates) {
                val match = entry.matcher?.matchEntire(value) ?: continue
                val arguments = match.groupValues.drop(1).map { token -> text(context, token) }.toTypedArray()
                matched = context.getString(entry.id, *arguments)
                break
            }
            matched ?: value
        }
        if (translationCache.size > 2048) translationCache.clear()
        translationCache[cacheKey] = resolved
        return resolved
    }
}

@Composable
fun uiText(value: String): String = UiTranslations.text(LocalContext.current, value)

@Composable
fun LocalizedText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified, fontStyle: FontStyle? = null, fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null, style: TextStyle = LocalTextStyle.current) {
    androidx.compose.material3.Text(text = uiText(text), modifier = modifier, color = color, fontSize = fontSize,
        fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
        softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
}

// Legacy illustrated components use annotated brand labels. They retain their span styling.
@Composable
fun LocalizedText(text: AnnotatedString, modifier: Modifier = Modifier, color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified, fontStyle: FontStyle? = null, fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {}, style: TextStyle = LocalTextStyle.current) {
    androidx.compose.material3.Text(text = text, modifier = modifier, color = color, fontSize = fontSize,
        fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow,
        softWrap = softWrap, maxLines = maxLines, minLines = minLines, onTextLayout = onTextLayout, style = style)
}
