opengrep -c ../../../../rules/mastg-android-pendingintent-mutable.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
