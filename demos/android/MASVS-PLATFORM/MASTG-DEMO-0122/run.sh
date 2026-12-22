#!/bin/bash
opengrep -c ../../../../rules/mastg-android-fileprovider-broad-scope.yml ./filepaths_reversed.xml --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
