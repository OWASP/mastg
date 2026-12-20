---
title: Reset Runtime Permissions When No Longer Needed
alias: reset-runtime-permissions-when-no-longer-needed
id: MASTG-BEST-0x01
platform: android
knowledge: [MASTG-KNOW-0017]
---

Give back runtime permissions as soon as the feature that needs them is done, and don't ask users to turn off permission auto-reset unless a core feature of your app runs in the background. Every permission the app keeps is access that the app and the SDKs it embeds can still use, and that users may not remember granting (see @MASTG-KNOW-0017).

If a feature only needs a permission once, first check whether it needs the permission at all. For example, a one-time photo can be taken with the system camera app through the `ACTION_IMAGE_CAPTURE` intent, without the `CAMERA` permission.

## Give Back Permissions After One-Time Features

On Android 13 (API level 33) and higher, call [`revokeSelfPermissionOnKill`](https://developer.android.com/reference/android/content/Context#revokeSelfPermissionOnKill(java.lang.String)) or [`revokeSelfPermissionsOnKill`](https://developer.android.com/reference/android/content/Context#revokeSelfPermissionsOnKill(java.util.Collection%3Cjava.lang.String%3E)) when a feature that needed a permission is done, for example, after onboarding, pairing a device, or account setup. Also do this in an app update that removes a feature, so the app doesn't keep access granted to an earlier version.

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    context.revokeSelfPermissionsOnKill(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )
}
```

The [Android documentation](https://developer.android.com/training/permissions/requesting#remove-app-access) recommends that you:

- Give back all permissions of a group. Otherwise, the app keeps access through the remaining permissions, and the system settings still show the group as granted.
- Tell users the next time they open the app that it no longer has access.

## Don't Ask Users to Turn Off Permission Auto-Reset Without Need

Only ask users to turn off permission auto-reset and app hibernation with [`IntentCompat.createManageUnusedAppRestrictionsIntent`](https://developer.android.com/reference/androidx/core/content/IntentCompat#createManageUnusedAppRestrictionsIntent(android.content.Context,java.lang.String)) if a core feature of your app works in the background without user interaction. The [Android documentation](https://developer.android.com/topic/performance/app-hibernation#user-exemption) lists examples such as periodically reporting the location of family members, syncing data, or communicating with smart or companion devices. Use the AndroidX APIs rather than `isAutoRevokeWhitelisted` and `ACTION_AUTO_REVOKE_PERMISSIONS`, because they also cover devices running Android 6.0 (API level 23) to Android 10 (API level 29).

## Caveats

- **The revocation isn't immediate:** it only happens once the system kills all processes of the app, which doesn't happen while the app is in the foreground. Don't assume a permission is revoked right after the call, and keep checking permissions before using them, because users can grant them again at any time.
- **Only runtime permissions:** if you pass a permission that isn't a runtime permission, the documentation says the method throws an `IllegalArgumentException`. In current AOSP versions, the error happens asynchronously and is only logged, and none of the permissions in the call are revoked.
- **Groups can change:** the permissions in a platform group may change between Android versions. Before giving back a whole group, check that it doesn't contain a permission the app still needs, for example with [`getPlatformPermissionsForGroup`](https://developer.android.com/reference/android/content/pm/PackageManager#getPlatformPermissionsForGroup(java.lang.String,java.util.concurrent.Executor,java.util.function.Consumer%3Cjava.util.List%3Cjava.lang.String%3E%3E)).
