---
name: 'Writing MASTG frooky Hook Files'
applyTo: 'demos/**/hooks*.yaml'
---

This guide defines how to write and use frooky hook files in [MASTG demos](mastg-demo.instructions.md). frooky (@MASTG-TOOL-0145) is a Frida-based dynamic analysis tool that uses YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

!!! tip "Writing your own hook files"
    This guide is only about MASTG demos. To write hook files for other purposes, such as testing your own app, see the [Best Practices](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/best-practices.md) in the frooky documentation. They also cover what matters less in a demo, such as how to keep the app fast and stable.

## Location and naming

- Place hook files inside the demo folder and name them `hooks.yaml`.
- Prefer one hook file per weakness that the demo demonstrates, so that readers can understand it by reading one compact file.
- If a demo has several hook files, name them after what they show (for example, `hooks_ssl.yaml`, `hooks_keystore.yaml`) and document which to run in the demo Steps and `run.sh`.
- Write one hook file per platform. frooky rejects a file with hooks for both Android and iOS.

Example: `demos/android/MASVS-CRYPTO/MASTG-DEMO-0058/hooks.yaml`

## Runtime and invocation

[Validate](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#validation-and-autocompletion) the hook file before you run it. This doesn't need a device or app:

```bash
frooky --validate hooks.yaml
```

Then run frooky with this command in `run.sh`:

```bash
#!/bin/bash
frooky -U -f org.owasp.mastestapp --minimal --format json hooks.yaml
```

- On iOS, the app ID is `org.owasp.mastestapp.MASTestApp-iOS`.
- [`--minimal`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/output.md#minimal-output) writes only the essential fields of each event, such as the hooked method, its arguments, and its return value.
- [`--format json`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/output.md#json-output) writes one readable JSON array to `output.json`.

For all options, see [Command Line](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/cli.md) in the frooky documentation.

## Hook file structure

Hook files are YAML files that declare which methods and native functions to hook. This is their basic structure:

```yaml
metadata:
  id: MASTG-DEMO-xxxx
  name: Title of the Demo
  platform: Android

# Global settings: apply to all hooks in this file, unless a closer setting overrides them
settings:
  callerFilter: { startsWith: org.owasp.mastestapp. } # On iOS: { startsWith: MASTestApp }

hookCollections:
  # Java, native, Objective-C, or Swift hooks
```

In [`metadata`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#metadata), set `id` to the demo ID and `name` to the demo title. `hookCollections` contains the hooks, grouped by the class or native library that they belong to. [Hook formatting](#hook-formatting) shows how to write them.

For all keys, settings, decoders, and filters, see [Hook Files](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md) in the frooky documentation.

## Hook formatting

Readers should see at a glance which overload a hook records, what its signature is, and which settings and decoders it has. Write all hooks in the following forms. Use the simplest one that produces the output the demo needs.

Each entry below `hookCollections` is a [hook collection](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#hookcollections). It starts with a class (`javaClass`, `objcClass`, or `swiftType`) or a native library (`module`), followed by its `hooks`.

### Simple hook

Write only the name of the method or function. Prefer this form if it doesn't record additional events, such as calls of overloads that the demo doesn't need. For Java and Objective-C methods, the output then has no parameter names.

```yaml
hookCollections:
  # Docs: https://developer.apple.com/documentation/cryptokit/insecure/md5/finalize()
  - swiftType: CryptoKit.Insecure.MD5
    hooks:
      - finalize
```

This form also works for native functions that frooky knows. See [Known Functions](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/known-functions.md).

### One overload

If a simple hook would record additional events, hook only the overload that the demo needs: write its signature below [`params`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#parameters-and-return-values), with one line per parameter: `[type, name]`. Always add the names, as the output shows them next to the values.

```yaml
hookCollections:
  # Docs: https://developer.android.com/reference/android/content/pm/PackageManager#getPackageInfo(java.lang.String,%20int)
  - javaClass: android.content.pm.PackageManager
    hooks:
      - method: getPackageInfo
        params:
          - [String, packageName]
          - [int, flags]
```

- Copy names and types from the official documentation. frooky doesn't notice a wrong C type and shows a wrong value.
- Write [Java types](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#java-types) without the package (`String`), unless frooky warns that several overloads fit. Don't use Frida's types (`[B`) or `--frida-types`.
- Write `$init` as the method to hook a Java constructor.
- If the method has other overloads, put the signature in a comment, and check if the app calls the others too.
- In [Swift](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#swift-types), the argument labels usually select the overload: `init(base64Encoded:options:)`. Add `params` only if they aren't enough.

C functions and Objective-C methods have no overloads. Only write their parameters, in the same way, if one of them needs a setting or decoder. A [C function](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#c-functions) that frooky doesn't know always needs them, and the type of its return value in `returns`. Otherwise, the output only shows that it was called.

### Settings

Write the [settings](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#all-settings) of a parameter in braces after its type and name: `[type, name, { settings }]`. In this Objective-C example, `bytes` is a pointer, which doesn't say how much data it points to. With [`slice`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/settings.md#slice-decode-only-the-part-with-the-data), the output shows as many bytes as the parameter `length` says.

```yaml
hookCollections:
  # Docs: https://developer.apple.com/documentation/foundation/nsdata/datawithbytes:length:
  - objcClass: NSData
    hooks:
      - method: "+dataWithBytes:length:"
        params:
          - [const void *, bytes, { slice: { length: length } }]
          - [NSUInteger, length]
```

- Write the settings of a parameter, a return value, or a type in `types` inline (for example, `returns: { decoder: hex }`). Write all other settings in block style, with one setting per line.
- Set a setting once, at the highest level it applies to (hook file, hook collection, hook, or parameter), and override it only for exceptions. The [closest level wins](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-files.md#settings-precedence).
- In a file with Java and native hooks, set the [`callerFilter`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/event-filters.md#filter-by-caller) for each hook collection. Java hooks compare the methods on the call stack, and all other hooks the name of the library or app that calls directly.

### Named decoder

A [named decoder](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#overview) defines how a value is shown in the output. In this native example, `u` points to the passphrase of a private key. By default, frooky only shows the address of a `void *`. With [`string`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#string-decode-bytes-as-text), the output shows the text. By default, `string` reads a pointer as a NUL-terminated C string. If the text has no NUL byte at its end, add a `slice` with its `length` as seen in the example above.

```yaml
hookCollections:
  # Docs: https://docs.openssl.org/master/man3/PEM_read_bio_PrivateKey/
  - module: libcrypto.so
    hooks:
      - symbol: PEM_read_bio_PrivateKey
        params:
          - [BIO *, bp]
          - [EVP_PKEY **, x]
          - [pem_password_cb *, cb]
          - [void *, u, { decoder: string }]
        returns: EVP_PKEY *
```

### Long settings

If the settings of a parameter are too long for one line, such as the constants of a [`bitmask`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#constant-and-bitmask-decode-named-constants), break the line inside the braces, so that the type and name stay together.

```yaml
hookCollections:
  # Docs: https://developer.android.com/reference/android/content/pm/PackageManager#getPackageInfo(java.lang.String,%20int)
  - javaClass: android.content.pm.PackageManager
    hooks:
      - method: getPackageInfo
        params:
          - [String, packageName]
          - [int, flags, { decoder: { bitmask: { names: [
              GET_*S, GET_META_DATA, GET_INSTRUMENTATION,
              MATCH_SYSTEM_ONLY, MATCH_APEX, MATCH_DIRECT_BOOT_AWARE, MATCH_DIRECT_BOOT_UNAWARE
            ] } } }]
```

### Comments, quotes, and empty lines

- Put a `# Docs: <url>` comment directly above each hook collection that hooks a public API, so that readers can check the signatures. Link the method if you hook only one overload, and the class otherwise.
- Only add other comments if a hook or setting is really unclear without them (for example, why a filter skips certain keys). Don't describe what the YAML or the demo text already says, such as which calls a `callerFilter` matches.
- Use quotes only where YAML needs them (for example, `"byte[]"`, `"*_MODE"`, or a selector that ends with `:`).
- Separate top-level keys and hook collections with an empty line.

## Output format

With the command above, frooky writes one JSON array with all events to `output.json`. In this example, an app encrypts the text `We ❤️ MAS`:

```json
[
  {
    "javaClass": "javax.crypto.Cipher",
    "method": "doFinal",
    "objectId": "4c8c346",
    "argsIn": [
      { "type": "byte[]", "name": "input", "value": "We ❤️ MAS" },
      { "type": "int", "name": "inputOffset", "value": 0 },
      { "type": "int", "name": "inputLen", "value": 13 }
    ],
    "argsOut": [
      { "type": "byte[]", "name": "output", "value": "0x47b868aac7303c240987090f1fd2b680" }
    ],
    "returnValue": { "type": "int", "value": 16 }
  }
]
```

| Field | Shows |
| --- | --- |
| `javaClass`, `method` | What was called. Other hooks have `objcClass`, `swiftType`, or `module` and `symbol`. |
| [`objectId`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/output.md#objectid) | The object that the method was called on. Events with the same ID belong together, such as the `init` and `doFinal` calls of a `Cipher`. Static methods have none: set `returns: { objectId: true }` on `getInstance` to link it to them. |
| `argsIn` | The arguments when the method was called, here the plaintext. |
| `argsOut` | The arguments that the method wrote its result into, here the ciphertext. Set [`direction: out`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/settings.md#direction-declare-the-time-of-decoding) on these parameters. |
| `returnValue` | What the method returned, here the number of encrypted bytes. |

Scripts that process the output (for example, `evaluate.sh`) must read it as an array, such as `jq '.[].method' output.json`. For all fields of an event, see [Output Format](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/output.md).

## Best practices

A MASTG demo demonstrates one weakness in a sample application. Its hook file and output must be simple, clear, and free of noise, so that readers understand the weakness at a glance. This is more important than covering every case, unlike in hook files for general use or for vulnerability scanners.

### Demonstrate one weakness

Start from the question that the demo must answer (for example, "does the app encrypt with AES in ECB mode?"), and hook the fewest methods that answer it.

### Hook the right class

- Hook public APIs, so that the hooks also work for other apps. Only filters may be specific to the sample.
- Hook [interfaces, protocols, and `abstract` classes](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#interfaces-and-abstract-classes), not the private classes that implement them. frooky finds those automatically.
- Add [`includeSubclasses: true`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#includesubclasses) for a method that the app overrides in a subclass, or if a hook on an iOS class such as `UIPasteboard` records nothing.
- On iOS, use `objcClass`, also if the app is written in Swift: `UserDefaults` is `NSUserDefaults`. Only use [`swiftType`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/hook-declaration.md#swift-hooks-preview) for APIs that exist only in Swift, such as CryptoKit.

    ```yaml
    # Docs: https://developer.android.com/reference/javax/net/ssl/HostnameVerifier#verify(java.lang.String,%20javax.net.ssl.SSLSession)
    - javaClass: javax.net.ssl.HostnameVerifier
      hooks:
        - verify

    # Docs: https://developer.android.com/reference/android/webkit/WebViewClient#onReceivedSslError(android.webkit.WebView,%20android.webkit.SslErrorHandler,%20android.net.http.SslError)
    - javaClass: android.webkit.WebViewClient
      includeSubclasses: true
      hooks:
        - onReceivedSslError
    ```

### Make the values readable

- Hook where the value is readable: the method that receives the plaintext, key, or path, not a lower-level one that only sees bytes.
- Add a decoder only if the [default output](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/README.md#how-frooky-chooses-a-decoder) isn't sufficient.
- Show the [names of constants](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#constant-and-bitmask-decode-named-constants) instead of numbers. Use `constant` if the official documentation says "Value is one of", and `bitmask` if it says "Value is either 0 or a combination of". Select the constants with `names`, and add `class` if another class declares them.

    ```yaml
    # Docs: https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec.Builder#Builder(java.lang.String,%20int)
    - javaClass: android.security.keystore.KeyGenParameterSpec.Builder
      hooks:
        - method: $init
          params:
            - [String, keystoreAlias]
            - [int, purposes, { decoder: { bitmask: { class: android.security.keystore.KeyProperties, names: PURPOSE_* } } }]
    ```

- If the output shows an object only by its class and ID (for example, `com.example.Session@75da55a`), use [`call`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/named-decoders.md#call-call-methods-of-an-object) to show what its getters return. Declare it once in [`types`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/README.md#types-decode-all-values-of-a-type) for all values of this class.

    ```yaml
    types:
      SSLSession: { decoder: { call: [getProtocol, getCipherSuite] } }

    hookCollections:
      # Docs: https://developer.android.com/reference/javax/net/ssl/HostnameVerifier#verify(java.lang.String,%20javax.net.ssl.SSLSession)
      - javaClass: javax.net.ssl.HostnameVerifier
        hooks:
          - verify
    ```

### Minimize noise in the output

- Use [filters](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/event-filters.md#overview) to record only the calls that matter: `callerFilter` for calls from certain code, `argFilter` for certain arguments, and `returnFilter` in `returns` for certain return values. Run once without the filter to see what it drops.
- End a package in a `callerFilter` with a dot. Without it, `org.owasp.mastestapp` also matches `org.owasp.mastestapp2`.

    ```yaml
    # Docs: https://developer.android.com/reference/java/io/File#File(java.lang.String)
    - javaClass: java.io.File
      settings:
        callerFilter: { startsWith: org.owasp.mastestapp. }
      hooks:
        - method: $init
          params:
            - [String, pathname, { argFilter: { matches: /su$ } }]
    ```

- Don't record the same call twice, such as with `- init` next to an `init` with `params`. If overloads call each other, hook only the one that the others call, and say so in a comment.
- Record a [stack trace](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/stack-traces.md) (`javaStackTrace`, or `nativeStackTrace` on iOS) only if the demo must show where a call comes from, and keep `maxStackFrames` low. To only record calls from certain code, use `callerFilter`.
- Lower [`maxLength` or `maxItems`](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/decoders/settings.md#maxitems-maxlength-and-maxdepth-limit-large-and-nested-values) if the start of a large value is sufficient.

### Check the output

- Check that every event in `output.json` helps to answer the question of the demo, and that no relevant call is missing.
- Record `output.json` again after every change to the hook file.
- Reference the output in the demo's **Observation** section (for example, as `{{ output.json }}`).

## Troubleshooting

- Ensure Frida server is running on the target device before executing frooky. It should have the Frida version that `frooky --version` shows, see [Requirements](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/android.md#requirements).
- Use `-e` to print the captured events to the terminal, and `-vv` to show debug logs.
- Check that the class names, method names, and parameter types in `hooks.yaml` match the target app's actual implementation. frooky reports a hook as `not found` if the class has no such method or overload, as `waiting` if the class isn't loaded yet or its name is wrong, and as `skipped` if it can't install the hook. See [If Nothing Is Recorded](https://github.com/frooky-org/frooky/blob/v0.14.0rc2/docs/cli.md#if-nothing-is-recorded).
- If frooky rejects the hook file or an option such as `--minimal`, check that `frooky --version` reports 0.14.0rc2 or later, and run `frooky --validate hooks.yaml` to see which key is invalid.
