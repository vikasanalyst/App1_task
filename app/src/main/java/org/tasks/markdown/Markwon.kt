package org.tasks.markdown

import android.content.Context

@Deprecated("Markdown support removed")
fun Markwon(@Suppress("UNUSED_PARAMETER") context: Context, @Suppress("UNUSED_PARAMETER") linkify: Boolean): Markdown =
    MarkdownDisabled()