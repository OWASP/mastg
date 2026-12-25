#!/bin/bash
COLUMNS=135 frooky -U -f org.owasp.mastestapp.MASTestApp-iOS -v --minimal --format json ../MASTG-DEMO-0117/hooks.yaml | tee output.txt
