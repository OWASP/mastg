opengrep -c ../../../../rules/mastg-android-broken-encryption-modes.yaml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
