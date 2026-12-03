package com.arsen.medviser.data

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class PersistentCookieJar : CookieJar {

    private val manager = CookieManager.getInstance()

    @Synchronized
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        val latch = CountDownLatch(cookies.size)

        cookies.forEach { cookie ->
            manager.setCookie(url.toString(), cookie.toString()) {
                latch.countDown()
            }
        }

        if (latch.await(5, TimeUnit.SECONDS)) {
            manager.flush()
        }
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val stored = manager.getCookie(url.toString())
            ?: return emptyList()

        return stored.split(";").mapNotNull { value ->
            Cookie.parse(url, "${value.trim()}; Path=/")
        }
    }
}