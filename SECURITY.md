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

- **Local-only storage**: Pairing certificates, device IPs, and custom shortcuts are stored exclusively on-device with no analytics, ads, or remote telemetry.
- **Backup disabled**: `android:allowBackup="false"` prevents pairing private keys (`androidtv_keystore.p12`) and saved account labels from being exported via cloud backup or ADB backup.
- **Non-exported download service**: `RepoDownloadService` sets `android:exported="false"` and enforces HTTPS URLs plus canonical path-traversal checks (Zip/Tar Slip protection and strict `filesDir/repos/<name>` validation).
- **Least privilege**: Speech input uses the system `RecognizerIntent` flow; direct `RECORD_AUDIO` permission has been removed.
- **External login links**: Official OTT device login shortcuts validate `https://` before opening an external browser intent.
- **Android TV Remote v2 LAN TLS**: Per the Android TV Remote v2 protocol, TV devices present self-signed certificates on the local network; trust is established during the user-verified 6-digit hexadecimal PIN pairing exchange on port `6467`.

## Response Timeline

- Initial Acknowledgement: Within 48 hours of receipt.
- Assessment & Triage: Within 5 business days.
- Resolution & Release: A patch will be published as soon as reasonably possible.
