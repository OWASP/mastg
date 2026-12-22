opengrep -c ../../../../rules/mastg-android-non-random-use.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
