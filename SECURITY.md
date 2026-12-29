# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in **Anti-Remote**, please do **NOT** create a public issue.

Please report it privately via GitHub Security Advisories:
Security -> Advisories -> [Report a vulnerability](https://github.com/JCWEN-9955/Anti-Remote/security/advisories/new)

Please include:
- A clear description of the vulnerability and its potential impact.
- Step-by-step instructions or proof-of-concept to reproduce the issue.
- Device model, Android OS version, and app version tested.

---

## Security Architecture Notes

- **Local-only storage**: Pairing certificates, device IPs, and custom shortcuts are stored exclusively on-device with no analytics, ads, telemetry, or cloud accounts.
- **Backup disabled (`android:allowBackup="false"`)**: Prevents pairing private keys (`androidtv_keystore.p12`), the per-install keystore password file (`androidtv_keystore.pass`), and saved account labels from being exported via cloud backup or ADB backup.
- **Pairing keystore password hardening**: `androidtv_keystore.p12` is encrypted with a unique per-install 256-bit `SecureRandom` password stored in app-private `filesDir/androidtv_keystore.pass` with owner-only (`0600`) file permissions. No hardcoded keystore password exists in source code. Upgrading from `<= v1.0.1` cleanly regenerates the pairing identity (requiring a one-time 6-digit PIN re-pair on port `6467`). Note that this pairing keystore is completely separate from the APK release signing keystore.
- **Release signing & modern crypto dependencies**: Release APKs are configured to read signing credentials from a local gitignored `keystore.properties` file and never silently fall back to debug keys. Client X.509v3 certificate generation uses BouncyCastle `1.87` (`bcprov-jdk18on` / `bcpkix-jdk18on`).
- **Non-exported download service**: `RepoDownloadService` sets `android:exported="false"`, enforces `https://` URLs, blocks `..` directory names, and validates canonical extraction paths (Zip/Tar Slip protection within `filesDir/repos/<name>`).
- **Least privilege & external links**: Speech input uses the system `RecognizerIntent` flow (no `RECORD_AUDIO` permission). Official OTT device login shortcuts validate `https://` before opening an external browser intent.

---

## Android TV Remote v2 LAN TLS (Trust-All Rationale)

`AndroidTvSslManager.getTrustManagers()` uses a `trust-all` `X509TrustManager` (`checkServerTrusted` does not validate a CA chain or hostname). This is an **intentional design requirement** of the Android TV Remote v2 protocol, not an oversight:

- **Why `trust-all` is required**: Android / Google TV devices and set-top boxes on a local network present locally generated **self-signed X.509 certificates** that are not signed by any public Certificate Authority and are not bound to a public DNS name. Standard CA-chain and hostname verification therefore cannot succeed against these devices.
- **How device identity is verified**: During initial pairing on port `6467`, the client and TV exchange their RSA public keys and a shared secret, then compute a SHA-256 hash encoded into the **6-digit hexadecimal PIN** displayed on the TV screen. Trust is established when the user confirms that exact PIN matches on both screens.
- **Risk scope**: Because TLS server certificate validation is skipped, a theoretical **LAN man-in-the-middle (MITM)** risk exists on hostile or untrusted networks (such as public Wi-Fi), where an on-path attacker could intercept traffic or attempt to impersonate a TV endpoint.
- **Mitigations & guidance**:
  - Always verify that the 6-digit pairing PIN matches the TV screen directly before confirming pairing.
  - Pair and use Anti-Remote **only on a trusted private/home LAN**; avoid pairing on public or shared untrusted Wi-Fi networks.
  - Pairing handshake and TLS verification logic are intentionally left unmodified to preserve compatibility with standard Android / Google TV devices.

---

## Public Community IR Database Decoding Key (Mi IRDB)

`MiRemoteDumpRepository` contains a fixed AES key used with `AES/ECB/NoPadding` (+ Base64 + Gzip) to decode infrared pulse timing entries from the publicly distributed community repository [`ysard/mi_remote_database`](https://github.com/ysard/mi_remote_database).

- This key is solely a **format-decoding key for public IR code data**.
- It does **not** protect user data, accounts, API credentials, or private keys, and is therefore not a leaked secret.

---

## Response Timeline

- Initial Acknowledgement: Within 48 hours of receipt.
- Assessment & Triage: Within 5 business days.
- Resolution & Release: A patch will be published as soon as reasonably possible.
