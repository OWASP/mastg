---
platform: android
title: Detecting StrictMode Uses with frooky
id: MASTG-DEMO-0038
code: [kotlin]
test: MASTG-TEST-0264
---

## Sample

This sample demonstrates the detection of `StrictMode` uses at runtime using @MASTG-TOOL-0145. The app enables a `StrictMode` policy to detect leaked SQLite objects and intentionally leaves a cursor unclosed to trigger the policy.

{{ ../MASTG-DEMO-0037/MastgTest.kt }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with @MASTG-TOOL-0145
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

{{ hooks.yaml # run.sh }}

## Observation

The @MASTG-TOOL-0145 output reveals the runtime usage of `StrictMode`.

{{ output.json }}

## Evaluation

The test fails because the @MASTG-TOOL-0145 output shows the runtime usage of `StrictMode`, specifically:

- `StrictMode.VmPolicy.Builder.detectLeakedClosableObjects`
- `StrictMode.VmPolicy.Builder.penaltyLog`
- `StrictMode.setVmPolicy`
