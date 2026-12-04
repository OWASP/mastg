opengrep -c ../../../../rules/mastg-android-device-passcode-present.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
