# Part 8.10: root causes of B-171 and B-172

B-171 and B-172 both involve the Secret Service, but they have different causes and are reported separately. Sources are in [RESEARCH.md](RESEARCH.md). The runs below used **containers**: a throwaway GNOME Keyring or oo7 on a private D-Bus session, synthetic values only. They are evidence for the keyring and the command line, not for a desktop session. The desktop evidence is Part 8's VMs and this phase's [qualification](QUALIFICATION.md).

## B-171

### Answers

- **Why does the token disappear while the server address remains?** Reflux keeps a connection as `key=value` lines, with the server address first (`server=…` for Jellyfin, Plex and WebDAV's `url=…`, SMB's `host=…`) and the token or password on a later line. GNOME Keyring's *unencrypted* keyring file keeps only the first line of a secret. So the address survives and everything after it is lost.
- **Where exactly is the token lost?** In GNOME Keyring, when it writes the unencrypted keyring file. `gkm-secret-textual.c` writes the secret with `g_key_file_set_value (file, id, "secret", secret)`, which does not escape newlines, and reads it back with `g_key_file_get_string`. Only `secret=<first line>` is a value; the other lines are not part of it. The daemon rereads the file, so the loss shows up in the same session, not only after a restart.
- **Not lost in:** `secret-tool` (it reads its input to the end and writes it whole), the libsecret API (it loses the same lines through the same keyring), or Reflux's `ProcessRunner` (byte-exact in every run).
- **Correction to Part 8's record:** Part 8 attributed the loss to `secret-tool store`, and recorded that a value stored through libsecret's API came back whole. In this phase, on the unencrypted keyring, libsecret's API lost the same lines as `secret-tool` (Ubuntu 26.04, below). Part 8's API test most likely wrote to another collection. The tracker entry now carries the correction; Part 8's record is left as written.
- **What makes it reproducible:** an unencrypted keyring. GNOME Keyring makes one when its "new keyring" prompt is answered with an empty password. That is the usual advice for automatic login, where an encrypted keyring cannot be unlocked without a password, and it is what Part 8's VMs (automatic login) had. An encrypted keyring keeps the value whole.

### Classification

| | |
| --- | --- |
| Confirmed root cause | GNOME Keyring's unencrypted ("textual") keyring format stores only the first line of a multi-line secret (an upstream defect, [gnome-keyring #147](https://gitlab.gnome.org/GNOME/gnome-keyring/-/issues/147)) |
| Contributing causes (Reflux) | Connections are stored as several lines. A connection that opened as nothing, or incomplete, was dropped without a word: the source stayed listed as "Can't be reached", and Play did nothing visible. A store was never read back, so the damage went unnoticed. The tests' fake keyring kept every value whole |
| Trigger conditions | A Secret Service backed by GNOME Keyring with an unencrypted default keyring, and any Jellyfin, Plex, SMB or WebDAV sign-in |
| Affected distributions | Every one that ships GNOME Keyring: reproduced with 46.1 (Ubuntu 24.04), 48.0 (Debian 13), 50.0 (Ubuntu 26.04) and 51.1 (Fedora 45's package, Arch) |
| Affected desktops | Any that uses GNOME Keyring as its Secret Service (GNOME; others that start it), with an unencrypted keyring. KWallet and oo7 were not shown to be affected |
| Affected credential types | Jellyfin and Plex (the token is on a later line: unusable), SMB (the password is lost: unusable), WebDAV (the user and password are lost; the address alone reads as an anonymous share, so it fails as "sign-in required" at the server). The profile PIN key is one line and was never affected |
| New or existing connections | Both: every sign-in stored by 1.0.0-rc.1 and earlier on such a keyring is already truncated |
| Can existing data be recovered | No. What was lost is not stored anywhere else: the database holds only the `keychain:v1:` reference, and a token cannot be rebuilt. A new sign-in is the only recovery. The server address, the source, its library and its watch history are kept |
| Where the problem is | The Secret Service backend (GNOME Keyring), exposed by Reflux's multi-line format and its silent handling of a connection it could not open |

### Reproduction (containers, 2026-12-12)

The value is a three-line synthetic connection (81 bytes). "Encoded" is the same value as Reflux now stores it (`reflux-b64:v1:` and Base64, 122 bytes). The same daemon was used, then it was restarted (as at the next login).

| Distribution | libsecret, GNOME Keyring | Unencrypted: as it is | Unencrypted: encoded | Encrypted, 15 payloads |
| --- | --- | --- | --- | --- |
| Ubuntu 26.04 | 0.21.7-2build1, 50.0-1 | 34 bytes back (`server=…` line), both times | exact, both times | 15 exact (secret-tool, libsecret API, a Java copy of `ProcessRunner`) |
| Ubuntu 24.04 | 0.21.4-1build3, 46.1-2ubuntu0.2 | 34 bytes back | exact | 15 exact |
| Debian 13 | 0.21.7-1, 48.0-1 | 34 bytes back | exact | 15 exact |
| Fedora 45 | 0.21.8.2-2.fc45, 51.1 | 34 bytes back | exact | not run: the container's daemon makes no login collection with `--unlock` |
| Arch | 0.21.8.2-1, 51.1-1 | 34 bytes back | exact | 15 exact |
| Ubuntu 26.04, libsecret's API (PyGObject) | as above | 34 bytes back, through the API and `secret-tool` | n/a | n/a |

The unencrypted file holds `secret=server=http://example.invalid:8096` for the plain value, and `secret=reflux-b64:v1:…` whole for the encoded one. The 15 payloads are single line, three lines, JSON with newlines, Unicode, tab, quotes and backslashes, a trailing newline, 3000 bytes, CRLF, empty, and a leading newline.

In Part 8's VMs (Ubuntu 26.04 and Arch, automatic login, unencrypted keyring), the item Reflux wrote held 27 bytes, its `server=` line ([B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts)).

## B-172

### Answers

- **Why does Fedora's first sign-in fail?** Fedora 45's Secret Service is oo7-daemon (0.7.3). With no keyring yet, it creates a default "Login" collection that is **locked**, and to unlock it asks a prompter. Under automatic login no prompter owns the name it calls (`org.freedesktop.secrets.CliPrompter` in the container, as in Part 8's VM: "CLI prompter failed: … NameHasNoOwner"). So the store fails at once. `pam_oo7` unlocks the login collection only with a typed password, which automatic login does not have.
- **Ubuntu and Arch (GNOME Keyring):** with no default keyring, the first store raises GNOME's "Choose password for new keyring" prompt, and `secret-tool store` waits for it. Reflux stopped every `secret-tool` call after 10 seconds, too short to choose and confirm a password, and then reported a generic "couldn't be connected".
- **What makes it reproducible:** a session with a Secret Service but no usable default collection. That means automatic login, or a new account, before any keyring is made.

### Classification

| | |
| --- | --- |
| Confirmed root cause | Two, by desktop. (1) Reflux: a 10-second limit on a store that waits for the user, and a generic failure message. (2) The desktop's configuration: under automatic login, oo7 has a locked collection and no prompter, so no application can store a secret until the user sets up the keyring |
| Contributing causes | Automatic login (no password to unlock or create a keyring with). The failure was reported as an unknown connection problem, so nothing told the user that the keyring was the obstacle |
| Trigger conditions | The first sign-in in a session with no default keyring (GNOME Keyring), or with oo7's locked collection and no prompter (Fedora 45 automatic login) |
| Affected distributions | Ubuntu, Debian and Arch with GNOME Keyring (the 10-second limit); Fedora 45 with oo7 under automatic login (the store refused) |
| Affected desktops | GNOME under automatic login seen; any desktop whose Secret Service has to ask before it can store |
| Affected credential types | Every server and share sign-in |
| New or existing connections | New sign-ins. Existing connections are not touched: a refused store keeps nothing in the database, and the old connection stays until a new one is verified |
| Can existing data be recovered | Nothing is lost: the sign-in fails before anything is replaced |
| Where the problem is | Reflux's process handling (the deadline) and its messages, and the desktop's keyring configuration (Fedora's case is outside Reflux's reach) |

### Reproduction (2026-12-12)

- **oo7-daemon 0.7.3 (Fedora 45 container, no prompter):** "No default collection found, creating 'Login' keyring", "Created default 'Login' collection (locked)". Then every `secret-tool store` fails at once: `CLI prompter failed: org.freedesktop.DBus.Error.NameHasNoOwner: Name "org.freedesktop.secrets.CliPrompter" does not exist`. This is Part 8's VM message.
- **GNOME Keyring prompt:** Part 8's Ubuntu 26.04 VM showed the prompt and Reflux giving up after 10 s (`secret-tool store failed (-1): timed out`). The longer deadline is checked in this phase's [qualification](QUALIFICATION.md).

## Code locations (before the fix)

| Where | What |
| --- | --- |
| `desktop/engine/.../SecretStores.kt`, `SecretServiceStore.write` | Stored the connection's lines as they are; never read back |
| same file, `ProcessRunner` | One 10 s limit for every call; outputs read after the process ended; a stopped process not reaped |
| `library/.../SourceConnections.kt`, `connect` | A store failure became `ConnectionProblem.UNKNOWN` ("That couldn't be connected") |
| `desktop/engine/.../DesktopEnvironment.kt`, the source factories | A connection that would not decode gave no source, without a word |
| `ui/.../Problems.kt`, `unplayableReason` | "isn't connected", with nothing about signing in again |
