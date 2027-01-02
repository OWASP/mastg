---
platform: android
title: Runtime Detection of Root Detection Mechanisms
id: MASTG-DEMO-0088
code: [kotlin]
test: MASTG-TEST-0325
kind: pass
---

## Sample

This demo shows how to detect root detection mechanisms at runtime using frooky. The sample app from @MASTG-DEMO-0087 implements multiple root detection checks.

{{ ../MASTG-DEMO-0087/MastgTest.kt }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with Frida
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

The hooks monitor common root detection methods:

{{ hooks.yaml # run.sh }}

## Observation

The output shows the root detection calls that the hooks captured during app execution, and where in the code they were made.

{{ output.json }}

## Evaluation

The test passes because the output confirms the app implements root detection checks that were monitored at runtime:

- **`java.io.File.<init>` calls for `su` path checks:**
    - From `MastgTest.checkForSuBinary()` at line 61.
    - The app checks for 10 `su` binary locations such as `/system/app/Superuser.apk`, `/sbin/su`, `/system/bin/su`, `/system/xbin/su`, etc.

- **`Runtime.exec` calls for `which su` command:**
    - From `MastgTest.checkForWhichSu()` at line 81.
    - The app executes the `which su` command to detect if the `su` binary is available in the system PATH.

- **`PackageManager.getPackageInfo` calls for root packages:**
    - From `MastgTest.checkForRootPackages` at line 133.
    - The app checks for 12 root management packages including `com.topjohnwu.magisk`, `eu.chainfire.supersu`, etc. In the captured output, the `getPackageInfo` calls throw `NameNotFoundException` as expected since none of these packages are installed.

- **`Runtime.exec` calls for system property checks:**
    - From `MastgTest.getSystemProperty` at line 194, called by `checkForDangerousProps`.
    - The app executes `getprop ro.debuggable` and `getprop ro.secure` commands to read system properties.

The output doesn't show the check for `test-keys` in `MastgTest.checkForTestKeys`. It only reads the field `Build.TAGS`, and hooks only record method calls. Use static analysis to find such checks, see @MASTG-DEMO-0087.
