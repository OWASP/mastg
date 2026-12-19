---
platform: android
title: Common Uses of Insecure Random APIs
id: MASTG-DEMO-0007
code: [java]
test: MASTG-TEST-0204
---

## Sample

{{ MastgTest.kt # MastgTest_reversed.java }}

## Steps

Let's run our @MASTG-TOOL-0110 rule against the sample code.

{{ ../../../../rules/mastg-android-random-apis-insufficient-entropy.yml }}

{{ run.sh }}

## Observation

The rule has identified three instances in the code file where an insecure random number generator is used. The specified line numbers can be located in the original code for further investigation and remediation.

{{ output.txt }}

## Evaluation

The test case fails because the app generates random numbers using insecure APIs in security-relevant contexts.

Review each of the reported instances.

- Line 22 uses `new Random().nextDouble()`, but the value (`random1`) is only added to the returned string and isn't used in a security-relevant context.
- Line 23 uses `Math.random()`, and the value (`random2`) is also only added to the returned string, so it isn't used in a security-relevant context either.
- Line 27 is part of the password generation loop, which is a security-critical operation.

Note that line 31 did not trigger the rule because the random number is generated using `SecureRandom` which is a secure random number generator.
