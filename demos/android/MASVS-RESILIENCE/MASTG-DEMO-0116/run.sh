#!/usr/bin/env bash
set -euo pipefail

opengrep -c ../../../../rules/mastg-android-native-debugger-checks.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
r2 -q -e bin.relocs.apply=true -e log.quiet=true -i native_debugger_checks.r2 -A libtracerpidcheck.so > output.txt
