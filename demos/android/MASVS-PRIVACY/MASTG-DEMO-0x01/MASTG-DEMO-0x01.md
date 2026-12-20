---
platform: android
title: Unused Runtime Permissions Not Revoked with semgrep
id: MASTG-DEMO-0x01
code: [xml, kotlin]
test: MASTG-TEST-0257
kind: fail
---

## Sample

The sample declares the `CAMERA`, `ACCESS_FINE_LOCATION`, and `ACCESS_COARSE_LOCATION` permissions and uses them only during a simulated one-time setup: `scanPairingCode` stands for scanning a pairing QR code with the camera, and `detectHomeRegion` stands for getting the location once to set the home region. When you tap **Start**, the app:

1. Requests the permissions if they aren't granted yet. Grant them and tap **Start** again.
2. Runs the setup and revokes both location permissions with `revokeSelfPermissionsOnKill`.
3. Keeps the `CAMERA` permission.
4. Checks the status of permission auto-reset with `PackageManagerCompat.getUnusedAppRestrictionsStatus` and, if it's on, opens the settings screen with `IntentCompat.createManageUnusedAppRestrictionsIntent` so the user can turn it off, although the app has no feature that runs in the background.

{{ MastgTest.kt # MastgTest_reversed.java # AndroidManifest.xml # AndroidManifest_reversed.xml }}

## Steps

Let's run @MASTG-TOOL-0110 with two rule files. The first one lists the dangerous permissions declared in the manifest. The second one lists the locations in the reverse-engineered code where the app requests runtime permissions, revokes them, checks the status of permission auto-reset, or opens the settings screen to turn it off.

{{ ../../../../rules/mastg-android-dangerous-app-permissions.yaml }}

{{ ../../../../rules/mastg-android-unused-permission-reset.yml }}

{{ run.sh }}

## Observation

The output lists the three dangerous permissions declared on lines 14 to 16 of `AndroidManifest_reversed.xml` and four locations in `MastgTest_reversed.java`:

- Line 66: the app requests the missing permissions.
- Line 75: the app calls `revokeSelfPermissionsOnKill` with `this.locationPermissions`.
- Line 82: the app checks the status of permission auto-reset.
- Line 85: the app creates the intent that opens the settings screen to turn off permission auto-reset.

{{ output.txt }}

## Evaluation

The test case fails because the app keeps the `CAMERA` permission after the one-time setup and asks the user to turn off permission auto-reset without needing it.

The revocation call on line 75 passes `this.locationPermissions`, which line 33 sets to:

```java
this.locationPermissions = CollectionsKt.listOf((Object[]) new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"});
```

Comparing this with the declared permissions:

- `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` are both revoked, which covers the whole location group.
- `CAMERA` is never revoked, although the app only uses it in `scanPairingCode`, which is called once on line 72, right before the revocation. This permission doesn't appear in the code findings because the problem is a missing call.

The app opens the settings screen (line 85) when the status returned on line 82 is `3`, `4`, or `5` (`API_30_BACKPORT`, `API_30`, or `API_31`), meaning that permission auto-reset is on. The sample has no feature that runs in the background, so it has no reason to ask the user to turn it off.

You can confirm the result on a device using @MASTG-TOOL-0004. After you tap **Start**, both location permissions are flagged as `ONE_TIME` but still granted. Once the app's processes are gone, for example after the app has been in the background for a while or after you run `adb shell am force-stop org.owasp.mastestapp`, they're revoked, while `CAMERA` stays granted:

```shell
adb shell dumpsys package org.owasp.mastestapp | grep -E "(CAMERA|_LOCATION): granted"
```

```text
android.permission.ACCESS_FINE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME]
android.permission.ACCESS_COARSE_LOCATION: granted=false, flags=[ USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED|ONE_TIME|SELECTED_LOCATION_ACCURACY]
android.permission.CAMERA: granted=true, flags=[ USER_SET|USER_SENSITIVE_WHEN_GRANTED|USER_SENSITIVE_WHEN_DENIED]
```
