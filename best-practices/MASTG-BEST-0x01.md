---
title: Revoke Runtime Permissions When No Longer Needed
alias: revoke-runtime-permissions-when-no-longer-needed
id: MASTG-BEST-0x01
platform: android
knowledge: [MASTG-KNOW-0017]
---

Revoke runtime permissions as soon as the feature that needs them is done, and don't ask users to turn off permission auto-reset unless a core feature of your app runs in the background. Every permission the app keeps is access that the app and the SDKs it embeds can still use, and that users may not remember granting.

## Revoke Permissions After One-Time Features

On Android 13 (API level 33) and higher, call [`revokeSelfPermissionOnKill`](https://developer.android.com/reference/android/content/Context#revokeSelfPermissionOnKill(java.lang.String)) or [`revokeSelfPermissionsOnKill`](https://developer.android.com/reference/android/content/Context#revokeSelfPermissionsOnKill(java.util.Collection%3Cjava.lang.String%3E)) when a feature that needed a permission is done, for example, after onboarding, pairing a device, or account setup. Also do this in an app update that removes a feature, so the app doesn't keep access granted to an earlier version.

```kotlin
if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    context.revokeSelfPermissionsOnKill(
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    )
}
```

As the [Android documentation](https://developer.android.com/training/permissions/requesting#remove-app-access) recommends:

- Revoke all permissions of a group that the app no longer needs, so it doesn't keep access through the remaining ones.
- Tell users the next time they open the app that it no longer has access.

Only pass runtime permissions that the app declares in its manifest. Otherwise, none of the permissions in the call are revoked (see @MASTG-KNOW-0017).

## Don't Ask Users to Turn Off Permission Auto-Reset Without Need

Only ask users to turn off permission auto-reset and app hibernation with [`IntentCompat.createManageUnusedAppRestrictionsIntent`](https://developer.android.com/reference/androidx/core/content/IntentCompat#createManageUnusedAppRestrictionsIntent(android.content.Context,java.lang.String)) if a core feature of your app works in the background without user interaction. The [Android documentation](https://developer.android.com/topic/performance/app-hibernation#user-exemption) lists examples such as periodically reporting the location of family members, syncing data, or communicating with smart or companion devices.

## Caveats

The revocation isn't immediate: it happens once the system kills the app's processes, which doesn't happen while the app is in the foreground. Users can also grant the permissions again at any time, so keep checking permissions before using them.
