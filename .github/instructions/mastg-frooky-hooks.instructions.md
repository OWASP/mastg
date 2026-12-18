---
name: 'Writing MASTG Frooky Hook Files'
applyTo: 'demos/**/hooks*.yaml'
---

This guide defines how to write and use Frooky hook files in MASTG demos. Frooky (@MASTG-TOOL-0145) is a Frida-based dynamic analysis tool that uses YAML-based hook files, providing a declarative approach to method interception without writing custom Frida scripts.

### Version Requirements

- Python 3.12 or later
- A Frooky version newer than 0.9.0, installed as described in @MASTG-TOOL-0145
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
- `--format json` writes one readable JSON array instead of one event per line.

### Hook file format

Hook files are YAML files that declare which classes and methods to instrument.

The short form lists only the method names and hooks all their overloads:

```yaml
metadata:
  name: "MASTG-DEMO-0081: Sensitive User Data Sent to Firebase Analytics"
  platform: Android

hookCollections:
  - javaClass: com.google.firebase.analytics.FirebaseAnalytics
    hooks:
      - logEvent
```

The expanded form selects specific overloads, names their parameters, and adds settings:

```yaml
metadata:
  name: "MASTG-DEMO-0088: Runtime Detection of Root Detection Mechanisms"
  platform: Android

hookSettings:
  javaStackTrace: true # Shows which root check made the call
  maxStackFrames: 3
  callerFilter:
    - org.owasp.mastestapp.MastgTest

hookCollections:
  - javaClass: java.io.File
    hooks:
      - method: $init
        overloads:
          - params:
              - [ java.lang.String, pathname ]
```

Key fields:

- `metadata`: Describes the hook file. Set `name` to the demo ID and title, and `platform` to `Android` or `iOS`.
- `hookCollections`: List of classes to hook.
    - `javaClass`: Fully qualified class name. Write nested classes as in Java (for example, `android.security.keystore.KeyGenParameterSpec.Builder`). `*` matches within a package segment. Names with a `*` need `$` before nested classes (for example, `android.security.keystore.Key*$Builder`).
    - `hooks`: List of methods to intercept, each either a method name or an entry with `method`. Use `$init` for constructors. `*` matches any characters (for example, `putString*`).
        - `overloads`: Optional list of overloads to hook. Each has a `params` list whose types must match the signature exactly. Write a parameter as `type`, `[type, name]`, or `[type, name, {settings}]`. Write types as in Java, with full class names and without type arguments (for example, `java.util.Set`), and quote array types (for example, `"byte[]"`).
- `hookSettings`: Optional settings for capturing calls. Set them for the whole file, a hook collection, or a single hook.
    - `javaStackTrace`: Captures the Java stack trace. Off by default.
    - `maxStackFrames`: Maximum number of stack frames to capture. The default is 5.
    - `callerFilter`: List of callers to capture. For Java hooks, only calls with a `<class>.<method>` on the Java stack that contains one of the entries are captured. Entries are regular expressions, but a plain name is usually enough (for example, `org.owasp.mastestapp.MastgTest`). Write nested classes as in `javaClass` (for example, `androidx.security.crypto.EncryptedSharedPreferences.Editor`), and don't escape the dots before them.
- `decoderSettings`: Optional settings for decoding values. Set them at the same levels as `hookSettings`, or for a single parameter.
    - `maxItems`: Maximum number of items to decode. The default is 100. Increase it if values are cut off in the output.
    - `decoder`: Decoder to use, for example `string`, `hex`, `base64`, or `constants`, which shows constant names instead of numbers.

Native functions are hooked with `module` and `symbol` instead of `javaClass` and `method`. See the Frooky documentation linked in @MASTG-TOOL-0145 for native hooks and all other options.

### Output format

Frooky writes the captured events to `output.json` by default. With the options above, the file contains one JSON array with all events:

```json
[
  {
    "javaClass": "org.owasp.mastestapp.MastgTest",
    "method": "receiveString",
    "argsIn": [{ "name": "receivedString", "value": "Hello" }],
    "returnValue": { "value": "Hello" }
  }
]
```

Scripts that process the output (for example, `evaluate.sh`) must read it as an array, such as `jq '.[].method' output.json`. Without `--format json`, Frooky writes JSON Lines (NDJSON) instead.

### Best practices

- Keep hook files focused on the specific APIs relevant to the demo.
- Start with the short form. Use `overloads` only to select specific overloads, name parameters, or set parameter-specific settings.
- Name the parameters when this makes the output easier to understand.
- Enable `javaStackTrace` only when the demo needs to show where in the app a method is called, and keep `maxStackFrames` low.
- Use `callerFilter` to exclude calls that don't originate from the code relevant to the demo.
- The output JSON provides structured data that can be directly referenced in the demo's **Observation** section. For example as `{{ output.json }}`.

### Troubleshooting

- Ensure Frida server is running on the target device before executing frooky.
- Use `-f` for spawn mode when early instrumentation is needed.
- Use `-n` for attach mode when the app is already running.
- Use `-e` to print the captured events to the terminal, and `-vv` to show debug logs.
- Check that the class names, method names, and parameter types in `hooks.yaml` match the target app's actual implementation. Frooky reports hooks that it can't find.
- If frooky rejects the hook file or an option such as `--minimal`, check that `frooky --version` reports a version newer than 0.9.0.
