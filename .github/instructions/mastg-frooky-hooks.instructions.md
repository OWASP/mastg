---
name: 'Writing MASTG Frooky Hook Files'
applyTo: 'demos/**/hooks*.yaml'
---

This guide defines how to write and use Frooky hook files in MASTG demos. Frooky (@MASTG-TOOL-0145) is a Frida-based dynamic analysis tool that uses YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

### Version Requirements

- Python 3.12 or later
- Frooky 0.13.0b5 or later, installed as described in @MASTG-TOOL-0145
- Frida server 17 or later running on the target device

### Location and naming

- Place hook files inside the demo folder and name them `hooks.yaml`.
- If multiple hook files are needed, use specific names (for example, `hooks_ssl.yaml`, `hooks_keystore.yaml`) and document which to run in the demo Steps and `run.sh`.

Examples:

- `demos/android/MASVS-CRYPTO/MASTG-DEMO-0058/hooks.yaml`
- iOS DEMO: TBD (currently no iOS demos use Frooky, and its iOS support is in beta)

### Runtime and invocation

Typical spawn usage in `run.sh`:

```bash
#!/bin/bash
frooky -U -f org.owasp.mastestapp --minimal --format json hooks.yaml
```

- `--minimal` writes only the essential fields of each event: the hooked method, its arguments, return value, exception, and stack trace.
- `--format json` writes one readable JSON array to `output.json` instead of one event per line to `output.ndjson`.

### Hook file format

Hook files are YAML files that declare which classes and methods to instrument.

The short form lists only the method names and hooks all their overloads:

```yaml
metadata:
  id: MASTG-DEMO-0081
  name: Sensitive User Data Sent to Firebase Analytics
  platform: Android

hookCollections:
  - javaClass: com.google.firebase.analytics.FirebaseAnalytics
    hooks:
      - logEvent
```

The expanded form selects a specific overload, names its parameters, and adds settings:

```yaml
metadata:
  id: MASTG-DEMO-0059
  name: SharedPreferences Sensitive Data Storage
  platform: Android

types:
  android.content.SharedPreferences.Editor: { decoder: hashCode }

hookCollections:
  - javaClass: android.content.SharedPreferences.Editor
    includeSubclasses: true
    settings:
      javaStackTrace: true # Shows where in the app the values are written
      maxStackFrames: 1
    hooks:
      - method: putString
        params: [[ java.lang.String, key ], [ java.lang.String, value ]]

  - javaClass: javax.crypto.Cipher
    hooks:
      - method: init
        params: [[ int, opmode, { decoder: { constant: { fields: "*_MODE" } } } ], [ java.security.Key, key ]]
```

Key fields:

- `metadata`: Describes the hook file. Set `id` to the demo ID, `name` to the demo title, and `platform` to `Android` or `iOS`.
- `hookCollections`: List of classes to hook.
    - `javaClass`: Fully qualified class name. Write nested classes as in Java (for example, `android.security.keystore.KeyGenParameterSpec.Builder`). `*` matches within a package segment (for example, `android.security.keystore.Key*.Builder`).
    - `includeSubclasses`: Optional boolean on `javaClass` (or `objcClass`). Set `includeSubclasses: true` when hooking an interface (for example, `android.content.SharedPreferences.Editor`), an `abstract` class (for example, `android.content.pm.PackageManager`), or an overridden base class (for example, `android.webkit.WebViewClient`). Events report the concrete class that ran in `javaClass`.
    - `hooks`: List of methods to intercept, each either a method name or an entry with `method`. Use `$init` for constructors. `*` matches any characters (for example, `putString*`). Without `params`, all overloads are hooked, and Frooky suppresses re-entrant overload or `super` delegation on the same object (for example, `Cipher.init` or `FileOutputStream.$init`).
        - `params`: Optional list of parameters. It selects the overload whose parameter types match exactly. For several overloads, write one entry with the same `method` for each. Write a parameter as `type`, `[type, name]`, or `[type, name, {settings}]`. Write types as in Java, with full class names and without type arguments (for example, `java.util.Set`), and quote array types (for example, `"byte[]"`).
        - `returns`: Optional settings for the return value (for example, `returns: { decoder: hex }`).
- `settings`: Optional settings for the hook file, a hook collection, or a single hook. The closest level wins, and limit settings flow into nested values (`settings` and `types` never affect other hook files in the same run).
    - `javaStackTrace`: Captures the Java stack trace, starting with the caller of the hooked method. Off by default.
    - `maxStackFrames`: Maximum number of stack frames to capture. The default is 5.
    - `callerFilter`: Captures only calls with a matching `<class>.<method>` on the Java stack. It takes one condition: `equals`, `startsWith`, `contains`, `matches` (a regular expression), or `not`. End a class or package with a dot (for example, `{ startsWith: org.owasp.mastestapp.MastgTest. }`), because `startsWith` otherwise also matches longer names.
    - `maxLength`: Maximum number of characters of a text or bytes of a buffer. The default is 1000.
    - `maxItems`: Maximum number of elements of a list or map. The default is 100.
- Settings of a single parameter or return value:
    - `decoder`: How to show the value (applies only to that single value). Most values don't need one. Useful decoders are `string`, `hex`, `base64`, `{ constant: { fields: "*_MODE" } }`, which shows the name of a constant of the hooked class (including superclasses and interfaces) instead of its number, `bitmask`, which does the same for combined flags, `{ fields: [name] }`, which shows only the named fields of an object, and `{ call: [getter] }`, which calls zero-argument methods (including Objective-C protocol getters).
    - `argFilter` (parameters) and `returnFilter` (return values): Capture only calls with a matching value (for example, `{ argFilter: { startsWith: /data/ } }`), or `{ fields: { <name>: <condition> } }` to match specific fields of an object, map, or struct (for example, `{ argFilter: { fields: { isForMainFrame: { equals: true } } } }`).
- `types`: Optional decoders for all values of a class, its subclasses, and the classes that implement it within this hook file (for example, `android.content.SharedPreferences.Editor: { decoder: hashCode }`, which shows only the class of the object). Use it for objects that add noise to the output.

Native functions are hooked with `module` and `symbol` instead of `javaClass` and `method`. See the Frooky documentation linked in @MASTG-TOOL-0145 for native hooks and all other options.

### Output format

With the options above, Frooky writes one JSON array with all events to `output.json`:

```json
[
  {
    "javaClass": "org.owasp.mastestapp.MastgTest",
    "method": "receiveString",
    "argsIn": [{ "type": "java.lang.String", "name": "receivedString", "value": "Hello" }],
    "returnValue": { "type": "java.lang.String", "value": "Hello" }
  }
]
```

Scripts that process the output (for example, `evaluate.sh`) must read it as an array, such as `jq '.[].method' output.json`. Without `--format json`, Frooky writes JSON Lines (NDJSON) to `output.ndjson`. Without `--minimal`, the file also contains records about the session, so select the events with `select(.type == "call")`.

### Best practices

- Keep hook files focused on the specific APIs relevant to the demo.
- Hook public interfaces, `abstract` classes, and base classes with `includeSubclasses: true` instead of private implementation classes.
- Prefer the expanded form (`method` + `params`) with parameter names, as only `params` adds parameter names to the output; use the short form when you want to hook all overloads or when a single parameter is self-explanatory.
- Decode integer constants and flags with `constant` or `bitmask` instead of leaving raw numbers in the output.
- Validate the hook file with `frooky --validate hooks.yaml`. This doesn't need a device or app.
- Enable `javaStackTrace` only when the demo needs to show where in the app a method is called, and keep `maxStackFrames` low.
- Use `callerFilter` to exclude calls that don't originate from the code relevant to the demo.
- The output JSON provides structured data that can be directly referenced in the demo's **Observation** section. For example as `{{ output.json }}`.

### Troubleshooting

- Ensure Frida server is running on the target device before executing frooky.
- Use `-f` for spawn mode when early instrumentation is needed.
- Use `-n` for attach mode when the app is already running.
- Use `-e` to print the captured events to the terminal, and `-vv` to show debug logs.
- Check that the class names, method names, and parameter types in `hooks.yaml` match the target app's actual implementation. Frooky reports hooks that it can't find.
- If frooky rejects the hook file or an option such as `--minimal`, check that `frooky --version` reports 0.13.0b5 or later, and run `frooky --validate hooks.yaml` to see which key is invalid.
