opengrep -c ../../../../rules/mastg-android-backup-manifest.yml ../MASTG-DEMO-0020/AndroidManifest.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
