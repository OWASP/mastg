opengrep -c ../../../../rules/mastg-android-asymmetric-key-pair-used-for-multiple-purposes.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
