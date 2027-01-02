---
platform: ios
title: Runtime Use of LAContext.canEvaluatePolicy with frooky
id: MASTG-DEMO-0026
code: [swift]
test: MASTG-TEST-0246
---

## Sample

The following sample checks whether the device has a set passcode.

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

The output reveals the use of `-[LAContext canEvaluatePolicy:error:]` with `LAPolicyDeviceOwnerAuthentication` ([`.deviceOwnerAuthentication`](https://developer.apple.com/documentation/localauthentication/lapolicy/deviceownerauthentication)) in the app.

## Evaluation

The test passes because the output shows the runtime use of `LAcontext.canEvaluatePolicy(.deviceOwnerAuthentication)` which verifies whether the device has passcode set.
