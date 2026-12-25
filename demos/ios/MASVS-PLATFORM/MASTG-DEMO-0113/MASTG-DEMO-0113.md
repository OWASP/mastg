---
platform: ios
title: Runtime Monitoring of Text Input Fields Not Hiding Sensitive Data
id: MASTG-DEMO-0113
code: [swift]
test: MASTG-TEST-0347
kind: fail
---

## Sample

This demo uses the same sample as @MASTG-DEMO-0112.

{{ ../MASTG-DEMO-0112/MastgTest.swift }}

## Steps

1. Make sure @MASTG-TOOL-0145 is installed on your machine and the frida-server running on the device.
2. Run `run.sh` to spawn the app with @MASTG-TOOL-0145.
3. Fill in the login form: enter text in all fields, tap **Next**, enter a value in the OTP 2 field, and tap **Submit**.
4. Stop the script by pressing `Ctrl+C`.

{{ hooks.yaml # run.sh }}

`hooks.yaml` hooks `-[NSNotificationCenter postNotificationName:object:userInfo:]` filtered to `UITextFieldTextDidEndEditingNotification` and `UITextViewTextDidEndEditingNotification` to monitor text input controls when they lose focus, using `types` with `call` decoders on `UITextField`, `UITextView`, and `UITextInputTraits` to capture the entered `text`, `accessibilityIdentifier`, `placeholder`, and `isSecureTextEntry` attribute.

## Observation

{{ output.json }}

The output contains all text that was entered in every text input, along with its `isSecureTextEntry` attribute.

## Evaluation

The test case fails because the output shows the password field with `isSecureTextEntry` set to `false`, meaning it is exposed — and this field contains sensitive data.

- The password input (`password_field`) has `isSecureTextEntry` set to `false` and contains sensitive data.
- The username input (`username_field`) has `isSecureTextEntry` set to `false` but is not considered sensitive.
- The OTP 1 input (`otp_1_field`) has `isSecureTextEntry` set to `true`, masking the sensitive data.
- The OTP 2 input (`otp_2_field`) is a SwiftUI `SecureField` (`SwiftUI.UIKitTextField`) which always masks input, with `placeholder` set to `OTP 2` and `isSecureTextEntry` set to `true` confirming masking of the data.

!!! note
    Exposed fields display typed characters in plain text, while masked fields show bullet characters, so the test can also be verified visually by observing the on-screen behavior.

!!! note
    Besides masking, secure fields (`isSecureTextEntry=true` or SwiftUI `SecureField`) also keep input on the system keyboard: iOS does not offer installed third-party (custom) keyboards for them (see @MASTG-KNOW-0141). The unmasked `password_field` therefore also allows a third-party keyboard to receive the typed password.
