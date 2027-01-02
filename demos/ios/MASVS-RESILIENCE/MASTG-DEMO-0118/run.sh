#!/bin/bash
COLUMNS=135 frooky -U -f org.owasp.mastestapp.MASTestApp-iOS -v --minimal --format json hooks.yaml | tee -i output.txt
