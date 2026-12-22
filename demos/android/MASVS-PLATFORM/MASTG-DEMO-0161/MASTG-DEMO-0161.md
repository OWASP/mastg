---
platform: android
title: Native Bridge Reachable from Remote WebView Content
id: MASTG-DEMO-0161
code: [kotlin]
test: MASTG-TEST-0334
---

## Sample

The following sample registers a native JavaScript bridge (`MASBridge`) on a `WebView` that has JavaScript enabled, exposing methods that return a session token and update a recovery email. Unlike a WebView that only renders app-bundled content, this WebView loads a **remote** page over the network with `loadUrl("https://...")`. Any script served by that remote origin — or injected into it (for example via a compromised server, a man-in-the-middle, or a malicious ad or iframe) — can invoke the bridged `@JavascriptInterface` methods and reach native functionality and data.

{{ MastgTestWebView.kt # MastgTestWebView_reversed.java }}

## Steps

Let's run @MASTG-TOOL-0110 with the following rule against the reversed Java code.

{{ ../../../../rules/mastg-android-webview-remote-content-bridge.yml }}

{{ run.sh }}

## Observation

The rule identifies a `WebView` that registers a native bridge via `addJavascriptInterface()` and loads remote content via `loadUrl` with an `https://` URL.

{{ output.txt }}

## Evaluation

The test fails because all three conditions in @MASTG-TEST-0334 hold:

- JavaScript is enabled (`setJavaScriptEnabled(true)`).
- A native bridge is registered (`addJavascriptInterface(AccountBridge(...), "MASBridge")`), exposing `getSessionToken()` and `setRecoveryEmail(String)`.
- The bridged methods are **reachable from untrusted content**: the WebView loads `https://promo.example.com/account/welcome.html`, a remote origin the app does not control, so any script on that page can call `MASBridge.getSessionToken()` to exfiltrate the session JWT, or `MASBridge.setRecoveryEmail(...)` to hijack account recovery.

Load only trusted, app-controlled content into a WebView that exposes a native bridge. If a bridge is required, scope it to specific origins with `WebViewCompat.addWebMessageListener()` and an `allowedOriginRules` allowlist, and do not register broad `@JavascriptInterface` methods on a WebView that renders remote or attacker-influenced content.
