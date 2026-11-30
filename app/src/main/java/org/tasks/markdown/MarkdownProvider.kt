package org.tasks.markdown

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tasks.preferences.Preferences
import javax.inject.Inject

class MarkdownProvider @Inject constructor(
    @ApplicationContext @Suppress("UNUSED_PARAMETER") private val context: Context,
    @Suppress("UNUSED_PARAMETER") private val preferences: Preferences,
) {
    fun markdown(@Suppress("UNUSED_PARAMETER") linkify: Int): Markdown = MarkdownDisabled()

    @JvmOverloads
    fun markdown(
        @Suppress("UNUSED_PARAMETER") linkify: Boolean = false,
        @Suppress("UNUSED_PARAMETER") force: Boolean = false,
    ): Markdown = MarkdownDisabled()
}