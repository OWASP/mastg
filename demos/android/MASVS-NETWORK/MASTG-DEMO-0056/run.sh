opengrep -c ../../../../rules/mastg-android-network-onreceivedsslerror.yml ./MastgTestWebView_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
