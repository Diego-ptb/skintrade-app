package com.skintrades.ui.components

import android.text.Html
import android.text.method.LinkMovementMethod
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

@Composable
fun HtmlText(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    color: Int? = null // Android Color Int
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                movementMethod = LinkMovementMethod.getInstance()
            }
        },
        update = { textView ->
            textView.text = HtmlCompat.fromHtml(text, HtmlCompat.FROM_HTML_MODE_COMPACT)
            textView.maxLines = maxLines
            textView.ellipsize = android.text.TextUtils.TruncateAt.END
            if (color != null) {
                textView.setTextColor(color)
            } else {
                // Default to current text color logic if needed, or pass specific color
                // For now, let's assume black or inherit from theme if possible, but TextView defaults to black/grey
                // We might want to pass the Compose color converted to Int
            }
        }
    )
}
