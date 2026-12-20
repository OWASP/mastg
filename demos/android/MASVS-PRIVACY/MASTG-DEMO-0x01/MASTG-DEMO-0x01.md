---
platform: android
title: Unused Runtime Permissions Not Revoked with semgrep
id: MASTG-DEMO-0x01
code: [xml, kotlin]
test: MASTG-TEST-0257
kind: fail
---

## Sample

The sample declares the `CAMERA`, `ACCESS_FINE_LOCATION`, and `ACCESS_COARSE_LOCATION` permissions and uses them for a one-time setup: the camera scans a pairing QR code and the location sets the home region. When you tap **Start**, the app:

1. Requests the three permissions if they aren't granted yet. Grant them and tap **Start** again.
2. Gives back both location permissions with `revokeSelfPermissionsOnKill`.
3. Keeps the `CAMERA` permission.
4. Checks the status of permission auto-reset with `PackageManagerCompat.getUnusedAppRestrictionsStatus` and, if it's on, opens the settings screen with `IntentCompat.createManageUnusedAppRestrictionsIntent` so the user can turn it off, although the app has no feature that runs in the background.

{{ MastgTest.kt # MastgTest_reversed.java # AndroidManifest.xml # AndroidManifest_reversed.xml }}

## Steps

Let's run two @MASTG-TOOL-0110 rules. The first one lists the dangerous permissions declared in the manifest. The second one lists the locations in the reverse-engineered code where the app requests runtime permissions, gives them back, and checks or turns off permission auto-reset.

{{ ../../../../rules/mastg-android-dangerous-app-permissions.yaml }}

{{ ../../../../rules/mastg-android-unused-permission-reset.yml }}

{{ run.sh }}

## Observation

The output lists the three dangerous permissions declared in the manifest (lines 14 to 16) and four locations in the reverse-engineered code:

- Line 54: the app requests the missing permissions.
- Line 61: the app calls `revokeSelfPermissionsOnKill` with `this.locationPermissions`.
- Line 67: the app checks the status of permission auto-reset.
- Line 69: the app creates the intent that opens the settings screen to turn off permission auto-reset.

{{ output.txt }}

## Evaluation

The test case fails because the app keeps the `CAMERA` permission after the one-time setup and asks the user to turn off permission auto-reset without needing it.

The revocation call on line 61 passes `this.locationPermissions`, which line 31 sets to:

```java
this.locationPermissions = CollectionsKt.listOf((Object[]) new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"});
```

Comparing this with the declared permissions:

- `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` are both given back, which covers the whole location group.
- `CAMERA` is never given back, although the app only uses it to scan the pairing QR code. This permission doesn't appear in the code findings because the problem is a missing call.

The app opens the settings screen (line 69) when the status returned on line 67 is `3`, `4`, or `5` (`API_30_BACKPORT`, `API_30`, or `API_31`), meaning that permission auto-reset is on. The app has no services, scheduled work, or other background features, so it has no reason to ask the user to turn it off.

You can confirm the result on a device using @MASTG-TOOL-0004. After you tap **Start**, both location permissions are flagged as `ONE_TIME` but still granted. Once the app's process is gone, for example after the app has been in the background for a while or after you run `adb shell am force-stop org.owasp.mastestapp`, they're revoked, while `CAMERA` stays granted:

```bash
$ adb shell dumpsys package org.owasp.mastestapp | grep -E "CAMERA|_LOCATION:"
android.permission.ACCESS_COARSE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME|SELECTED_LOCATION_ACCURACY]
android.permission.ACCESS_FINE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME]
android.permission.CAMERA: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
```
