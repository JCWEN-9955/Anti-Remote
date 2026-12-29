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
- **Left out of backups**: `android:allowBackup="false"`, and `data_extraction_rules.xml` keeps everything out of cloud backups. When Android copies apps to a new phone, settings and remotes move along, but the pairing key, the remembered TVs and downloaded databases do not.
- **Protected pairing key**: `androidtv_keystore.p12` is encrypted with a random 256-bit password created on each phone. That password is stored encrypted by a non-exportable AES-GCM key in the Android Keystore (`SecretProtector`). Phones whose Keystore is unusable fall back to an app-private file with owner-only permissions. Files are written atomically. Upgrading from 1.1.0 encrypts the existing password and keeps all pairings.
- **Deleting pairings**: Settings can delete the pairing key and all remembered TVs. Open connections are closed at the same moment.
- **Release signing & modern crypto dependencies**: Release APKs are configured to read signing credentials from a local gitignored `keystore.properties` file and never silently fall back to debug keys. Client X.509v3 certificate generation uses BouncyCastle `1.87` (`bcprov-jdk18on` / `bcpkix-jdk18on`).
- **Downloads**: `RepoDownloadService` is not exported and accepts `https://` only, also after redirects. Archives are extracted to a staging folder with limits on total size, file size and number of files, and with canonical path checks (Zip/Tar Slip). The new database replaces the old one only after it was extracted completely.
- **No clear text**: `network_security_config.xml` turns off unencrypted HTTP for the whole app.
- **Bounded input**: messages from the TV are limited to 1 MiB, and links typed or stored as shortcuts are checked before they are sent or opened.
- **Least privilege & external links**: Speech input uses the system `RecognizerIntent` flow (no `RECORD_AUDIO` permission). Official OTT device login shortcuts validate `https://` before opening an external browser intent.

---

## Android TV Remote v2: How a TV Is Recognized

TVs and boxes present **self-signed certificates** that no public authority has signed and that are not bound to a host name. Ordinary certificate checks can therefore never succeed. The app uses *trust on first use* instead, the same idea as SSH:

- **During pairing** the phone and the TV derive a secret from both public keys and the code shown on the TV. The app checks that secret before it trusts the device, so an attacker in between would have to know the code.
- **After pairing** the fingerprint of the TV's public key is stored (`ServerPinStore`). Every later connection must present the same key. Otherwise the app closes the connection before it sends anything, says that a different device answers at this address, and offers to pair again.
- **Pairings made with 1.1.0 or earlier** have no stored fingerprint yet. The first connection after the upgrade records it.

What remains: the pairing code is short. A TV may use another key for the remote port than for pairing, so the first connection after pairing, or after an upgrade, is recorded without a comparison. Pair and upgrade on a network you trust, and compare the code with the TV itself.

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
