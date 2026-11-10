#!/bin/bash

frida \
    -U \
    -f org.owasp.mastestapp.mastgdemo0072 \
    -l script.js \
    -o output.txt
