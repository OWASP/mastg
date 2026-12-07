#!/bin/bash
# SUMMARY: This script uses Opengrep to detect implicit intents in the source code.
opengrep -c ../../../../rules/mastg-android-implicit-intent-internal-communication.yml MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
