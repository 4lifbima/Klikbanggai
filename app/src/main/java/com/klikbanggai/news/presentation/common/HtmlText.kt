package com.klikbanggai.news.presentation.common

import android.graphics.Typeface
import android.text.Html
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

@Composable
fun HtmlText(
    html: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    linkColor: Color = MaterialTheme.colorScheme.primary
) {
    val uriHandler = LocalUriHandler.current

    val annotatedString = remember(html) {
        htmlToAnnotatedString(html, color, linkColor)
    }

    ClickableText(
        text = annotatedString,
        modifier = modifier.fillMaxWidth(),
        style = style.copy(color = color),
        onClick = { offset ->
            annotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                .firstOrNull()?.let { annotation ->
                    try {
                        uriHandler.openUri(annotation.item)
                    } catch (e: Exception) {
                        // Handle invalid URLs gracefully
                    }
                }
        }
    )
}

private fun htmlToAnnotatedString(
    html: String,
    textColor: Color,
    linkColor: Color
): AnnotatedString {
    // Clean up the HTML
    val cleanHtml = html
        .replace("\\n", "\n")
        .replace("\\t", "\t")
        .replace("\\/", "/")
        .replace("&#8217;", "'")
        .replace("&#8216;", "'")
        .replace("&#8220;", "\"")
        .replace("&#8221;", "\"")
        .replace("&#8211;", "–")
        .replace("&#8212;", "—")
        .replace("&nbsp;", " ")
        .replace("<br>", "\n")
        .replace("<br/>", "\n")
        .replace("<br />", "\n")
        .replace("</p>", "\n\n")
        .replace("<p>", "")
        .replace(Regex("<p[^>]*>"), "")

    val spanned: Spanned = Html.fromHtml(cleanHtml, Html.FROM_HTML_MODE_COMPACT)

    return buildAnnotatedString {
        val text = spanned.toString().trim()
        append(text)

        // Apply spans from HTML
        spanned.getSpans(0, spanned.length, Any::class.java).forEach { span ->
            val start = spanned.getSpanStart(span)
            val end = spanned.getSpanEnd(span)

            if (start >= 0 && end <= text.length && start < end) {
                when (span) {
                    is StyleSpan -> {
                        when (span.style) {
                            Typeface.BOLD -> addStyle(
                                style = SpanStyle(fontWeight = FontWeight.Bold),
                                start = start,
                                end = end
                            )
                            Typeface.ITALIC -> addStyle(
                                style = SpanStyle(fontStyle = FontStyle.Italic),
                                start = start,
                                end = end
                            )
                            Typeface.BOLD_ITALIC -> addStyle(
                                style = SpanStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic
                                ),
                                start = start,
                                end = end
                            )
                        }
                    }
                    is UnderlineSpan -> addStyle(
                        style = SpanStyle(textDecoration = TextDecoration.Underline),
                        start = start,
                        end = end
                    )
                    is ForegroundColorSpan -> addStyle(
                        style = SpanStyle(color = Color(span.foregroundColor)),
                        start = start,
                        end = end
                    )
                    is android.text.style.URLSpan -> {
                        addStyle(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline
                            ),
                            start = start,
                            end = end
                        )
                        addStringAnnotation(
                            tag = "URL",
                            annotation = span.url,
                            start = start,
                            end = end
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleHtmlText(
    html: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE
) {
    val cleanText = remember(html) {
        Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .trim()
            .replace(Regex("\\n{3,}"), "\n\n")
    }

    androidx.compose.material3.Text(
        text = cleanText,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines
    )
}
