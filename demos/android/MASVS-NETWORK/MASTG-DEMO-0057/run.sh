opengrep -c ../../../../rules/mastg-android-network-insecure-trust-anchors.yml ./network_security_config.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
