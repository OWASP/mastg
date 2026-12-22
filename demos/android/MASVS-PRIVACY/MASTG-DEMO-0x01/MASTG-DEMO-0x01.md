---
platform: android
title: Unused Runtime Permissions Not Revoked with semgrep
id: MASTG-DEMO-0x01
code: [xml, kotlin]
test: MASTG-TEST-0257
kind: fail
---

## Sample

The sample declares `CAMERA`, `ACCESS_FINE_LOCATION`, and `ACCESS_COARSE_LOCATION` for a one-time setup. To keep the sample short, `scanPairingCode` and `detectHomeRegion` only simulate the camera scan and the location lookup. After setup, the app revokes both location permissions but keeps `CAMERA`. It then opens the settings screen to turn off permission auto-reset, without having a background feature.

{{ MastgTest.kt # MastgTest_reversed.java # AndroidManifest.xml # AndroidManifest_reversed.xml }}

## Steps

Let's run our @MASTG-TOOL-0110 rules against the AndroidManifest and the reverse-engineered code.

{{ ../../../../rules/mastg-android-dangerous-app-permissions.yaml }}

{{ ../../../../rules/mastg-android-unused-permission-reset.yml }}

{{ run.sh }}

## Observation

The output shows the three dangerous permissions declared on lines 14 to 16 of the reversed manifest, and two locations in the code:

- Line 75: the app revokes `this.locationPermissions` (set on line 33 to `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`), which covers the whole location group.
- Line 85: the app creates the intent that opens the settings screen to turn off permission auto-reset.

{{ output.txt }}

## Evaluation

The test case fails because:

- `CAMERA` (line 14 of the reversed manifest) is never revoked, although the app only uses it once in `scanPairingCode` (line 72). There's no code finding for it because the call is missing.
- The app opens the auto-reset setting (line 85) without a feature that runs in the background.

You can confirm this on a device using @MASTG-TOOL-0004. Tap **Start**, grant the permissions, and tap **Start** again. Then stop the app (for example, `adb shell am force-stop org.owasp.mastestapp`) and check the grants. Location is revoked, but `CAMERA` is still granted. The system marks self-revoked permissions as `ONE_TIME`:

```shell
adb shell dumpsys package org.owasp.mastestapp | grep -E "(CAMERA|_LOCATION): granted"
```

```text
android.permission.ACCESS_FINE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME]
android.permission.ACCESS_COARSE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME|SELECTED_LOCATION_ACCURACY]
android.permission.CAMERA: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
```
