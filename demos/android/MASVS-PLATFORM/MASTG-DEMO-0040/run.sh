opengrep -c ../../../../rules/mastg-android-debuggable-flag.yml ./AndroidManifest_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
