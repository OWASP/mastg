#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0158 -l script.js -o output.txt
