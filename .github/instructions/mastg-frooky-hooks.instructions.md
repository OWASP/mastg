---
name: 'Writing MASTG frooky Hook Files'
applyTo: 'demos/**/hooks*.yaml'
---

This guide defines how to write and use frooky hook files in MASTG demos. frooky (@MASTG-TOOL-0145) is a Frida-based dynamic analysis tool that uses YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

## Version Requirements

- Python 3.12 or later
- frooky 0.14.0rc2 or later, installed as described in @MASTG-TOOL-0145
- Frida server 17.32.3 or later running on the target device

## Location and naming

- Place hook files inside the demo folder and name them `hooks.yaml`.
- If multiple hook files are needed, use specific names (for example, `hooks_ssl.yaml`, `hooks_keystore.yaml`) and document which to run in the demo Steps and `run.sh`.
- Write one hook file per platform. frooky rejects a file with hooks for both Android and iOS.

Example: `demos/android/MASVS-CRYPTO/MASTG-DEMO-0058/hooks.yaml`

## Runtime and invocation

Typical spawn usage in `run.sh`:

```bash
#!/bin/bash
frooky -U -f org.owasp.mastestapp --minimal --format json hooks.yaml
```

- `--minimal` writes only the essential fields of each event: the hooked method, the `objectId` and `objectClass` of its object, its arguments, return value, exception, and stack trace. Events with the same `objectId` are about the same object. A value such as `com.example.Session@75da55a` ends with the same ID.
- `javaClass` is the class or interface from the hook file. `objectClass` is the actual class of the object, and only there if it is another one. For example, a hook on `android.content.SharedPreferences.Editor` has the `objectClass` `android.app.SharedPreferencesImpl.EditorImpl`.
- `--format json` writes one readable JSON array to `output.json` instead of one event per line to `output.ndjson`.

For all options, see [Command Line](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/cli.md) in the frooky documentation.

## Hook file format

Hook files are YAML files that declare which methods and native functions to hook.

This example shows three ways to hook a method or function. Each one gives frooky more information than the one before. Use the simplest one that produces the output the demo needs.

```yaml
metadata:
  id: MASTG-DEMO-xxxx
  name: Title of the Demo
  platform: Android

hookCollections:
  # 1. Only the name: hooks all overloads of a method, or a native function that frooky knows
  - javaClass: android.content.SharedPreferences.Editor
    hooks:
      - putString

  # 2. With parameters: hooks one overload and names its arguments in the output
  - javaClass: java.io.File
    settings:
      callerFilter: { startsWith: org.owasp.mastestapp. }
    hooks:
      - method: $init
        params:
          - [java.lang.String, pathname]

  # 3. With parameter settings: shows the name of the constant instead of its number
  - javaClass: android.webkit.WebSettings
    hooks:
      - method: setMixedContentMode
        params:
          - [int, mode, { decoder: { constant: { names: "MIXED_CONTENT_*" } } }]
```

Set `id` to the demo ID and `name` to the demo title. For all keys, settings, decoders, and filters, see [Hook Files](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md) in the frooky documentation. [Known Functions](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/known-functions.md) lists the native functions that only need a name.

frooky's Swift hooks are a preview. Prefer hooking an Objective-C API if it answers the same question. You can also hook a Swift class that extends `NSObject` as an [Objective-C class](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#swift-classes), but this misses the calls that Swift code makes directly, unless the method is `@objc dynamic`.

## Formatting

Write all hook files in the same way, so that they are easy to read and compare:

- Put a `# Docs: <url>` comment directly above each hook collection that hooks a public API, so that readers can check the signatures. Link the method if the collection hooks only one overload, and the class otherwise. The app's own classes don't need one. The examples in this guide leave it out to stay short.
- Write settings in block style, with one key per line. Use the inline form `{ key: value }` only for a single setting that isn't nested (for example, `returns: { decoder: hex }`).
- Put each parameter on its own line, also if there is only one. The settings of a parameter stay inline.
- If a parameter is too long for one line (for example, because of a long list), use the long form with `type`, `name`, and `settings` for all parameters of the hook. Put the signature of the overload in a comment above the hook, and break the list by groups of entries. Don't start a list inside another one (`- - int`), because its entries look like separate parameters.

    ```yaml
    - javaClass: android.content.pm.PackageManager
      hooks:
        # One overload: getPackageInfo(String packageName, int flags)
        - method: getPackageInfo
          params:
            - type: java.lang.String
              name: packageName
            - type: int
              name: flags
              settings:
                decoder:
                  bitmask:
                    names:
                      ["GET_*S", GET_META_DATA, GET_INSTRUMENTATION,
                       MATCH_SYSTEM_ONLY, MATCH_APEX, MATCH_DIRECT_BOOT_AWARE, MATCH_DIRECT_BOOT_UNAWARE]
    ```

- Don't put spaces inside square brackets (for example, `[int, opmode]`).
- Use quotes only where YAML needs them (for example, `"byte[]"`, `"*_MODE"`, or a selector that starts with `-`).
- Separate top-level keys and hook collections with an empty line.
- Set a setting once, at the highest level it applies to (hook file, hook collection, hook, or parameter), and override it only for exceptions. The closest level wins.
- Only add a comment if a hook or setting is really unclear without it (for example, why a filter skips certain keys). Don't describe what the YAML or the demo text already says, such as which calls a `callerFilter` matches.

## Output format

With the options above, frooky writes one JSON array with all events to `output.json`:

```json
[
  {
    "javaClass": "org.owasp.mastestapp.MastgTest",
    "method": "receiveString",
    "objectId": "c437358",
    "argsIn": [{ "type": "java.lang.String", "name": "receivedString", "value": "Hello" }],
    "returnValue": { "type": "java.lang.String", "value": "Hello" }
  }
]
```

Scripts that process the output (for example, `evaluate.sh`) must read it as an array, such as `jq '.[].method' output.json`. Without `--format json`, frooky writes JSON Lines (NDJSON) to `output.ndjson`. Without `--minimal`, the file also contains records about the session, so select the events with `select(.type == "call")`. For all fields of an event, see [Output Format](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/output.md).

## Best practices

These rules are about MASTG demos. For general advice, such as how to keep the app fast and stable, see [Best Practices](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/best-practices.md) in the frooky documentation.

How to choose the hooks:

- Start from the question that the demo must answer (for example, "does the app encrypt with AES in ECB mode?"), and hook the fewest methods that answer it.
- Write hooks that also work for other apps, not only for the sample. Name all constants that are valid for a parameter, and don't fit limits such as `maxLength` to the values in the sample. Only filters for the code of the app, such as a `callerFilter`, may be specific to it.
- Look up the exact class, method, and parameter types in the official documentation. A wrong name or type matches nothing.
- Hook where the value is readable: the method that receives the plaintext, key, or path, not a lower-level one that only sees bytes.
- Hook public [interfaces, protocols, and `abstract` classes](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#interfaces-and-abstract-classes) instead of private implementation classes. frooky automatically hooks all classes that implement or extend them. Add [`includeSubclasses: true`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#includesubclasses) when hooking a method of a non-abstract class that subclasses override.

    ```yaml
    # An interface: frooky hooks every implementation automatically
    - javaClass: javax.net.ssl.HostnameVerifier
      hooks:
        - method: verify
          params:
            - [java.lang.String, hostname]
            - [javax.net.ssl.SSLSession, session]

    # A method that subclasses override: includeSubclasses hooks the app's version
    - javaClass: android.webkit.WebViewClient
      includeSubclasses: true
      hooks:
        - onReceivedSslError
    ```

- Use only the method name if the method has no overloads and its values are self-explanatory, or if you want to hook all overloads. Add `params` to select one overload, to add parameter names to the output, or if a parameter needs a setting such as a decoder or filter. As `params` selects a single overload, check that you don't miss other overloads that the app may call.
- If overloads call each other, hooking all of them records the same call several times. Hook only the one that the others call, and say so in a comment.

Keep the output readable and free of noise:

- Decode [integer constants with `constant` and combined flags with `bitmask`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#constant-and-bitmask-decode-named-constants) instead of leaving raw numbers in the output. Add `class` if another class declares the constants. Choose the constants of the parameter with `names`, which takes a name, a pattern, or a list of them: if [several of them have the same value](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#java-hooks-constants-with-the-same-value), frooky logs a warning and shows the number. To find the valid constants, look for "Value is one of" (`constant`) or "Value is either 0 or a combination of" (`bitmask`) in the official documentation of the parameter.

    ```yaml
    - javaClass: android.security.keystore.KeyGenParameterSpec.Builder
      hooks:
        - method: $init
          params:
            - [java.lang.String, keystoreAlias]
            - [int, purposes, { decoder: { bitmask: { class: android.security.keystore.KeyProperties, names: "PURPOSE_*" } } }]
    ```

- Add a decoder only if the default output isn't sufficient. An object that frooky doesn't know is shown by its own text, such as its `toString()`, or else only by its class and ID (for example, `com.example.Session@75da55a`). If the demo needs its content, declare the class once in [`types`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/README.md#types-decode-all-values-of-a-type), and use [`call`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#call-call-methods-of-an-object) to show what its getters return, or [`fields`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#fields-choose-the-fields-to-decode) to show its fields. An entry in `types` applies to every value of that class in the same hook file, while a `decoder` on a parameter or return value applies only to that value. Neither `types` nor `settings` affects other hook files in the same run. See [Settings Precedence](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#settings-precedence).

    ```yaml
    types:
      javax.net.ssl.SSLSession: { decoder: { call: [getProtocol, getCipherSuite] } }

    hookCollections:
      - javaClass: javax.net.ssl.HostnameVerifier
        hooks:
          - verify
    ```

- Declare the types of a native library in `types` if frooky doesn't know them: its [own names for basic types](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/README.md#types-decode-all-values-of-a-type), and its [structs](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/native.md#structs).
- Use [filters](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/event-filters.md#overview): `argFilter` or `returnFilter` to capture only certain values, and `callerFilter` to exclude calls that don't originate from the code relevant to the demo. Run once without the filter and compare the events, because dropped calls leave no trace in the output.

    ```yaml
    - javaClass: java.io.File
      settings:
        callerFilter: { startsWith: org.owasp.mastestapp. }
      hooks:
        - method: $init
          params:
            - [java.lang.String, pathname, { argFilter: { matches: "/su$" } }]
    ```

- Enable [stack traces](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/stack-traces.md) (`javaStackTrace` or `nativeStackTrace`) only when the demo needs to tell several callers apart or show the line of a call, and keep `maxStackFrames` low. To verify that the calls come from a known method or class, use `callerFilter` instead.

    ```yaml
    - module: libc.so
      settings:
        nativeStackTrace: true # Shows which library resolves the host name
        javaStackTrace: true # Shows which Java method called into the library
        maxStackFrames: 2
      hooks:
        - getaddrinfo
    ```

- Lower [`maxLength` or `maxItems`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/settings.md#maxitems-maxlength-and-maxdepth-limit-large-and-nested-values) if the start of a large value is sufficient.

Change values only if the demo must show how the app reacts to them:

- Use [`set`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/set-values.md) to replace an argument or a return value with a fixed one, such as a number, boolean, or string. The original method still runs. Use a Frida script for anything beyond a fixed value.

    ```yaml
    # A return value: the app believes that the device has a secure lock screen
    - javaClass: android.app.KeyguardManager
      hooks:
        - method: isDeviceSecure
          returns: { set: true }

    # An argument: WebView debugging stays enabled
    - javaClass: android.webkit.WebView
      hooks:
        - method: setWebContentsDebuggingEnabled
          params:
            - [boolean, enabled, { set: true }]
    ```

- Use `originalValue` in the output to see what frooky changed. It contains the value before the change, and `value` contains what the app or the method received instead. Values that frooky didn't change have no `originalValue`.

    ```json
    "returnValue": { "type": "boolean", "originalValue": false, "value": true }
    ```

- Record the calls without `set` first, and add an `argFilter` or `callerFilter` if only some calls should change. A wrong value can crash the app.

Check the result:

- Validate the hook file with `frooky --validate hooks.yaml`. This doesn't need a device or app.
- Run the demo and check that frooky reports no hook as `not found`, `waiting`, or `skipped`, and logs no warnings. Missing events only prove that the app doesn't call a method if its hook was installed.
- Check that every event in `output.json` helps to answer the question, and that no relevant call is missing. Record `output.json` again after changing hooks, decoders, or filters.
- Reference the output in the demo's **Observation** section (for example, as `{{ output.json }}`).

## Troubleshooting

- Ensure Frida server is running on the target device before executing frooky.
- Use `-f` for spawn mode when early instrumentation is needed.
- Use `-n` for attach mode when the app is already running.
- Use `-e` to print the captured events to the terminal, and `-vv` to show debug logs.
- Check that the class names, method names, and parameter types in `hooks.yaml` match the target app's actual implementation. frooky reports a hook as `not found` if the class has no such method or overload, as `waiting` if the class isn't loaded yet or its name is wrong, and as `skipped` if it can't install the hook. See [If Nothing Is Recorded](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/cli.md#if-nothing-is-recorded).
- If frooky rejects the hook file or an option such as `--minimal`, check that `frooky --version` reports 0.14.0rc2 or later, and run `frooky --validate hooks.yaml` to see which key is invalid.
