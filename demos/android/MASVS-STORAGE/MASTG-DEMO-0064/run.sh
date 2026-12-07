opengrep -c ../../../../rules/mastg-android-keyboard-cache-input-types.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
