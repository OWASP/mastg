#!/bin/bash

# Run semgrep to list the declared dangerous permissions and the code that requests and resets them
NO_COLOR=true semgrep -c ../../../../rules/mastg-android-dangerous-app-permissions.yaml -c ../../../../rules/mastg-android-unused-permission-reset.yml ./AndroidManifest_reversed.xml ./MastgTest_reversed.java --text > output.txt
