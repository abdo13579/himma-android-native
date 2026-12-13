package com.himma.app.features.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class BulletItem(val text: String) : MdBlock
    data class NumberedItem(val number: String, val text: String) : MdBlock
    data class CodeBlock(val code: String) : MdBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MdBlock
}

@Composable
internal fun AiMarkdownText(
    markdown: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
    val baseStyle = MaterialTheme.typography.bodyMedium.copy(color = color)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    val headingStyle = when (block.level) {
                        1 -> MaterialTheme.typography.titleMedium
                        2 -> MaterialTheme.typography.titleSmall
                        else -> MaterialTheme.typography.labelLarge
                    }.copy(color = color, fontWeight = FontWeight.Bold)
                    Text(
                        text = parseInlineMarkdown(block.text, codeBg),
                        style = headingStyle,
                    )
                }
                is MdBlock.Paragraph -> {
                    Text(
                        text = parseInlineMarkdown(block.text, codeBg),
                        style = baseStyle,
                    )
                }
                is MdBlock.BulletItem -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "•", style = baseStyle.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = parseInlineMarkdown(block.text, codeBg),
                            style = baseStyle,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                is MdBlock.NumberedItem -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "${block.number}.",
                            style = baseStyle.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Text(
                            text = parseInlineMarkdown(block.text, codeBg),
                            style = baseStyle,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                is MdBlock.CodeBlock -> {
                    Surface(
                        color = codeBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = block.code,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = color,
                            ),
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(10.dp),
                        )
                    }
                }
                is MdBlock.Table -> {
                    MarkdownTable(
                        headers = block.headers,
                        rows = block.rows,
                        baseStyle = baseStyle,
                        codeBg = codeBg,
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownTable(
    headers: List<String>,
    rows: List<List<String>>,
    baseStyle: TextStyle,
    codeBg: Color,
) {
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val headerBg = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f)
    val colCount = maxOf(headers.size, rows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .border(1.dp, borderColor, RoundedCornerShape(8.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(vertical = 6.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (c in 0 until colCount) {
                    Text(
                        text = parseInlineMarkdown(headers.getOrElse(c) { "" }, codeBg),
                        style = baseStyle.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.width(100.dp),
                    )
                }
            }
            rows.forEach { row ->
                HorizontalDivider(color = borderColor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (c in 0 until colCount) {
                        Text(
                            text = parseInlineMarkdown(row.getOrElse(c) { "" }, codeBg),
                            style = baseStyle,
                            modifier = Modifier.width(100.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun parseMarkdownBlocks(raw: String): List<MdBlock> {
    val lines = raw.replace("\r\n", "\n").lines()
    val blocks = mutableListOf<MdBlock>()
    val paragraphLines = mutableListOf<String>()
    var i = 0

    fun flushParagraph() {
        if (paragraphLines.isNotEmpty()) {
            blocks += MdBlock.Paragraph(paragraphLines.joinToString("\n"))
            paragraphLines.clear()
        }
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        if (trimmed.startsWith("```")) {
            flushParagraph()
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines += lines[i]
                i++
            }
            blocks += MdBlock.CodeBlock(codeLines.joinToString("\n"))
            i++
            continue
        }

        if (trimmed.isEmpty()) {
            flushParagraph()
            i++
            continue
        }

        if (trimmed.startsWith("|") && i + 1 < lines.size && isTableSeparator(lines[i + 1])) {
            flushParagraph()
            val headers = splitTableRow(trimmed)
            i += 2
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().startsWith("|")) {
                rows += splitTableRow(lines[i].trim())
                i++
            }
            blocks += MdBlock.Table(headers = headers, rows = rows)
            continue
        }

        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            flushParagraph()
            blocks += MdBlock.Heading(
                level = headingMatch.groupValues[1].length.coerceIn(1, 3),
                text = headingMatch.groupValues[2].trim(),
            )
            i++
            continue
        }

        val bulletMatch = BULLET_REGEX.matchEntire(trimmed)
        if (bulletMatch != null) {
            flushParagraph()
            blocks += MdBlock.BulletItem(bulletMatch.groupValues[1].trim())
            i++
            continue
        }

        val numberedMatch = NUMBERED_REGEX.matchEntire(trimmed)
        if (numberedMatch != null) {
            flushParagraph()
            blocks += MdBlock.NumberedItem(
                number = numberedMatch.groupValues[1],
                text = numberedMatch.groupValues[2].trim(),
            )
            i++
            continue
        }

        paragraphLines += line
        i++
    }
    flushParagraph()
    return blocks
}

private fun isTableSeparator(line: String): Boolean {
    val trimmed = line.trim()
    return trimmed.startsWith("|") && trimmed.contains("-") &&
        trimmed.all { it == '|' || it == '-' || it == ':' || it == ' ' }
}

private fun splitTableRow(line: String): List<String> {
    return line.trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
}

private fun parseInlineMarkdown(text: String, codeBg: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        append(text.substring(i + 2, end))
                        pop()
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text.startsWith("`", i) -> {
                    val end = text.indexOf('`', i + 1)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg))
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text.startsWith("*", i) && !text.startsWith("**", i) -> {
                    val end = text.indexOf('*', i + 1)
                    if (end != -1) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        append(text.substring(i + 1, end))
                        pop()
                        i = end + 1
                    } else {
                        append(text[i])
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

private val HEADING_REGEX = Regex("^(#{1,3})\\s+(.+)$")
private val BULLET_REGEX = Regex("^[-*•]\\s+(.+)$")
private val NUMBERED_REGEX = Regex("^(\\d+)[.)]\\s+(.+)$")
