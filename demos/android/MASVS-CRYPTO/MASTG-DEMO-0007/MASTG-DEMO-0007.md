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

Let's run our @MASTG-TOOL-0x01 rule against the sample code.

{{ ../../../../rules/mastg-android-random-apis-insufficient-entropy.yml }}

{{ run.sh }}

## Observation

The rule has identified three instances in the code file where an insecure random number generator is used. The specified line numbers can be located in the original code for further investigation and remediation.

{{ output.json }}

## Evaluation

Review each of the reported instances.

- Line 22 uses `new Random().nextDouble()` (captured as `$X` and `$Y`). Review how the value is used to ensure that it isn't used in a security-relevant context.
- Line 23 uses `Math.random()`, which is also backed by `java.util.Random`.
- Line 27 uses `random.nextInt(...)` to generate a password, which is a security-critical operation.

Note that line 31 did not trigger the rule because the random number is generated using `SecureRandom` which is a secure random number generator.
