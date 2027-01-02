---
platform: android
title: Runtime Use of Asymmetric Key Pairs Used For Multiple Purposes with frooky
id: MASTG-DEMO-0072
code: [kotlin]
test: MASTG-TEST-0308
---

## Sample

This sample uses the code from @MASTG-DEMO-0071 and takes a dynamic approach to intercept the cryptographic operations at runtime (including encryption, decryption, signing, and verification) to demonstrate the misuse of an asymmetric key pair for multiple purposes.

{{ ../MASTG-DEMO-0071/MastgTest.kt }}

## Steps

1. Install the app on a device (@MASTG-TECH-0005)
2. Make sure you have @MASTG-TOOL-0145 installed on your machine and the frida-server running on the device
3. Run `run.sh` to spawn the app with @MASTG-TOOL-0145
4. Click the **Start** button
5. Stop frooky by pressing `Ctrl+C` or `q`

{{ hooks.yaml # run.sh }}

## Observation

The output shows all usages of cryptographic operations.

{{ output.json }}

## Evaluation

The test fails because the same asymmetric key pair is used across different groups of cryptographic operations.

A single RSA key pair is performing both encryption and decryption, as well as signing and verification, which violates the requirement that an asymmetric key be restricted to one purpose class.

In the sample output:

- `KeyGenParameterSpec.Builder.$init` creates `MultiPurposeKey` with `purposes` decoded as `["PURPOSE_DECRYPT", "PURPOSE_ENCRYPT", "PURPOSE_SIGN", "PURPOSE_VERIFY"]`
- the private key instance (`android.security.keystore2.AndroidKeyStoreRSAPrivateKey`) is consistently identified by `@f621cc56`, appearing both in `Cipher.init` (`RSA/ECB/PKCS1Padding`) with `DECRYPT_MODE` and in `Signature.initSign` (`SHA256withRSA`)
- the matching public key instance (`com.android.org.conscrypt.OpenSSLRSAPublicKey`), identified by its identical `encoded` bytes (`0x30820122...`), appears both in `Cipher.init` (`RSA/ECB/PKCS1Padding`) with `ENCRYPT_MODE` and in `Signature.initVerify` (`SHA256withRSA`)

These two objects form one key pair in the Android Keystore. Their appearances across different operations show the misuse.
