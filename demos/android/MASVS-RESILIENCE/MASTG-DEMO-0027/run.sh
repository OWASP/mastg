#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0027 -l ./script.js -o output.txt
