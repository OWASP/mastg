#!/bin/bash
frida -U -f org.owasp.mastestapp.mastgdemo0114 -l ./script.js -o output.txt
