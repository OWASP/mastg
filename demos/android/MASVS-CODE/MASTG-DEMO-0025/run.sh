opengrep -c ../../../../rules/mastg-android-sdk-version.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
