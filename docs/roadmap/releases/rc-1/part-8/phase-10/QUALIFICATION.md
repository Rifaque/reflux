# Part 8.10: qualification

All of this is **automated, container or virtual-machine** evidence of 2026-12-12. Nothing ran on physical Linux hardware. The logs of the VM runs are in [docs/verification/rc-1-part-8-10-keyring](../../../../../verification/rc-1-part-8-10-keyring/).

## Builds

| Commit | What it has | Where it was used |
| --- | --- | --- |
| `0831460` | Before the fix | The "old" package in every upgrade |
| `bbbba9e` | One-line storage, read-back, the 120 s store, "Sign in again" | Ubuntu 26.04, Ubuntu 24.04, Fedora 45's first run |
| `ead7b52` | `bbbba9e`, and a locked keyring that hides its entries is not taken for a lost sign-in | Fedora 45, Debian 13, Arch |

## Automated tests

| Check | Result |
| --- | --- |
| `./gradlew check` on Windows, `bbbba9e`'s code | 2040 tests, 55 skipped, 0 failures |
| Android unit tests, `bbbba9e`'s code | 63 tests, 0 failures |
| `SecretServiceStoreTest`, `CredentialStorageTest` (Windows and the Linux container) and `ProcessRunnerTest` (Linux only), `ead7b52` | Pass |
| `tools/ci/secret-service-check.sh`: the real `secret-tool` and GNOME Keyring, encrypted (stored, still locked, opened) and unencrypted (stored, restarted) | Pass in the Linux container and in CI |
| CI on `ead7b52`, run 48978952536 | Pass, every job (Windows, Android, Ubuntu 24.04, the website, scans) |
| Release rehearsal on `ead7b52`, run 48978952484 | Pass. On `bbbba9e`, run 48909192053 passed on its second attempt; the first met HTTP 429 from Maven Central |

## Disposable VMs

VirtualBox 7.2, 4 vCPU, 4 GB, no sound card, GNOME on Wayland, Reflux through XWayland. Each installed the old package and signed in to a throwaway Jellyfin 12.4.0 with the repository's test account. Steps: [scenarios.sh](../../../../../../tools/qa/rc-1-part-8-10-keyring/scenarios.sh).

| | Ubuntu 26.04.1 | Ubuntu 24.04.5 | Debian 13 | Fedora 45 | Arch |
| --- | --- | --- | --- | --- | --- |
| GNOME Shell | 50.1 | 46.0 | 48.7 | 51.2 | 51.2 |
| Secret Service | GNOME Keyring 50.0 | GNOME Keyring 46.1 | GNOME Keyring 48.0 | oo7 0.7.3 | GNOME Keyring 51.1 |
| Build | `bbbba9e` | `bbbba9e` | `ead7b52` | `ead7b52` | `ead7b52` |
| Old build: what the keyring kept | 27 bytes | 27 bytes | 27 bytes | 219 bytes, whole | 27 bytes |
| Upgrade: "Sign in again", then a new sign-in kept whole (306 bytes) | PASS | PASS | PASS | n/a | PASS |
| Upgrade with a connection kept whole: goes on working | not run | not run | not run | PASS | not run |
| Restart of Reflux and of the machine | PASS | PASS | PASS | PASS (password login) | PASS |
| The stored sign-in replaced by a new one | PASS | PASS | PASS | PASS | PASS |
| Automatic login, keyring locked: not taken for lost, and back once opened | PASS | PASS | PASS | PASS (**failed on `bbbba9e`**) | PASS |
| Unlock prompt cancelled | not run | not run | PASS | no prompt there | not run |
| First sign-in, no keyring, automatic login | PASS: the prompt waited about 40 s | not run | not run | Refused at once, reported as "secure storage", nothing kept (`bbbba9e`) | not run |
| Password login on a new account, and the next | PASS | PASS | **The first session cannot store** (below); PASS from the second | PASS | PASS |
| Playback from the server | PASS | PASS | PASS | PASS | PASS |
| Package removed, data kept | PASS | PASS | PASS | PASS | PASS |

### What the runs found

- **A defect in the fix (Fedora 45, `bbbba9e`).** oo7 hides its entries while locked: `secret-tool lookup` exits 1 without a word, as for an entry that does not exist. After an automatic login a good sign-in was marked "Sign in again". Fixed in `ead7b52`: when a lookup finds nothing, the default keyring is asked through `busctl` whether it is locked. GNOME's cancelled prompt ends the same way and is covered by the same change. Run again on Fedora, and on Debian with the prompt cancelled: PASS.
- **Debian 13's first session.** On the first password login of a new account, GNOME Keyring 48 names `login` as the default collection but does not serve it ("Object does not exist at path"). Plain `secret-tool store` hangs in the same way, so this is not Reflux's. Reflux gives up after 120 s with its secure-storage problem. The next login works.
- **B-174.** A keyring opened after Reflux has started is read only at the next start. While it is locked, GNOME asks more than once and the start is slower (about 20 s more on Debian). Play says "Jellyfin isn't connected" (seen on Ubuntu 26.04).

### How far the runs can be trusted

- **The server-side playback check was too weak until Debian's last run.** A player that has been stopped stays listed, and Jellyfin moves its position on by itself. For the Ubuntu and Fedora runs, and Debian's earlier ones, the evidence of playback is Reflux's own: 30 s of a stream that needs the token, without an error. From Debian's last run on, the check also needs the player's own report, and it fails when nothing plays.
- **Fedora's first run launched the old application.** `rpm` refused the unsigned package and the script did not say so. Those launches are void and were repeated on `ead7b52`; the log says where.
- **Other FAIL lines in the logs** come from the checks, not from Reflux: an item probe that read the wrong stream, a reboot check that answered too early, `ldconfig` not on a Debian user's PATH, an install check that expects another version, and negative controls.
- **VirtualBox reported guests unresponsive** for 2 to 6 minutes at times (Fedora, Debian, Arch). Launches that overlapped look slow; repeated on Fedora, Reflux noticed the locked keyring in about a second.

## Containers

The unencrypted-keyring test of the [root cause](ROOT-CAUSE.md#reproduction-containers-2026-12-12), in CachyOS and Manjaro containers, both with libsecret 0.21.8.2 and GNOME Keyring 51.1: the plain value comes back as its first line, the encoded one exactly, before and after a restart of the daemon. This checks the form, not Reflux itself.

## Not covered

- **CachyOS and Manjaro in a VM**: containers only. They have the same keyring packages as Arch, whose VM passed.
- **KDE with KWallet**, Rocky 10, Alma 10 and Fedora 44: not run.
- **Ubuntu on `ead7b52` in a VM**: its VMs ran `bbbba9e`. The change since then affects only a command that finds nothing, and runs against a real GNOME Keyring on Ubuntu 24.04 in CI.
- **Plex, SMB and WebDAV against real servers**: their stored forms are tested; the VM runs used Jellyfin.
- **The refused-store message in the application's window**: the refusal was seen through the command line.
