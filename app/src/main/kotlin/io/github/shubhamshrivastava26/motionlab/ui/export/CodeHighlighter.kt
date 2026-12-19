package io.github.shubhamshrivastava26.motionlab.ui.export

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** Colours for the tiny Kotlin highlighter. */
data class CodeColors(
    val plain: Color,
    val keyword: Color,
    val number: Color,
    val string: Color,
    val call: Color,
    val comment: Color,
)

private val KEYWORDS = setOf("import", "val", "var", "fun", "if", "else", "by", "remember")

private val TOKEN = Regex(
    """(?<comment>//[^\n]*)|(?<string>"[^"\n]*")|(?<number>\b\d+(?:\.\d+)?f?\b)|(?<word>[A-Za-z_][A-Za-z0-9_.]*)""",
)

/** Just enough highlighting for generated snippets: keywords, numbers, strings, calls and comments. */
fun highlightKotlin(code: String, colors: CodeColors): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    TOKEN.findAll(code).forEach { match ->
        if (match.range.first > cursor) {
            withStyle(SpanStyle(color = colors.plain)) { append(code.substring(cursor, match.range.first)) }
        }
        val text = match.value
        val style = when {
            match.groups["comment"] != null -> SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic)
            match.groups["string"] != null -> SpanStyle(color = colors.string)
            match.groups["number"] != null -> SpanStyle(color = colors.number)
            text in KEYWORDS -> SpanStyle(color = colors.keyword, fontWeight = FontWeight.SemiBold)
            code.getOrNull(match.range.last + 1) == '(' || code.getOrNull(match.range.last + 1) == '<' ->
                SpanStyle(color = colors.call)
            else -> SpanStyle(color = colors.plain)
        }
        withStyle(style) { append(text) }
        cursor = match.range.last + 1
    }
    if (cursor < code.length) withStyle(SpanStyle(color = colors.plain)) { append(code.substring(cursor)) }
}
