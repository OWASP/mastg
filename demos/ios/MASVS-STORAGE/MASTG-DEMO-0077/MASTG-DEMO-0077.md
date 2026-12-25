---
platform: ios
title: Runtime Monitoring of Text Fields Eligible for Keyboard Caching with Frida
id: MASTG-DEMO-0077
code: [swift]
test: MASTG-TEST-0314
---

## Sample

This demo uses the same sample as @MASTG-DEMO-0076.

{{ ../MASTG-DEMO-0076/MastgTest.swift }}

## Steps

1. Install the app on a device (@MASTG-TECH-0056).
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device.
3. Run `run.sh` to spawn your app with @MASTG-TOOL-0145.
4. Click the **Start** button.
5. Stop the script by pressing `Ctrl+C`.

{{ hooks.yaml # run.sh }}

`hooks.yaml` hooks `-[NSNotificationCenter postNotificationName:object:userInfo:]` filtered to `UITextFieldTextDidEndEditingNotification` and `UITextViewTextDidEndEditingNotification` to monitor text input controls when they lose focus, using `types` with `call` and Apple `enum` decoders on `UITextField`, `UITextView`, and `UITextInputTraits` to capture the entered `text`, `accessibilityIdentifier`, `placeholder`, and the relevant input traits (`autocorrectionType`, `spellCheckingType`, and `isSecureTextEntry`).

## Observation

{{ output.json }}

The output contains all text that the user entered in every text input, along with its decoded input traits.

## Evaluation

The test fails because the output shows two text fields that are eligible for keyboard caching and contain sensitive information: the user's name and email address.

- The name input has `autocorrectionType` set to `"UITextAutocorrectionTypeDefault"`, making it eligible for keyboard caching.
- The email input has `autocorrectionType` set to `"UITextAutocorrectionTypeNo"` but `spellCheckingType` set to `"UITextSpellCheckingTypeDefault"`, making it eligible for keyboard caching.

The password input is protected against keyboard caching because `isSecureTextEntry` is set to `true`.
