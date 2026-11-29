#!/usr/bin/env bash
set -euo pipefail

opengrep -c ../../../../rules/mastg-android-debugger-checks.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
