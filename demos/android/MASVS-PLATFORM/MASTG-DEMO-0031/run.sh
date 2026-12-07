#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0031 -l ../MASTG-DEMO-0030/script.js -o output.txt