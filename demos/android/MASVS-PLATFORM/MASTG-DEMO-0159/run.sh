#!/bin/bash

# Run Opengrep to detect accessibility data sensitivity configurations
opengrep -c ../../../../rules/mastg-android-accessibility-data-sensitive.yaml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
