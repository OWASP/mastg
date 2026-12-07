#!/bin/bash
opengrep -c ../../../../rules/mastg-android-webview-safebrowsing.yml ./AndroidManifest_reversed.xml ./MastgTestWebView_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
