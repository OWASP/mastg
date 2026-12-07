opengrep -c ../../../../rules/mastg-android-ssl-socket-hostnameverifier.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
