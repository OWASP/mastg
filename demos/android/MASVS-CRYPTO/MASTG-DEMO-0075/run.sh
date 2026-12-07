opengrep -c ../../../../rules/mastg-android-hardcoded-security-provider.yaml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
