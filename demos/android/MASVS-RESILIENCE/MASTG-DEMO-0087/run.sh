#!/bin/bash

opengrep -c ../../../../rules/mastg-android-root-detection.yaml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
