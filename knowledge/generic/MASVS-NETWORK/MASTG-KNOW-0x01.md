---
masvs_category: MASVS-NETWORK
platform: generic
title: Server Trust Evaluation
---

Mobile applications rely on Transport Layer Security (TLS) to encrypt communication and authenticate remote servers. During the TLS handshake, the mobile platform performs server trust evaluation to verify that the server certificate is authentic, valid, and issued by a trusted entity.

Operating systems come pre-installed with a system trust store containing over 200 root Certificate Authorities (CAs). By default, mobile platforms validate incoming server certificates against these trusted roots, verifying chain continuity, validity dates, basic constraints, and hostname matching.

Applications can customize server trust evaluation in two primary ways:

- **Extending Trust:** Adding custom trust anchors to accept internal or private CAs and self-signed certificates that the operating system does not trust by default.
- **Restricting Trust (Identity Pinning):** Limiting accepted identities to specific public keys or certificates to protect against compromised or rogue CAs.

## Platform Trust and CA Limitations

Relying exclusively on the platform's default trust store means trusting any certificate issued by any of the pre-installed root CAs. If a CA is compromised or misuses its authority, it can issue fraudulent certificates that pass standard validation:

- **eMudhra (2026):** Intermediate CA keys generated with weak randomness allowed unauthorized parties to reconstruct private keys and sign certificates.
- **CNNIC / MCS Holdings (2015):** An intermediate CA key installed in a man-in-the-middle proxy issued unauthorized certificates for third-party domains.
- **DigiNotar (2011):** Fraudulent certificates issued by a compromised CA were used to intercept user traffic.

Additionally, users, Mobile Device Management (MDM) solutions, or software on a rooted/jailbroken device can install custom CA certificates into the operating system's trust store.

### Platform Defenses

Platforms provide out-of-band security mechanisms to mitigate CA compromise without requiring full OS upgrades:

- **Certificate Revocation and Blocklists:** Apple and Google distribute certificate and key blocklist updates directly to devices. However, protection depends on the device receiving the update and the application's network stack applying it.
- **Certificate Transparency (CT):** Requires publicly trusted certificates to be submitted to public, append-only logs. Platforms that enforce CT reject certificates lacking valid Signed Certificate Timestamps (SCTs).

The following table summarizes platform defenses across OS versions and the protection provided by identity pinning:

| Platform / Configuration | Platform Defense | Protection Provided by Pinning |
| --- | --- | --- |
| iOS 12.1+ | CT enforced by default | Protects if a fraudulent certificate is logged or CT is bypassed |
| iOS < 12.1 | OS blocklist updates only | Closes the window until the device receives the blocklist update |
| Android ≤ 15 | OS blocklist updates only | Closes the window until Google pushes an updated blocklist |
| Android 16 (default) | CT supported; disabled by default | Closes the window until blocklist update (unless the app enables CT) |
| Android 17+ (API 37+) | CT enabled by default | Protects if a fraudulent certificate is logged or CT is bypassed |

For custom networking stacks (such as third-party HTTP libraries), verify whether the library applies the platform's trust store, CT policy, and blocklist updates.

## Extending Trust: Internal CAs and Self-Signed Certificates

When communicating with internal servers or development environments, organizations often use non-public certificates:

- **Internal CA:** An organization-operated CA issues certificates for internal servers. Its root certificate is typically self-signed.
- **Self-signed server certificate:** The server's own key pair directly signs the leaf certificate without an intermediate or root CA.

### Configuring Trust Anchors

Neither certificate type is trusted by mobile platforms by default. Configuring an app to communicate with these endpoints requires declaring custom trust anchors:

- **Android:** Declare the custom CA or certificate in `<trust-anchors>` within the Network Security Configuration file.
- **iOS:** Provide the custom anchor certificate to `SecTrustSetAnchorCertificates` during manual server trust evaluation in the `URLSession` challenge delegate.

Configuring identity pinning alone does not establish trust in an untrusted certificate chain. The platform must first be configured to trust the custom anchor before pin verification can succeed.

Operating an internal CA or using self-signed certificates requires managing private key security, certificate lifecycles, and distribution to supported app clients.

## Restricting Trust: Identity Pinning

Identity pinning restricts which server identities an application accepts for a specific hostname, regardless of whether the operating system trusts the presented certificate chain.

Pinning supplements platform certificate validation; it does not replace standard chain, validity, or hostname checks. If a certificate chain is valid and trusted by the operating system, the application then checks whether at least one identity in the chain matches the app's configured pins.

### What Can Be Pinned

Applications can pin:

- **Public Keys (Recommended):** Pins the SHA-256 hash of the Subject Public Key Info (SPKI). This allows certificate renewal without breaking the pin, provided the private key remains the same.
- **Certificates:** Pins the full binary certificate. Replacing or renewing the certificate requires updating the pin in the application.

Pins can target different levels of the certificate chain:

- **Leaf Public Key:** Pins the server's public key directly. Provides the strongest protection against CA compromise, as no CA can issue an accepted replacement key.
- **Intermediate CA Public Key:** Pins an intermediate CA. Allows server key rotation without app updates, but trusts every certificate issued under that intermediate.
- **Root CA Public Key:** Pins the root CA. Allows both server and intermediate key rotation, but trusts every certificate chained to that root.

### Scope and Limitations

- **Connection Scope:** Pinning is configured per hostname and connection. Subdomains, redirects, and third-party libraries require explicit coverage.
- **Local Tampering:** An attacker with control over the device can bypass pinning by modifying the app binary or using runtime hooking frameworks. See @MASVS-RESILIENCE for defense-in-depth measures.
- **Key Compromise:** Pinning does not protect connections if the server's corresponding private key is compromised.

For guidelines on choosing pin targets and managing rotation and backup pins, see @MASTG-BEST-XXXX. For platform-specific implementation details, see @MASTG-KNOW-0015 for Android and @MASTG-KNOW-0072 for iOS. The related weakness is cataloged in @MASWE-0028.
