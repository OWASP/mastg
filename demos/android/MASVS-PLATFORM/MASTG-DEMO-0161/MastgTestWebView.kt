package org.owasp.mastestapp

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebView

// Intentionally insecure MASTG demo: a WebView that registers a native
// JavaScript bridge and then loads REMOTE (untrusted) content. Do not use in production.
class MastgTest(private val context: Context) {

    // Bridge exposed to any JavaScript running in the WebView, including the
    // remotely-loaded page and anything injected into it.
    class AccountBridge(private val context: Context) {
        @JavascriptInterface
        fun getSessionToken(): String {
            val prefs = context.getSharedPreferences("account_demo_prefs", Context.MODE_PRIVATE)
            return prefs.getString("jwt", "") ?: ""
        }

        @JavascriptInterface
        fun setRecoveryEmail(email: String) {
            context.getSharedPreferences("account_demo_prefs", Context.MODE_PRIVATE)
                .edit()
                .putString("recovery_email", email)
                .apply()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun mastgTest(webView: WebView): String {
        seedDemoSessionData()

        webView.settings.javaScriptEnabled = true
        webView.addJavascriptInterface(AccountBridge(context), "MASBridge")

        // The WebView loads content from a remote origin the app does not control.
        // Any script served by (or injected into) that page can call MASBridge.*
        webView.loadUrl("https://promo.example.com/account/welcome.html")

        return "WebView bridge exposed to remote content"
    }

    private fun seedDemoSessionData() {
        context.getSharedPreferences("account_demo_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("jwt", "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtYXMtZGVtbyJ9.sig")
            .apply()
    }
}
