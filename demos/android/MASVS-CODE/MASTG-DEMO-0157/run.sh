#!/bin/bash
opengrep -c ../../../../rules/mastg-android-webview-url-handlers.yml ./MastgTestWebView_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
