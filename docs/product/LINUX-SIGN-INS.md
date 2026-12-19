# Lasting sign-ins on Linux without a Secret Service (LINUX-01)

Status of the work, and the security review that [D-34](../roadmap/v1-completion/stage-1/DECISIONS.md) asks for before the store is turned on.

## What is implemented and what is on

| Part | State |
| --- | --- |
| A keyring unlocked after the start gives the sign-ins back without a restart (B-174, AC-LINUX-01-1) | Implemented and tested on the JVM. On: `DesktopEnvironment.startKeyringWatch` asks again for what could not be read, 30 s, 1 min and 2 min after the start, then every 5 min, about an hour in all, and only while something waits. Not checked against a real GNOME Keyring or KWallet: a check in the Ubuntu QA VM is owed |
| A store of Reflux's own, encrypted with a passphrase typed at each start (`PassphraseVault`) | Implemented and tested on the JVM. **Off:** nothing outside the tests constructs it, and there is no screen that asks for the passphrase. It is turned on only when this review is accepted (AC-LINUX-01-3) |

Nothing is stored in plaintext in either case: without a keyring and without the vault, a sign-in lasts until Reflux closes (`SessionSeal`), as before.

## The store

One file, `secrets.vault`, in Reflux's data folder, mode `rw-------`. Magic, version, PBKDF2 iteration count, salt, nonce, then the entries sealed with AES-256-GCM; the header is authenticated. The key is made from the passphrase at each start, lives only in memory while unlocked, and is zeroed on lock. A new nonce is made for every write, and the file is replaced whole (written beside, then moved). `KeychainSeal` uses it as it uses a keyring, so the library holds only a reference.

## Findings

| # | Finding | Disposition |
| --- | --- | --- |
| F-1 | A key that lies beside the file would only look like protection | None exists. A test searches the data folder for any other file and for the secrets in the clear (AC-LINUX-01-2) |
| F-2 | A hostile or damaged vault file could make Reflux compute for minutes, or accept a weakened derivation | The iteration count must lie between 600,000 and 20,000,000, the file at most 1 MB and 10,000 entries, checked before any derivation; the header is authenticated against a downgrade. Tested with hostile counts, random bytes and flipped bytes |
| F-3 | D-34 names Argon2id; the JDK has PBKDF2 only | **Open, for the developer.** PBKDF2-HMAC-SHA256 is used, calibrated to about 0.5 s (3.9 million rounds, 0.51 s on the Windows development machine) and never below OWASP's 600,000. Argon2id needs a library, a new dependency that THIRD-PARTY and the review would have to accept. PBKDF2 is not memory-hard: a stolen file is easier to attack on a GPU than with Argon2id, which a long passphrase offsets. A change is a new format version |
| F-4 | Memory: the passphrase and the key can stay in memory or be swapped | The passphrase array is zeroed after use and the key on lock, but the JVM may have copied strings and arrays (garbage collection, swap); this is not prevented, and is said here instead of claimed |
| F-5 | Backups and copies of the data folder carry the vault | By design it is useless without the passphrase; a weak passphrase is the weakness. A passphrase must have at least 10 characters and not be one repeated character; there is no strength meter |
| F-6 | A forgotten passphrase | Cannot be recovered. `destroy()` removes the file; the sources ask to be signed in to again, and nothing else is lost |
| F-7 | The first start after the vault is made asks for the passphrase before sources connect | Needs a screen (not built: the interface is for the developer's decision with D-34); until then the vault stays off |
| F-8 | GCM reports a wrong passphrase and a changed file alike | The person is told "does not open the vault"; both are refused |
| F-9 | Nonce reuse under one key | A random 96-bit nonce per write; a vault is rewritten at each change, so the count of writes under one salt is bounded by the number of sign-in changes, far below the limit at which a collision matters |

## Owed

- The developer's acceptance of this review, F-3 especially (AC-LINUX-01-3). The store is off until then.
- The passphrase screen at start and in Settings, and the choice of when to offer the store (no Secret Service found).
- A check of B-174 and of the vault on `Reflux-QA-Ubuntu-26.04` (a VM result, never called physical).
