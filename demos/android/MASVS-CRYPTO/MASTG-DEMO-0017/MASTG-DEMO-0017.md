---
platform: android
title: Use of Hardcoded AES Key in SecretKeySpec with Opengrep
id: MASTG-DEMO-0017
test: MASTG-TEST-0212
code: [java]
---

## Sample

{{ MastgTest.kt # MastgTest_reversed.java }}

## Steps

Let's run our @MASTG-TOOL-0x01 rule against the sample code.

{{ ../../../../rules/mastg-android-hardcoded-crypto-keys-usage.yml }}

{{ run.sh }}

## Observation

The rule has identified three findings in the code file where hardcoded keys are used. The specified line numbers can be located in the reverse-engineered code for further investigation and remediation.

{{ output.json }}

## Evaluation

The test fails because hardcoded cryptographic keys are present in the code. Specifically:

- On line 27, a byte array that represents a cryptographic key is directly hardcoded into the source code.
- This hardcoded key is then used on line 29 to create a `SecretKeySpec` (`$KEY` is `keyBytes` and `$ALGO` is `"AES"`).
- Additionally, on line 33, another instance of hardcoded data (the bytes of the `"my secret here"` string) is used to create a separate `SecretKeySpec`.
