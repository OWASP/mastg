#!/bin/bash
NO_COLOR=true semgrep --disable-version-check --metrics=off -c ../../../../rules/mastg-android-biometric-validity-duration.yml ./MastgTest_reversed.java --text | sed -r -e "s/\x1B\[([0-9]{1,3}(;[0-9]{1,2})?)?[mGK]//g" -e 's/[[:space:]]+$//' > output.txt

# Using sed to remove the escaped ANSI code for text formatting (specifically for bold text). This happens because semgrep is outputting colored/formatted text even though it's redirected to a file. `NO_COLOR=true` should prevent this, but in case it doesn't, the sed command will clean the output.

