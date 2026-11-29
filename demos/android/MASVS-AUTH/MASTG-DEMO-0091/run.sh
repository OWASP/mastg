#!/bin/bash
opengrep -c ../../../../rules/mastg-android-biometric-invalidated-enrollment.yml ../MASTG-DEMO-0090/MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
