---
platform: android
title: Uses of Non-random Sources
id: MASTG-DEMO-0008
code: [java]
test: MASTG-TEST-0205
---

## Sample

{{ MastgTest.kt # MastgTest_reversed.java }}

## Steps

Let's run our @MASTG-TOOL-0x01 rule against the sample code.

{{ ../../../../rules/mastg-android-non-random-use.yml }}

{{ run.sh }}

## Observation

The rule has identified some instances in the code file where an non-random source is used. The specified line numbers can be located in the original code for further investigation and remediation.

{{ output.json }}

## Evaluation

Review each of the reported instances.
