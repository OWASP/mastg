#!/bin/bash
COLUMNS=135 frooky -U -f org.owasp.mastestapp -v --minimal --format json hooks.yaml | tee output.txt
