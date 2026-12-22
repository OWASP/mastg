opengrep -c ../../../../rules/mastg-android-network-checkservertrusted.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
