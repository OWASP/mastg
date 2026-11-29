#!/bin/bash
opengrep -c ../../../../rules/mastg-android-biometric-no-confirmation-required.yml ../MASTG-DEMO-0090/MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
