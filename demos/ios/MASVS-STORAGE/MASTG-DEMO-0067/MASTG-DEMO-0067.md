---
platform: ios
title: Runtime Tracking of Files Eligible for Backup with frooky
id: MASTG-DEMO-0067
code: [swift]
test: MASTG-TEST-0298
---

## Sample

The code snippet below shows sample code that writes files to storage at different locations.

{{ MastgTest.swift }}

## Steps

1. Install the app on a device (@MASTG-TECH-0056)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn your app with @MASTG-TOOL-0145
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

{{ hooks.yaml # run.sh }}

## Observation

{{ output.json }}

The output contains all calls to `open` inside the app's data container outside `tmp/`, `Library/Caches/`, and `Library/Saved Application State/`, including the paths of the files being accessed and `openFlags`. In this case the app is writing a file named `secret.json` to multiple locations.

## Evaluation

The test fails because the `secret.json` file exists in multiple directories that are eligible for backup:

- `.../Documents/secret.json`
- `.../Library/secret.json`
- `.../Library/Application Support/secret.json`
