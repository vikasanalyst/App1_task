package org.tasks.http

import android.content.Context
import com.franmontiel.persistentcookiejar.persistence.SharedPrefsCookiePersistor
import okhttp3.OkHttpClient
import org.tasks.caldav.TasksCookieJar

open class AndroidOkHttpClientFactory(
    protected val context: Context,
    private val userAgent: String,
) : OkHttpClientFactory {

    override suspend fun newClient(
        foreground: Boolean,
        cookieKey: String?,
        block: (OkHttpClient.Builder) -> Unit,
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(true)
            .addInterceptor(UserAgentInterceptor(userAgent))
            .cookieJar(TasksCookieJar(persistor = cookiePersistor(cookieKey)))

        block(builder)

        return builder.build()
    }

    private fun cookiePersistor(key: String?) = SharedPrefsCookiePersistor(
        context.getSharedPreferences(
            "CookiePersistence${key?.let { "_$it" } ?: ""}",
            Context.MODE_PRIVATE,
        )
    )
}
