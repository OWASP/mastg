---
platform: android
title: Using SharedPreferences to Write Sensitive Data Unencrypted to the App Sandbox
id: MASTG-DEMO-0059
code: [kotlin]
test: MASTG-TEST-0287
kind: fail
---

## Sample

The sample app stores sensitive data in `SharedPreferences`, which writes XML files inside the app's private sandbox storage.

Under normal Android sandboxing, other apps cannot directly read these files. However, if the app data directory becomes accessible, for example on a rooted or compromised device or through backup extraction, any unencrypted values stored in these XML files can be read directly.

The app stores the following sensitive data using the `SharedPreferences` API, both with and without encryption:

- An AWS key is stored encrypted
- A GitHub token is stored unencrypted
- A set of PEM-encoded private keys is stored unencrypted

When encryption is performed, it uses a securely generated key stored in the Android KeyStore.

{{ MastgTest.kt }}

On a rooted device, you can inspect the shared preferences file created in the app sandbox. For example, run the following command:

```sh
adb shell su -c 'cat /data/data/org.owasp.mastestapp/shared_prefs/MasSharedPref_Sensitive_Data.xml'
```

Which returns:

{{ MasSharedPref_Sensitive_Data.xml }}

The unencrypted token and private-key values are visible in the XML file if the app data directory can be accessed.

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with Frida
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

These are the relevant methods we are hooking to detect the use of `SharedPreferences` to write strings:

- [`SharedPreferences.Editor.putString(...)`](https://developer.android.com/reference/android/content/SharedPreferences.Editor#putString(java.lang.String,%20java.lang.String))
- [`SharedPreferences.Editor.putStringSet(...)`](https://developer.android.com/reference/android/content/SharedPreferences.Editor#putStringSet(java.lang.String,%20java.util.Set))

Our hooks also trace these methods to help determine whether the written values are encrypted, and whether Base64 encoding is used to convert the encrypted data to strings:

- [`javax.crypto.Cipher.doFinal(...)`](https://developer.android.com/reference/javax/crypto/Cipher#doFinal(byte[]))
- [`android.util.Base64.encodeToString(...)`](https://developer.android.com/reference/android/util/Base64#encodeToString(byte[],%20int))

The `callerFilter` only records calls that come from the `mastgTest` method, either directly or through other methods such as `encrypt`. If you don't know where an app writes its data, leave out the filter and enable `javaStackTrace` instead.

{{ hooks.yaml # run.sh }}

## Observation

The output shows all instances of strings written via `SharedPreferences` that were found at runtime.

{{ output.json }}

## Evaluation

The test fails because secrets are written to SharedPreferences without encryption.

In `output.json` we can identify several entries that use the `SharedPreferences` API to write strings to the app's local sandbox—in this case, to `/data/data/org.owasp.mastestapp/shared_prefs/MasSharedPref_Sensitive_Data.xml`.

Determining if a string is encrypted or not, especially with crypto keys can be challenging.

### Option 1: High level trace inspection

After slightly processing the output using `jq`, we can get a high level view of the relevant calls, which can help us identify unencrypted secrets.

{{ evaluation.txt # evaluate.sh }}

Here we can see that:

- the value `ghp_1234567890a...` is not preceded by any Cipher calls when written via `putString`.
- the value of `EncryptedAwsKey` is preceded by a call to `Cipher.doFinal` when written via `putString`.
- the set of values `MIIEvAIBADAN...` and `gJXS9EwpuzK8...` are also not preceded by any Cipher calls when written via `putStringSet`.

### Option 2: Pattern matching

At this point you could use a secrets detection tool such as @MASTG-TOOL-0144 to try to detect any secrets present in cleartext or encoded.

```sh
cat ./output.json | gitleaks -v stdin

    ○
    │╲
    │ ○
    ○ ░
    ░    gitleaks

Finding:     -----BEGIN PRIVATE KEY-----\nMIIEvAIBADANBgkqhkiG9w0BAQEFAASCAmIwggJeAgEAAoGBALfX7kbfFv3pc3JjOHQ=\n-----END PRIVATE KEY-----
Secret:      -----BEGIN PRIVATE KEY-----\nMIIEvAIBADANBgkqhkiG9w0BAQEFAASCAmIwggJeAgEAAoGBALfX7kbfFv3pc3JjOHQ=\n-----END PRIVATE KEY-----
RuleID:      private-key
Entropy:     4.884846

Finding:     -----BEGIN PRIVATE KEY-----\ngJXS9EwpuzK8U1TOgfplwfKEVngCE2D5FNBQWvNmuHHbigmTCabsA=\n-----END PRIVATE KEY-----
Secret:      -----BEGIN PRIVATE KEY-----\ngJXS9EwpuzK8U1TOgfplwfKEVngCE2D5FNBQWvNmuHHbigmTCabsA=\n-----END PRIVATE KEY-----
RuleID:      private-key
Entropy:     4.945110

Finding:     AKIAABCDEFGHIJKLMNOP
Secret:      AKIAABCDEFGHIJKLMNOP
RuleID:      aws-access-token
Entropy:     3.884184

Finding:     ghp_1234567890abcdefghijklmnopqrstuvABCD
Secret:      ghp_1234567890abcdefghijklmnopqrstuvABCD
RuleID:      github-pat
Entropy:     5.171928
```

The AWS key `AKIAABCDEFGHIJKLMNOP` is a false positive. The tool finds it in the input of `Cipher.doFinal`, not in a value written to `SharedPreferences`. The other findings are values written by `putString` and `putStringSet`, so they are stored unencrypted.

#### Option 3: Detailed trace inspection

The provided `output.json` in this case allows you to trace the written values back to cryptographic method calls and this way find out whether they are encrypted. For example, let's analyze the value of `EncryptedAwsKey`:

- The value written via `putString` is the return value of `Base64.encodeToString`.
- The `input` of `Base64.encodeToString` is the 12-byte IV followed by the return value of `Cipher.doFinal`.
- The `input` of `Cipher.doFinal` is the plaintext AWS key `AKIAABCDEFGHIJKLMNOP`.

However, we cannot find any calls to `Base64.encodeToString` or `Cipher.*` for the `UnencryptedPreSharedKeys` values written by `putStringSet` (`MIIEvAIBADAN...` and `gJXS9EwpuzK8...`).

#### Option 4: Manual reverse engineering

You can confirm this by reverse engineering the app and inspecting the code. The `callerFilter` in `hooks.yaml` shows which method the calls come from. Open the `org.owasp.mastestapp.MastgTest.mastgTest` method and trace back the values passed to `putString` and `putStringSet` to determine whether they are encrypted.
