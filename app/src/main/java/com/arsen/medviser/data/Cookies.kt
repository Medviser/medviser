package com.arsen.medviser.data

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class PersistentCookieJar : CookieJar {

    private val manager = CookieManager.getInstance()

    @Synchronized
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        cookies.forEach { cookie ->
            manager.setCookie(
                url.toString(),
                cookie.toString()
            )
        }

        manager.flush()

        android.util.Log.d(
            "MedViserCookie",
            "Saved: ${cookies.map { it.name }}"
        )
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val stored = manager.getCookie(url.toString())
            ?: return emptyList()

        android.util.Log.d(
            "MedViserCookie",
            "Available: ${stored.split(";").map { it.substringBefore("=").trim() }}"
        )

        return stored.split(";").mapNotNull { value ->
            Cookie.parse(url, value.trim())
        }
    }
}