package org.owasp.mastestapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

public final class MastgTest {
    private final Context context;

    public MastgTest(Context context) {
        this.context = context;
    }

    public static final class AccountBridge {
        private final Context context;

        public AccountBridge(Context context) {
            this.context = context;
        }

        @JavascriptInterface
        public final String getSessionToken() {
            SharedPreferences prefs =
                this.context.getSharedPreferences("account_demo_prefs", 0);
            String token = prefs.getString("jwt", "");
            return token != null ? token : "";
        }

        @JavascriptInterface
        public final void setRecoveryEmail(String email) {
            this.context.getSharedPreferences("account_demo_prefs", 0)
                .edit()
                .putString("recovery_email", email)
                .apply();
        }
    }

    public final String mastgTest(WebView webView) {
        seedDemoSessionData();

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        webView.addJavascriptInterface(new AccountBridge(this.context), "MASBridge");

        webView.loadUrl("https://promo.example.com/account/welcome.html");

        return "WebView bridge exposed to remote content";
    }

    private final void seedDemoSessionData() {
        this.context.getSharedPreferences("account_demo_prefs", 0)
            .edit()
            .putString("jwt", "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJtYXMtZGVtbyJ9.sig")
            .apply();
    }
}
