opengrep -c ../../../../rules/mastg-android-dangerous-app-permissions.yaml ./AndroidManifest_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
