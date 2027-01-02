---
id: MASTG-DEMO-0139
title: Path Traversal via Malicious ContentProvider Filename
platform: android
code: [kotlin, xml]
test: MASTG-TEST-0375
kind: fail
---

## Sample

The following sample app requests a file using a custom implicit intent (`org.owasp.mastestapp.REQUEST_FILE`) and handles the result in `onActivityResult`. The selected app controls the returned `Intent` data and the provider metadata that the app reads through `ContentResolver.query`.

The app reads `OpenableColumns.DISPLAY_NAME` from the returned `ContentProvider` and uses it directly as the filename for a `File` under `filesDir/public/`. A malicious app can return a `content://` URI with a display name such as `../private/secret.txt`, causing the victim app to write outside the intended `public/` directory.

{{ MastgTest.kt # AndroidManifest.xml }}

!!! note
    @MASTG-DEMO-0141 provides an example attacker app that handles `org.owasp.mastestapp.REQUEST_FILE` and returns a `content://` URI with a provider-controlled display name. It demonstrates how an attacker-controlled app can control data returned to this sample app's implicit intent result.

## Steps

1. Use @MASTG-TECH-0005 to install the app.
2. Use @MASTG-TECH-0005 to install the attacker app from @MASTG-DEMO-0141 on the same device.
3. Make sure @MASTG-TOOL-0145 can connect to the app, for example via frida-server or Frida Gadget.
4. Use @MASTG-TECH-0043 by running `run.sh` with @MASTG-TOOL-0145 to hook the relevant API calls.
5. Click the **Start** button to request a file from another app through an implicit intent. If Android asks which app to use, select the attacker app.
6. Stop frooky by pressing `Ctrl+C` or `q`.

{{ hooks.yaml # run.sh }}

## Observation

The output shows how the app reads the returned data and which file API calls it reaches. The `callerFilter` in `hooks.yaml` only records calls that come from `VulnerableActivity.onActivityResult`:

- `ContentResolver.query` is called with the returned URI `content://org.owasp.mastestapp.attacker.provider/fakeFile`, which belongs to the attacker app. It returns a cursor.
- `CursorWrapper.getString` is called on this cursor, as its `objectId` is the one in the return value of `query`. It returns `../private/secret.txt`.
- `java.io.File.$init` is called with base directory `/data/user/0/org.owasp.mastestapp/files` and filename `public`.
- `java.io.File.$init` is called with base directory `/data/user/0/org.owasp.mastestapp/files/public` and filename `../private/secret.txt`.
- `java.io.FileOutputStream.$init` is called with `/data/user/0/org.owasp.mastestapp/files/public/../private/secret.txt`.

{{ output.json }}

## Evaluation

The test case fails because data returned from an external intent result reaches a file write operation without validation or sanitization.

The returned filename comes from `OpenableColumns.DISPLAY_NAME`, which is provider-controlled metadata obtained through `ContentResolver.query`. The app uses this value directly in `File(publicDir, fileName)` and then writes to the resulting path with `FileOutputStream`.

The hook output shows that the provider of the attacker app returns `../private/secret.txt` and that the app passes this untrusted value on unchanged, which causes the destination path to become `files/public/../private/secret.txt`. No validation is performed before use: the app does not verify the returned URI/provider, reject path separators, normalize and check the canonical destination path, or otherwise constrain the filename to the intended `public/` directory, amongst other possible validations.
