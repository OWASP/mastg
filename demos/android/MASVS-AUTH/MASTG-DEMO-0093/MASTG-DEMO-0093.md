---
platform: android
title: Uses of Extended Authentication Validity Duration
id: MASTG-DEMO-0093
code: [kotlin]
test: MASTG-TEST-0330
---

## Sample

This sample creates two Android Keystore keys that require user authentication but remain available for 24 hours after authentication. One key uses the deprecated `setUserAuthenticationValidityDurationSeconds` API; the other uses [`setUserAuthenticationParameters`](https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec.Builder#setUserAuthenticationParameters(int,%20int)) with `AUTH_BIOMETRIC_STRONG`. Each API configures a separate key, and the sample explicitly enables user authentication for both.

With a 24-hour validity period, a successful authentication can authorize later cryptographic operations without another authentication during that period. If an attacker gains access to the unlocked app or device, they may be able to perform sensitive operations using the key without prompting the user again.

{{ MastgTest.kt # MastgTest_reversed.java }}

## Steps

Let's run @MASTG-TOOL-0110 rules against the sample code.

{{ ../../../../rules/mastg-android-biometric-validity-duration.yml }}

{{ run.sh }}

## Observation

The output reports both non-zero validity-duration configurations. One finding is for the deprecated API and the other is for the modern API; both configure different keys with user authentication enabled.

{{ output.txt }}

## Evaluation

The test case fails because both keys require user authentication but allow cryptographic operations for 86400 seconds (24 hours) after that authentication.

- The finding for `setUserAuthenticationValidityDurationSeconds(86400)` identifies the legacy key's excessive validity period.
- The finding for `setUserAuthenticationParameters(86400, AUTH_BIOMETRIC_STRONG)` identifies the modern key's excessive validity period. This key is explicitly restricted to strong biometric authentication when initially authorized.

An excessive validity period weakens the protection provided by requiring user authentication: someone with access to the device during the validity window may perform sensitive cryptographic operations without another biometric prompt. For sensitive operations, use `setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)` to require authentication for every cryptographic operation, or choose a suitably short timeout based on the threat model.
