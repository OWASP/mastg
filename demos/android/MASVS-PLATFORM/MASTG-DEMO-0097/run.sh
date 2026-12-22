opengrep -c ../../../../rules/mastg-android-webview-bridges.yml ./MastgTestWebView_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
