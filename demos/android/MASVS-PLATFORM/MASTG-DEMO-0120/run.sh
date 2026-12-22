opengrep -c ../../../../rules/mastg-android-content-provider-exported.yml ../MASTG-DEMO-0121/AndroidManifest_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
