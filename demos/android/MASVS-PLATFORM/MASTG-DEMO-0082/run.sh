#!/bin/bash

frida -U -N org.owasp.mastestapp.mastgdemo0082 -l script.js -o output.json