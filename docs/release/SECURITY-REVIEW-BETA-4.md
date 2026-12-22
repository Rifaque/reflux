# Security and privacy review, 0.9.0-beta.4

SEC-05. Read on 2026-12-22 against `integrate/beta-4`: the source, the merged Android manifest, the workflows, and the packages as they ran in the Ubuntu VM. It is the project's own review, not an outside audit, and no penetration test was made. How Reflux handles credentials in general: [SECURITY.md](../../SECURITY.md).

## What was looked at

| Area | What was found |
| --- | --- |
| What other programs can reach on Android | The launcher activity and the artwork provider only, besides the libraries' own services, which need a system permission. The provider is read-only and serves a file only by a name of 32 hexadecimal digits with a picture's extension, so no path can be asked for |
| Files and links from outside (SRC-08, Watch Next, a second launch) | One reader for all (`OpenRequests`, `WebAddress`), which takes what it is given as hostile; tested with hostile input for each source |
| Answers of servers | An address in an answer never sends the next request, with its sign-in, to another host. WebDAV listings: a document type is refused, and size, depth and count are bounded before a parser reads them |
| Sockets Reflux opens | Two, both on 127.0.0.1: the stream of a share's file (a random token of 128 bits for each file) and the one instance's (a random secret in a file only the account can read) |
| Programs Reflux starts | Fixed commands with separate arguments, no shell with anything a user or a server wrote. Secrets go to `secret-tool` on standard input, never in arguments |
| Sign-ins | Credential Manager on Windows, the Secret Service on Linux, the keystore on Android; a test looks for them in the library, the log, the backup and the support report and must find none (`SecretsLeaveNoTraceTest`) |
| Updates | Off until turned on. A feed is taken only with a signature of one of two embedded public keys, not older than the last one seen, and only for addresses of Reflux's own; a download only with the size and digest it names. The gate `:core:verifyReleaseKeys` stops a release without real keys |
| Requests to others | Trakt when "Online metadata & artwork" is on, plex.tv when a Plex server is added, Reflux's own site when "Check for updates" is on, and the user's servers. All in [PRIVACY.md](PRIVACY.md) |
| Libraries | CI audits every library of the desktop app, the CLI and the Android release against OSV: none known vulnerable, none accepted as an exception (run 51114077699) |
| Repository and CI | Secret scan of the whole history passed in the same run. Actions pinned by commit; read-only by default; only the job that drafts a release may write to the repository |

## Findings

| No. | Severity | Finding | Disposition |
| --- | --- | --- | --- |
| 1 | High (availability) | Asking GNOME Keyring 50 for its `Locked` property can end it, locked, for every program of the session (B-269). In no published version | Corrected in source; the VM is to show it with a package |
| 2 | Medium (availability) | In a Flatpak a locked keyring stayed out of reach for the session after Reflux gave up waiting (B-268) | Corrected in source; the VM is to show it with a package |
| 3 | Low (disclosure) | `RECEIVE_BOOT_COMPLETED` and `WAKE_LOCK`, which WorkManager adds to the Android app, were not in PRIVACY.md or in the texts for the stores | Corrected in the three documents |
| 4 | Low | A sign-in to a server over plain HTTP is sent as it is, and the form does not say so. As in every earlier version: home servers are usually HTTP, and which to use is the user's choice | Accepted for Beta 4. A sentence in the form is proposed for a later version |
| 5 | Low | The library, with titles and paths, is not encrypted on desktops; a profile's PIN locks the interface only | Accepted, as documented in PRIVACY.md |
| 6 | Information | The Windows installer carries no code signature, so SmartScreen warns; its digest and provenance are published (D-41) | Open with the developer; not a requirement of Beta 4 |

No finding of high severity is left uncorrected in source. Findings 1 and 2 are closed when the packages with the corrections have run in the VM.
