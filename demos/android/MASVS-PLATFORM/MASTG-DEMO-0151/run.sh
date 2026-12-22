opengrep -c ../../../../rules/mastg-android-deeplink-autoverify-missing.yml ./AndroidManifest_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
