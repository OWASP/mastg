#!/bin/bash

# Run Opengrep to detect overlay protection mechanisms
opengrep -c ../../../../rules/mastg-android-overlay-protection.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
