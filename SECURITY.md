# Security Policy

## Reporting a vulnerability

Report security problems privately through GitHub's private vulnerability reporting for this repository: <https://github.com/Rifaque/reflux/security/advisories/new>. Please do not open a public issue, and include what is affected (version, platform, source type) and how to reproduce it. Reflux is pre-release software; there is no bounty and no committed response time yet, but every report is read.

## Supported versions

Reflux is in beta: there is no stable release yet. Beta builds have been published since 17 November 2026 (GitHub pre-releases for Windows and Linux, Google Play closed testing, Amazon Live App Testing); the current one is named in [docs/ROADMAP.md](docs/ROADMAP.md#where-reflux-is). Security fixes go into the next beta or release candidate; earlier betas are not patched.

## What the project does

- **Secrets:** GitHub secret scanning and push protection are on for this repository; CI runs gitleaks over the whole history (reviewed false positives, all fake values in tests, are listed in `.gitleaksignore`). Signing keys, store credentials, and the live-test account never enter the repository: signing values come from `REFLUX_SIGNING_*` in the environment or the user's own Gradle properties, and live tests read `~/.reflux-live/` and pass values to devices through adb's standard input, never as arguments.
- **Release artifacts:** built from a clean commit by `tools/release/release.py` or the release workflow, with SHA-256 checksums, a manifest naming the commit and the Android package, and build provenance (signed by GitHub's attestation in the release workflow, then verified by a separate job: checksums, `gh attestation verify`, and the manifest). `release.py verify` also checks the provenance's subjects and commit, that the APK is the release package and not debuggable, and that the libmpv inside the Windows zip is the source-built one with its source published beside it. Windows builds are not signed with a publisher certificate (docs/release/RELEASE.md, "Windows: unsigned distribution"): verify the SHA-256 published with each release.
- **Native code on Windows:** `libmpv-2.dll` is built by Reflux from pinned, checksummed sources in a digest-pinned image (tools/libmpv), reproducibly, so its digest is pinned and any other DLL is refused.
- **CI:** GitHub Actions pinned by commit SHA; no secret in any CI job but the release workflow's upload key.
- **Support reports:** made only on request, never sent by Reflux, and redacted by shape and by name (credentials, cookies, addresses, paths, e-mail addresses, token-like strings, titles, source names); docs/decisions/DECISIONS.md, "The support report".
- **Android:** release builds are minified, not debuggable, exclude app data from backup and device transfer, export only the launcher activity and a read-only artwork provider, and carry no secret: the Trakt Client ID they carry identifies the application to Trakt and is not a secret (docs/product/METADATA.md). Plain HTTP is allowed for the user's own home servers; user-added certificate authorities are not trusted.

## How Reflux handles credentials

- Jellyfin and Plex passwords are used once to sign in and are never stored. The resulting session token, and WebDAV and SMB passwords, are a source's connection.
- Where a connection is kept: on Windows in Credential Manager and on Linux in the Secret Service where one runs, with only a reference in the library database (a Linux keyring given an empty password is not encrypted); on Android in the library database, encrypted with a key held in the Android keystore; on a Linux desktop without a Secret Service, a new sign-in is kept in memory for that run only and never written to disk (the connect screen and the diagnostics log say so); a connection an earlier version stored in the database there is left as it was until the person sets up a keyring or has Reflux forget it, which Sources offers. What is moved or deleted is overwritten in the library's file; the drive itself, snapshots and backups can still keep old data, so end the session on the server where that matters. Details: docs/release/RELEASE.md, Credentials.
- A sign-in stays with the server it is for: when a server redirects a request or a download elsewhere, its token is left behind. The video player still follows redirects by itself ([B-326](docs/BETA-BUG-TRACKER.md#b-326)).
- An address added to a signed-in Jellyfin server is asked as a stranger until it has shown that it is that server; the token is sent only then. A server's public id is not taken as proof. A reverse proxy that passes everything on cannot be told from the server ([B-325](docs/BETA-BUG-TRACKER.md#b-325)).
- Removing a Jellyfin server forgets its token and asks the server to end that session (`POST /Sessions/Logout` with that token, which revokes it and nothing else). The removal never waits for the server.
- Reflux only sends `PROPFIND` and `GET` to WebDAV shares, and XML responses are parsed with DTDs disabled. SMB share files are opened read-only and streamed to the player through a server bound to the loopback interface only, with an unguessable token per file.
- Logs (the diagnostics log, the Android system log, libmpv's verbose log when enabled) pass through redaction of credentials in addresses, parameters, headers (including Jellyfin's and Plex's token headers), and quoted tokens.
- No analytics, crash reporting, or telemetry: Reflux sends nothing to its makers (docs/release/PRIVACY.md).

The review of Beta 4, with each finding and what became of it, is in [docs/release/SECURITY-REVIEW-BETA-4.md](docs/release/SECURITY-REVIEW-BETA-4.md). The full M6 audit is in docs/verification/VERIFICATION.md, "M6: Release engineering, security, legal".
