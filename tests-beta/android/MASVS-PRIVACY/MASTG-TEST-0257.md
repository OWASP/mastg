---
platform: android
title: Not Resetting Unused Permissions
id: MASTG-TEST-0257
apis: [ActivityCompat.requestPermissions, ActivityResultContracts.RequestPermission, ActivityResultContracts.RequestMultiplePermissions, Context.revokeSelfPermissionOnKill, Context.revokeSelfPermissionsOnKill, PackageManagerCompat.getUnusedAppRestrictionsStatus, PackageManager.isAutoRevokeWhitelisted, IntentCompat.createManageUnusedAppRestrictionsIntent, Intent.ACTION_AUTO_REVOKE_PERMISSIONS]
type: [static, config, code, manual]
maswe: [MASWE-0066]
best-practices: [MASTG-BEST-0x01]
knowledge: [MASTG-KNOW-0017]
---

## Overview

Apps often need a runtime permission only once, for example, the camera to scan a pairing QR code or the location to set up a home region. If the app keeps the permission after that feature is done, the app and every SDK it embeds keep access to the camera, location, or other protected data. The system only resets the permission automatically if the app isn't used for a few months (see @MASTG-KNOW-0017).

On Android 13 (API level 33) and higher, apps can revoke runtime permissions they no longer need by calling `revokeSelfPermissionOnKill` or `revokeSelfPermissionsOnKill`.

Apps can also ask the user to turn off permission auto-reset using `IntentCompat.createManageUnusedAppRestrictionsIntent`. If the user does so, the app's runtime permissions stay granted even if the user stops using the app.

This test checks whether the app revokes runtime permissions that it only needs for a one-time or limited-time feature, and whether it asks the user to turn off permission auto-reset without needing it.

## Steps

1. Use @MASTG-TECH-0013 to reverse engineer the app.
2. Use @MASTG-TECH-0117 to obtain the AndroidManifest.xml.
3. Use @MASTG-TECH-0126 to obtain the list of declared permissions.
4. Use @MASTG-TECH-0014 to look for the relevant APIs.

## Observation

The output should contain:

- The list of runtime permissions declared by the app.
- The locations where the app requests runtime permissions.
- The locations where the app calls `revokeSelfPermissionOnKill` or `revokeSelfPermissionsOnKill`.
- The locations where the app checks the status of permission auto-reset or opens the settings screen to turn it off.

## Evaluation

The test case fails if:

- The app uses a runtime permission only for a one-time or limited-time feature and doesn't revoke it once the feature is done, or leaves other permissions of the same group granted.
- The app holds runtime permissions and asks the user to turn off permission auto-reset, but has no core feature that runs in the background without user interaction.

A permission that the app never revokes doesn't produce any match, so you need to compare the declared runtime permissions with the permissions passed to the revocation calls.

**Further Validation Required:**

Inspect each reported code location using @MASTG-TECH-0023 to determine whether the app keeps permissions it no longer needs:

- Determine which feature uses each runtime permission, starting from the locations where the app requests it, and whether that feature is one-time or limited in time (for example, onboarding, pairing, or account setup). Permissions that the app needs for as long as it's installed are out of scope. The code doesn't always show the purpose of a feature, so you may need the app's documentation or input from its developers.
- Determine whether the app calls `revokeSelfPermissionOnKill` or `revokeSelfPermissionsOnKill` for those permissions once the feature is done, and whether this code runs.
- Determine whether the call leaves other permissions of the group granted. For example, revoking only `ACCESS_FINE_LOCATION` leaves the app with approximate location through `ACCESS_COARSE_LOCATION`.
- Determine whether the call includes only runtime permissions that the app declares in its manifest. Otherwise, nothing is revoked.
- For locations that ask the user to turn off permission auto-reset, determine whether the app has a core feature that runs in the background, such as periodic family location sharing, data sync, or communication with smart or companion devices. Look for related components, such as foreground services, scheduled work, or companion device pairing.
- For matches inside AndroidX or other library classes, find the app code that calls them.

**Expected False Negatives:**

This test may produce false negatives if the app is obfuscated. Once R8 renames the AndroidX classes, the matches only point to the library code, and you need to find the app code that calls it. On Android 12 (API level 31) and higher, the intent that asks the user to turn off permission auto-reset uses the generic `ACTION_APPLICATION_DETAILS_SETTINGS` action, so an app that creates it without AndroidX isn't detected. The test may also miss permission requests made through third-party libraries, such as Accompanist Permissions, calls made through reflection, and calls that the build moves into synthetic classes that aren't part of the analyzed code.
