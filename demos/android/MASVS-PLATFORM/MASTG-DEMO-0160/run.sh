#!/bin/bash
COLUMNS=135 frooky -U -f org.owasp.mastestapp -l dump_views.js --minimal --format json hooks.yaml | tee -i output.txt
