# Part 8.10: remediation design

Written after the [root causes](ROOT-CAUSE.md) were reproduced, and before the code was changed. The decision is recorded in [DECISIONS.md](../../../../../decisions/DECISIONS.md) (2026-12-12, "Linux secure storage keeps connections as one line").

## The evidence that decides it

1. GNOME Keyring's unencrypted keyring keeps the first line of any secret, whichever client stores it: `secret-tool` and libsecret's own API lose the same lines. **A client cannot make that keyring keep a newline.**
2. `secret-tool` and Reflux's `ProcessRunner` pass every byte through unchanged.
3. Every Reflux connection is several lines, and the line that matters most (the token, the password) is never the first.
4. Under automatic login, a store can need the user (GNOME Keyring's new-keyring prompt) or be impossible (oo7 with no prompter).

## Options

### A. Correct the `secret-tool` protocol

Fix how input is delivered, drain the outputs, check exit codes, handle timeouts.

- **Against B-171:** no effect. The protocol was not losing anything (point 2), so this alone fixes nothing.
- **Still worth doing:** the old runner read the outputs only after the process ended (a pipe deadlock past about 64 KiB, per Java's `Process` documentation), did not reap a process it had stopped, and gave a store that waits for the user the same 10 s as a lookup. **Taken, as hardening, not as the fix.**

### B. Change how the connection is written to the store

A single-line, versioned, binary-safe form: `reflux-b64:v1:` followed by the Base64 of the connection's UTF-8 bytes.

- **Why it is necessary:** point 1. It is the only change on Reflux's side that makes an unencrypted keyring keep the connection. launchpadlib fixed the same loss the same way in 2011.
- **Exact round trip:** Base64 is lossless for any byte sequence. Decoding is strict: Base64 that does not decode, or bytes that are not UTF-8, are refused, never patched.
- **Format identification:** the prefix. A stored value without it is one written before (a connection as it is), and is read as it is. No Reflux connection begins with `reflux-b64:` (they begin with `server=`, `host=` or `url=`).
- **Where:** inside `SecretServiceStore`, the Linux store only. The `ConfigSeal` contract, the database's `keychain:v1:<id>` reference, the entry's name and attributes, Windows Credential Manager and Android's Keystore are all unchanged.
- **Size:** `secret-tool` accepts up to 8192 bytes. A connection is a few hundred bytes, and a 4000-byte value encodes to about 5400. Past the limit, the store fails and the sign-in says so; nothing is kept truncated.
- **Taken: this is the fix.**

### C. A direct Secret Service API (D-Bus from the JVM)

For example dbus-java, or libsecret through JNA.

- **Against B-171:** no effect. The keyring loses the lines whichever API stores them (point 1, through libsecret's own API).
- **Cost:** a new dependency in the desktop runtime and every Linux package, its own lifecycle (sessions, prompts, the `Completed` signal), and more code that handles secrets, all to replace a small, tested command.
- **Rejected.** It would be reconsidered only if `secret-tool` proved unsuitable for another reason, such as the 8 KiB limit becoming binding.

### D. Keyring readiness (B-172)

- **A store that waits for the user** is given 120 s instead of 10 s. That is enough to choose and confirm a password in GNOME Keyring's prompt. Lookups and removals keep 10 s, because they run at start and must not hold it up.
- **A refused store** is its own problem, `ConnectionProblem.SECURE_STORAGE`. Its message tells the user to answer the keyring's prompt, or to set up a keyring if nothing asked. That covers oo7 under automatic login, a cancelled prompt, and a store that timed out.
- **A keyring that cannot be read at start** (locked, not answering) is told apart from a connection that is lost. The source is not asked to be signed in to again, and nothing is replaced (`ConfigSeal.couldNotRead`). It connects at the next start once the keyring answers (B-174). The log says, once per source, that the keyring could not be read.
- **Added after qualification (`ead7b52`):** oo7 hides its entries while it is locked, and GNOME's cancelled prompt looks the same: a lookup that finds nothing and says nothing. The default collection's `Locked` property is then read through `busctl`, which shows no prompt. Locked means "could not be read". Where `busctl` is missing or has no answer, the entry counts as missing, as before.
- **No fallback to plaintext,** and no fallback to a session-only sign-in, while a Secret Service answers but refuses. The directive forbids the first. The second would turn a keyring problem into a sign-in that silently disappears at restart, which is B-171's symptom.
- **No unlock system of Reflux's own,** and no change to PAM, GDM or the keyring's configuration. Reflux relies on the desktop's own prompts.
- **What cannot be detected reliably:** whether a prompt will appear, whether the user cancelled it or rejected access (all end as a refused or timed-out store), or a session lock after start. Each one ends in the refused-store message or a later "could not be read", never in a silent loss.
- **Taken.**

## Recovery of connections already damaged (B-171)

- A token that was cut off cannot be rebuilt, and Reflux does not try.
- **At start** (`SourceConnections.askForLostSignIns`), every sealed connection is opened. If one opens as nothing, or as something its connector cannot use (for example a server address without its token, or an encoded value that is damaged), its source asks to be signed in to again: "Sign in again" in Sources, and Play says "Sign in to X again, in Sources" instead of nothing.
- The source, its address, its library, its watch history and its keyring entry are all kept. A new sign-in replaces the entry, in the new form.
- A keyring that could not be read is not taken for a lost connection (above).
- WebDAV: an address-only connection decodes as an anonymous share, so it is not caught at start. It fails at the server as "sign-in required", which already marks the source.

## Safety of writes

- **Verified before it counts:** after each store the entry is read back and compared with what was given. A mismatch, or a read that fails, fails the sign-in.
- **Never leave a damaged value:** when the check fails, the value that was there before is put back. If there was none, the new one is removed. If the value before could not be read (a locked keyring), it is left alone, because it may be good.
- **Order of operations** (unchanged): store and verify, then update the database, then forget the replaced source's entry. A failure at any step leaves the previous connection in place.
- **The profile PIN key** is never replaced while the keyring cannot be read. Otherwise every profile PIN would stop matching. The PIN check fails with a message instead, and works again once the keyring answers.

## Security

- Secrets still go to `secret-tool` on standard input, never in arguments.
- No secret, encoded or not, appears in a log line, an exception message or diagnostics. The messages carry `secret-tool`'s own error text (D-Bus errors), never the value. Base64 is not covered by the log's redaction of `token=` and `password=`, so the encoded form is never logged at all. The tests check this.
- **Base64 is not encryption.** An unencrypted keyring is a plain file before and after this change: what protects it is the file's permissions, as before. Recommending an encrypted keyring stays the documentation's job.
- **Memory:** the JVM gives no guarantee that a `String` or byte array holding a secret is cleared. This change makes no such claim and no such attempt.

## Compatibility

| | |
| --- | --- |
| Database schema, `keychain:v1:` references, entry names and attributes | Unchanged |
| Entries written before (whole, on an encrypted keyring) | Read as they are; rewritten in the new form at the next sign-in |
| Entries written before and truncated | Detected at start; "Sign in again" |
| Windows, Android | Unchanged (the encoding is inside the Linux store) |
| Going back to an earlier Reflux | It reads an encoded entry as a connection it cannot decode: the source is not connected, nothing leaks, nothing crashes. A sign-in in that version stores the old form again |
