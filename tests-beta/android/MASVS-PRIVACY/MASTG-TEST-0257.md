---
platform: android
title: Not Resetting Unused Permissions
id: MASTG-TEST-0257
apis: [Context.revokeSelfPermissionOnKill, Context.revokeSelfPermissionsOnKill, PackageManagerCompat.getUnusedAppRestrictionsStatus, PackageManager.isAutoRevokeWhitelisted, IntentCompat.createManageUnusedAppRestrictionsIntent, Intent.ACTION_AUTO_REVOKE_PERMISSIONS]
type: [static, config, code, manual]
maswe: [MASWE-0066]
best-practices: [MASTG-BEST-0x01]
knowledge: [MASTG-KNOW-0017]
---

## Overview

Apps often need a runtime permission only once, for example, the camera to scan a pairing QR code. If the app keeps the permission after that, the app and every SDK it embeds keep that access. The system only resets it if the app isn't used for a few months (see @MASTG-KNOW-0017).

On Android 13 (API level 33) and higher, apps can revoke permissions they no longer need with `revokeSelfPermissionOnKill` or `revokeSelfPermissionsOnKill`. Apps can also send the user to the setting that turns off permission auto-reset (`IntentCompat.createManageUnusedAppRestrictionsIntent`). If the user turns it off, the app keeps all its runtime permissions even when it isn't used, which is only justified if a core feature runs in the background.

This test checks whether the app revokes permissions it needs only once, and whether it asks users to turn off auto-reset without a background feature.

## Steps

1. Use @MASTG-TECH-0013 to reverse engineer the app.
2. Use @MASTG-TECH-0117 to obtain the AndroidManifest.xml.
3. Use @MASTG-TECH-0126 to obtain the list of declared permissions.
4. Use @MASTG-TECH-0014 to look for the relevant APIs.

## Observation

The output should contain the list of declared dangerous permissions and the locations where the app revokes permissions, checks the status of permission auto-reset, or opens the settings screen to turn it off.

## Evaluation

The test case fails if:

- the app uses a runtime permission only for a one-time feature and doesn't revoke it, together with the other permissions in its group, once the feature is done, or
- the app asks the user to turn off permission auto-reset but has no core feature that runs in the background.

**Further Validation Required:**

Inspect each reported code location using @MASTG-TECH-0023 to determine whether the app keeps permissions or asks users to turn off auto-reset without need:

- Determine which feature uses each declared dangerous permission and whether it's a one-time feature, such as onboarding or pairing. A permission that is never revoked produces no code finding, so compare the declared permissions with the ones passed to the revocation calls.
- Determine whether the revocation code runs and passes only runtime permissions declared in the manifest. If any permission in the call isn't, nothing is revoked.
- For requests to turn off permission auto-reset, determine whether the app has a core background feature, such as family location sharing, data sync, or a companion device, and the components behind it, such as foreground services or scheduled work.

**Expected False Negatives:**

This test may produce false negatives if the app is obfuscated, because R8 may rename the AndroidX methods so that matches only point to library code. It may also miss apps that open the app info screen directly with `ACTION_APPLICATION_DETAILS_SETTINGS`, as the Android documentation suggests when not using AndroidX, because that action is also used for other purposes.
