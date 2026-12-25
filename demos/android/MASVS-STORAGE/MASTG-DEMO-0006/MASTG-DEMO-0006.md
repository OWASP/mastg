---
platform: android
title: Tracing Common Logging APIs Looking for Secrets
id: MASTG-DEMO-0006
code: [kotlin]
test: MASTG-TEST-0203
---

## Sample

The snippet contains many calls to logging APIs which are used to print out secrets such as passwords or IVs.

{{ MastgTest.kt }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with @MASTG-TOOL-0145
4. Click the **Start** button
5. Stop the script by pressing `Ctrl+C`

{{ hooks.yaml # run.sh }}

## Observation

@MASTG-TOOL-0145 has identified several instances where log output has been printed.

{{ output.json }}

As a reference, this is the corresponding logcat output obtained from Android Studio.

{{ logcat_output.txt }}

## Evaluation

Review each of the reported instances by using keywords and known secrets (e.g. passwords or usernames or values you keyed into the app).

Note: You could refine the test to input a known secret and then search for it in the logs.
