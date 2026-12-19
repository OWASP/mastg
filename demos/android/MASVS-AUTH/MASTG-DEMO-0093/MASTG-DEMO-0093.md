---
platform: android
title: Uses of Extended Validity Duration in setUserAuthenticationParameters with semgrep
id: MASTG-DEMO-0093
code: [kotlin]
test: MASTG-TEST-0330
---

## Sample

This sample demonstrates the insecure use of [`setUserAuthenticationParameters`](https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec.Builder#setUserAuthenticationParameters(int,%20int)) with an extended validity duration when generating cryptographic keys for biometric authentication.

The sample calls `setUserAuthenticationParameters(86400, type)` (86400 seconds = 24 hours) and `setUserAuthenticationValidityDurationSeconds(86400)`, but it also calls `setUserAuthenticationRequired(false)`. Because the key doesn't require user authentication, the validity duration has no effect in this sample. Properly demonstrating this weakness requires `setUserAuthenticationRequired(true)` together with the extended validity duration.

{{ ../MASTG-DEMO-0090/MastgTest.kt # ../MASTG-DEMO-0090/MastgTest_reversed.java }}

## Steps

Let's run @MASTG-TOOL-0110 rules against the sample code.

{{ ../../../../rules/mastg-android-biometric-validity-duration.yml }}

{{ run.sh }}

## Observation

The output shows the usage of `setUserAuthenticationParameters` and `setUserAuthenticationValidityDurationSeconds` including the duration values.

{{ output.txt }}

## Evaluation

The test fails because the output shows:

- Line 52: `setUserAuthenticationParameters(86400, 0)` is called with a validity duration of 86400 seconds (24 hours).
- Line 52: `setUserAuthenticationValidityDurationSeconds(86400)` is also called in the same builder chain with the same duration.

Both findings are on line 52 because the decompiler puts the whole builder chain on one line, and the rule reports each call on its own.

Note that the same builder chain also calls `setUserAuthenticationRequired(false)`, so in this sample the validity duration has no effect and the key can be used without any authentication. The findings show the extended duration in the code, but properly demonstrating this weakness requires `setUserAuthenticationRequired(true)` with the same duration.

For sensitive operations, keys should use `setUserAuthenticationParameters(0, type)` to require authentication for every cryptographic operation, ensuring that each use of the key requires biometric verification and user presence.
