---
title: Opengrep
platform: generic
source: https://github.com/opengrep/opengrep
hosts: [windows, linux, macOS]
alternatives: [MASTG-TOOL-0110]
---

[Opengrep](https://github.com/opengrep/opengrep) is an open-source static code scanner forked from Semgrep Community Edition and licensed under LGPL 2.1. It uses the same rule format as @MASTG-TOOL-0110, so the MASTG rules in [`rules/`](https://github.com/OWASP/mastg/tree/master/rules) run unchanged, and it can scan Java, Kotlin, Swift, and XML files, such as the reverse-engineered code and manifests in the MASTG demos.

Its JSON output includes the matched source lines and the values that a rule's metavariables capture (for example, `$DURATION` for `setUserAuthenticationParameters($DURATION, ...)`), which makes it useful for documenting and reviewing findings.

## Installation

On Linux and macOS:

```bash
curl -fsSL https://raw.githubusercontent.com/opengrep/opengrep/main/install.sh | bash
```

See the [Opengrep README](https://github.com/opengrep/opengrep#installation) for Windows and other installation options. Prebuilt binaries are also available on the [releases page](https://github.com/opengrep/opengrep/releases).

## Usage

Scan a file with a rule and print the results as text:

```bash
opengrep -c rules/mastg-android-webview-settings.yml MastgTestWebView_reversed.java
```

The MASTG Android demos produce their `output.json` files by converting Opengrep's JSON output with [`utils/opengrep/demo-output.jq`](https://github.com/OWASP/mastg/tree/master/utils/opengrep/demo-output.jq), which keeps the rule ID, file, lines, message, matched code, and captured values of each finding:

```bash
opengrep -c ../../../../rules/<rule>.yml ./MastgTest_reversed.java --json | jq -f ../../../../utils/opengrep/demo-output.jq > output.json
```
