#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0038 -l ./script.js -o output.txt
