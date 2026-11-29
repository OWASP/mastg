#!/bin/bash
opengrep -c ../../../../rules/mastg-android-local-storage-input-validation.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
