#!/bin/bash
opengrep -c ../../../../rules/mastg-android-biometric-device-credential-fallback.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
