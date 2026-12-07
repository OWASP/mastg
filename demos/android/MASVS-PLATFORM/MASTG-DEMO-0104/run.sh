#!/bin/bash

# Run Opengrep to detect the SYSTEM_ALERT_WINDOW permission in the reversed manifest
opengrep -c ../../../../rules/mastg-android-system-alert-window.yml ./AndroidManifest_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
