#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0108 -l bypass.js -o output.txt
