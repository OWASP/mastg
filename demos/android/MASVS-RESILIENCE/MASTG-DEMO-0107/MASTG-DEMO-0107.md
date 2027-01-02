---
platform: android
title: Detecting Frida hooks and terminating the application on response
id: MASTG-DEMO-0107
code: [kotlin]
test: MASTG-TEST-0341
kind: pass
---

## Sample

This sample encrypts and decrypts a sensitive API key using AES/GCM via the Android KeyStore. Unlike the unprotected variant in @MASTG-DEMO-0106, this version includes a runtime hook detection mechanism that reads `/proc/self/maps` to check for the presence of Frida-related libraries (e.g., `frida-agent`, `frida-gadget`). If detected, the app terminates the process immediately via `Process.killProcess()` before any cryptographic operations are performed.

!!! note
    This is a series of correlated tests.

    - @MASTG-DEMO-0106 is a failed test (failed defence/successful attack) against a data exfiltration attack.
    - This test is a successful test (successful defense/failed attack) against the attack of @MASTG-DEMO-0106.
    - @MASTG-DEMO-0108 is a failed test (failed defence/successful attack) against the defenses of @MASTG-DEMO-0107 by using a more "complex" attack.

{{ MastgTest.kt }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with Frida and record the verbose output, which includes how the app terminated
4. Observe that the app terminates right after launch, before you can click the **Start** button
5. Launch the app again from the launcher, without Frida attached, and observe that it keeps running

{{ hooks.yaml # run.sh }}

## Observation

`output.txt` contains the verbose output of @MASTG-TOOL-0145, which shows how the app terminated. `output.json` contains no events because the app terminated before any hooks could capture data.

{{ output.txt # output.json }}

The relevant lines of `output.txt` are:

- `Hooks ready: 7 hooked`: all variants of `Cipher.doFinal()` were hooked before the app terminated.
- `The app tries to end itself: kill(24180, SIGKILL)`: the app sent the kill signal to its own process. The stack trace shows that the call to `Process.killProcess()` comes from the constructor of `MastgTest` (`MastgTest.kt:22`).
- `No crash reported by Frida or the agent`: the app wasn't terminated by a crash.
- `Events captured: 0`: none of the hooked methods was called.

When launched without Frida, the app keeps running.

## Evaluation

The test passes because the hooking attempt fails due to the app's defensive response. The app detects the Frida agent by scanning `/proc/self/maps` for entries containing "frida" or "gadget" and terminates the process via `Process.killProcess()`. This check runs as soon as the app creates `MastgTest` at launch, so the process terminates before `Cipher.doFinal()` is ever called and no sensitive data is extracted.

!!! note
    Even if the test case passes, it might still be possible to bypass the app's defensive response. For example, an attacker could hook the `detectHooking()` method itself or lower level APIs such as the file reading APIs to hide Frida from the process memory map. @MASTG-DEMO-0108 demonstrates such a bypass. @MASTG-KNOW-0030 and @MASTG-KNOW-0032 describe such challenges.
