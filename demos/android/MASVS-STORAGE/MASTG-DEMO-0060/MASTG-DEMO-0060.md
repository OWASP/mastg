---
platform: android
title: App Writing Sensitive Data to Sandbox using EncryptedSharedPreferences
id: MASTG-DEMO-0060
code: [kotlin]
test: MASTG-TEST-0287
kind: pass
---

## Sample

The code snippet below shows sample code which stores sensitive data using `String` and `StringSet` from `EncryptedSharedPreferences`.

!!! Warning

    The **Jetpack security crypto library**, including the `EncryptedFile` and  `EncryptedSharedPreferences` classes, has been [deprecated](https://developer.android.com/privacy-and-security/cryptography#jetpack_security_crypto_library). However, since an official replacement has not yet been released, we recommend using these classes until one is available.

{{ MastgTest.kt # build.gradle.kts.libs }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with Frida
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

{{ hooks.yaml # run.sh }}

## Observation

The output shows all strings written via `SharedPreferences.Editor` that were found at runtime. Each secret appears in two calls with a different `objectClass`:

- `androidx.security.crypto.EncryptedSharedPreferences.Editor` receives the plaintext from the app.
- `android.app.SharedPreferencesImpl.EditorImpl` receives the encrypted key and value, which are written to the file. `EncryptedSharedPreferences` makes this call internally, so it returns first and comes first in the output.

{{ output.json }}

## Evaluation

This test **passes** because sensitive data is stored using `EncryptedSharedPreferences`, which encrypts both keys and values at rest. The plaintext secrets in the output are only its input. All keys and values that reach `EditorImpl` are encrypted.

To confirm this, run the following command on a rooted device:

```sh
adb shell su -c 'cat /data/data/org.owasp.mastestapp/shared_prefs/MasSharedPref_Sensitive_Data.xml'
```

Which returns:

{{ MasSharedPref_Sensitive_Data.xml }}

The file contains the same encrypted keys and values as the `EditorImpl` calls in the output. An attacker who only gets a copy of this file can't read the secrets, because the key that protects them is stored in the Android KeyStore.
