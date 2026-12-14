package com.example.nearhelp.ui.assistant

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatMessageFormatterTest {

    @Test
    fun parseChatMessage_extractsInlineSourcesAndStructuresTitleAndSteps() {
        val raw = """
            👃 Epistaxis / Nosebleed Protocol:

            1. Sit upright and lean slightly FORWARD.
            2. Pinch the soft part of the nose firmly for 10–15 minutes.

            [Source: British Red Cross • NHS Epistaxis Protocol]
        """.trimIndent()

        val parsed = parseChatMessage(raw)

        assertEquals(
            listOf(
                ChatTextBlock.Heading("👃 Epistaxis / Nosebleed Protocol"),
                ChatTextBlock.NumberedItem("1", "Sit upright and lean slightly FORWARD."),
                ChatTextBlock.NumberedItem("2", "Pinch the soft part of the nose firmly for 10–15 minutes."),
            ),
            parsed.blocks,
        )
        assertEquals(listOf("British Red Cross", "NHS Epistaxis Protocol"), parsed.inlineSources)
    }

    @Test
    fun parseChatMessage_handlesMarkdownHeadingsBulletsAndParagraphs() {
        val raw = """
            ### Immediate Steps
            Apply **firm pressure** immediately.
            - Rest: Stop activity right away.
            * Keep the limb elevated.
        """.trimIndent()

        val parsed = parseChatMessage(raw)

        assertEquals(
            listOf(
                ChatTextBlock.Heading("Immediate Steps"),
                ChatTextBlock.Paragraph("Apply **firm pressure** immediately."),
                ChatTextBlock.BulletItem("Rest: Stop activity right away."),
                ChatTextBlock.BulletItem("Keep the limb elevated."),
            ),
            parsed.blocks,
        )
    }

    @Test
    fun formatInlineMarkdown_parsesBoldItalicAndHandlesUnclosedMarkers() {
        val formatted = formatInlineMarkdown("Apply **firm pressure** and *stay calm* with **unclosed")
        assertEquals("Apply firm pressure and stay calm with **unclosed", formatted.text)
        assertTrue(formatted.spanStyles.any { it.item.fontWeight == FontWeight.SemiBold })
        assertTrue(formatted.spanStyles.any { it.item.fontStyle == FontStyle.Italic })
    }

    @Test
    fun formatListItemText_boldsShortLabelPrefixBeforeColon() {
        val formatted = formatListItemText("Rest: Stop activity immediately.")
        assertEquals("Rest: Stop activity immediately.", formatted.text)
        val boldSpan = formatted.spanStyles.firstOrNull { it.item.fontWeight == FontWeight.SemiBold }
        assertEquals(0, boldSpan?.start)
        assertEquals(5, boldSpan?.end)
    }
}
