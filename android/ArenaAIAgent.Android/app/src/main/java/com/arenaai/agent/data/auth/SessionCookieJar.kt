package com.arenaai.agent.data.auth

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/// Session-Cookie (SPEC §3.3). Login läuft in Custom Tab/WebView (SPEC §3.2);
/// Cookies werden danach hier synchronisiert. Cloudflare/Turnstile nicht umgehen.
object SessionCookieJar : CookieJar {
    private val store = mutableMapOf<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        store.getOrPut(url.host) { mutableListOf() }.addAll(cookies)
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host].orEmpty()

    fun clear() = store.clear()
}