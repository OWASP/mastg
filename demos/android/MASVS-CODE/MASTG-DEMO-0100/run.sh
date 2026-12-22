#!/bin/bash
opengrep -c ../../../../rules/mastg-android-object-deserialization.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
