#!/bin/bash
# SUMMARY: This script uses Opengrep to detect implicit intents that leak sensitive data via extras.
opengrep -c ../../../../rules/mastg-android-implicit-intent-leaking-extras.yml ../MASTG-DEMO-0136/MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
