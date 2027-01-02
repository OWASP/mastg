---
title: Detecting Virtual Device Detection Checks with frooky
platform: ios
code: [swift]
id: MASTG-DEMO-0131
test: MASTG-TEST-0367
kind: pass
---

## Sample

The snippet below shows sample code that performs virtual device indicator checks and reports the queried values and indicator results. See @MASTG-KNOW-0135 for more information about common virtual device checks and values.

The checks query device properties and Apple Metal GPU availability as generic virtual device indicators, and also check for a specific @MASTG-TOOL-0108 virtualization artifact.

!!! note
    The sample avoids NFC and Bluetooth checks because they can require additional entitlements, usage descriptions, or user-controlled state, which would make the demo less deterministic.

!!! note
    The sample avoids App Attest checks because they require server-side validation, which breaks the self-contained requirement for MASTG demos.

{{ MastgTest.swift }}

## Steps

1. Install the app on a device (@MASTG-TECH-0056).
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and `frida-server` running on the device.
3. Run `run.sh` to spawn the app with @MASTG-TOOL-0145.
4. Click the **Start** button.
5. Stop frooky by pressing `Ctrl+C` or `q`.

{{ hooks.yaml # run.sh }}

## Observation

The output shows the virtual device detection-related API calls captured by the @MASTG-TOOL-0145 hooks during app execution.

{{ output.json }}

The runtime trace shows that tapping the **Start** button triggers the following checks:

- `sysctlbyname("hw.machine")` is called from `VirtualDeviceDetector.currentMachineIdentifier()`, decoding the device model identifier in `argsOut` (`oldp`), confirming that the sample queries the runtime device model.
- `MTLCreateSystemDefaultDevice()` is called from `VirtualDeviceDetector.metalIndicator()` and returns the `MTLDevice` instance (or `null` when unavailable), confirming that the sample checks for Metal GPU availability.
- `stat("/usr/libexec/corelliumd")` is called from `VirtualDeviceDetector.corelliumDaemonExists()` and returns `-1` (`ENOENT`) when absent, confirming that the sample checks for the specific @MASTG-TOOL-0108 daemon file.

## Evaluation

The test passes because the output confirms that the app implements virtual device detection checks at runtime:

- **`sysctlbyname("hw.machine")` call for device property checks:**
    - The app queries the device model identifier.
    - The reported model can be cross-checked against hardware capabilities observed at runtime.

- **`MTLCreateSystemDefaultDevice()` call for hardware capability checks:**
    - The app checks whether a Metal GPU is available.

- **`stat("/usr/libexec/corelliumd")` call for virtualization engine file checks:**
    - The app checks for the @MASTG-TOOL-0108 daemon file.
