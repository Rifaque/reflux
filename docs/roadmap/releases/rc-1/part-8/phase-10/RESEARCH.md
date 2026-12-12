# Part 8.10: research (B-171, B-172)

External sources read for [Part 8.10](README.md), all accessed **2026-12-12**. Each finding is marked by how strong it is: **[U]** read in upstream source code or an official specification or manual; **[I]** an upstream or distribution issue tracker; **[F]** a forum or discussion; **[R]** reproduced here (the [root-cause report](ROOT-CAUSE.md) has the runs). Pages that could not be read are listed as such; nothing below is taken from memory.

## 1. The Secret Service specification

| Finding | Source |
| --- | --- |
| A secret is a structure `(session, parameters, value: Array<Byte>, content_type)`: the value is bytes, so a conforming service keeps any byte sequence, newlines included **[U]** | [Secret Service API, single page](https://specifications.freedesktop.org/secret-service/latest-single) |
| The alias `default` names the collection clients store in; a service with no default collection has nowhere to store until one is made. `CreateCollection` may return a prompt (collection path `/` means the caller must run it) **[U]** | [Aliases](http://specifications.freedesktop.org/secret-service/latest/aliases.html), [single page](https://specifications.freedesktop.org/secret-service/latest-single) |
| A locked collection or item "may not be modified in any way, and the secret may not be read"; `Unlock` returns what it could unlock at once and a prompt for the rest, completed by the `Completed` signal **[U]** | [single page](https://specifications.freedesktop.org/secret-service/latest-single) |

## 2. GNOME Keyring's unencrypted keyring file

| Finding | Source |
| --- | --- |
| A keyring whose password is empty is written by `gkm-secret-textual.c` as a GLib key file. A valid UTF-8 secret is written with `g_key_file_set_value (file, identifier, "secret", secret)`; anything else goes to `binary-secret` as hex. It is read back with `g_key_file_get_string` **[U]** | [gkm-secret-textual.c](https://raw.githubusercontent.com/GNOME/gnome-keyring/master/pkcs11/secret-store/gkm-secret-textual.c) |
| `g_key_file_set_value` does not escape its value; GLib says to use `g_key_file_set_string` for values that need escaping. A newline in an unescaped value ends the line, so the file keeps `secret=<first line>` and the rest becomes lines the parser does not take as part of it **[U]** | [GLib, `KeyFile.set_value`](https://docs.gtk.org/glib/method.KeyFile.set_value.html) |
| The encrypted (binary) format keeps strings as a length and bytes ("uint32 + bytes, no padding"), so newlines survive **[U]** | [GNOME Keyring file format](https://wiki.gnome.org/Projects/GnomeKeyring/KeyringFormats/FileFormat) |
| An upstream report: JSON with newlines comes back differently from protected and unprotected keyrings (Ubuntu 22.04, Fedora 39). Open; no fix found **[I]** | [gnome-keyring #147](https://gitlab.gnome.org/GNOME/gnome-keyring/-/issues/147) |
| launchpadlib hit the same loss with credentials kept as several lines in an unencrypted keyring, and fixed it in 2011 (1.9.12) by Base64-encoding the value **[I]** | [Launchpad bug 745801](https://bugs.launchpad.net/ubuntu/+source/python-launchpadlib/+bug/745801) |
| With passwordless automatic login an encrypted login keyring cannot be unlocked (there is no password to derive the key from); the usual advice is an empty keyring password, and with it multi-line secrets break, and can make the keyring file unreadable **[F]** | [Omarchy discussion #3331](https://github.com/basecamp/omarchy/discussions/3331) |
| For GDM automatic login GNOME's own advice was an empty default-keyring password, "but be aware of the security implications" (closed obsolete in 2021) **[I]** | [GNOME Bugzilla 621506](https://bugzilla.gnome.org/show_bug.cgi?id=621506) |
| The keyring is not unlocked on the first automatic login but is on later ones (search summary only; the page was not read) **[I]** | [Arch bug 55950](https://bugs.archlinux.org/task/55950) |

**Conclusion:** the truncation is GNOME Keyring's, for every client, in the keyring a desktop with automatic login is advised to use. It is a long-standing, documented upstream defect; a client keeps its secrets safe by storing one line.

## 3. `secret-tool` (libsecret)

| Finding | Source |
| --- | --- |
| `store` reads the secret from standard input to end of file (`read_password_stdin`), up to 8192 bytes ("password is too long" beyond), and requires valid UTF-8. It does not cut at a newline **[U]** | [secret-tool.c](https://raw.githubusercontent.com/GNOME/libsecret/master/tool/secret-tool.c) |
| `lookup` writes the secret as it is, and adds a newline only when its output is a terminal **[U]** | same |
| `store` waits for any prompt the service raises (a new keyring's password, an unlock) before it returns **[U]** | same, and the specification's prompts (section 1) |

**Conclusion:** `secret-tool` is not where the token is lost. A store of a value past 8192 bytes fails, which Reflux reports; Reflux's encoded connections are a few hundred bytes.

## 4. Java process handling

| Finding | Source |
| --- | --- |
| "Failure to promptly write the input stream or read the output stream of the process may cause the process to block, or even deadlock" **[U]** | [`java.lang.Process`, Java 21](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Process.html) |

Reflux's earlier `ProcessRunner` waited for the process before reading its output, and did not reap a process it had stopped. Neither lost the token ([root cause](ROOT-CAUSE.md#b-171), runs through a Java copy of it), but both are fixed (the outputs are read while the process runs).

## 5. Fedora 45: oo7

| Finding | Source |
| --- | --- |
| Fedora 45 replaces GNOME Keyring with oo7 (`oo7-daemon`, `pam_oo7`, a portal backend, `oo7-cli`), and migrates GNOME Keyring's data. The change page says nothing about automatic login, a missing default collection, or the prompter **[U]** | [Fedora change: oo7 Secrets Service provider](https://fedoraproject.org/wiki/Changes/oo7_Secrets_Service_Provider), [linux-credentials/oo7](https://github.com/linux-credentials/oo7) |
| oo7-daemon logs "No default collection found, creating 'Login' keyring … (unlocked)" in one user's report; another reports the keyring made again at each start **[F]** | [Fedora discussion 202276](https://discussion.fedoraproject.org/t/solved-cant-unlock-keyring-with-seahorse/202276) |
| A Fedora 45 user unable to add keyring entries after installation **[F]** | [Fedora discussion 202541](https://discussion.fedoraproject.org/t/fedora-45-installation-issue-oo7-secrets-service-provider/202541) |
| `NameHasNoOwner` is D-Bus's answer to a call to a name no process owns; GNOME's prompter is the name `org.gnome.keyring.SystemPrompter` **[U]** | [ArchWiki, GNOME/Keyring](https://wiki.archlinux.org/title/GNOME%2FKeyring) |

**Conclusion:** under Fedora 45's automatic login oo7 had no default collection and no prompter to ask for one (Part 8's VM: "CLI prompter failed: … NameHasNoOwner"). That is the desktop's configuration, not something Reflux can repair; no oo7 issue for it was found. Reflux's part is to say so instead of a generic failure.

## 6. KDE

| Finding | Source |
| --- | --- |
| KWallet answers on `org.freedesktop.secrets` since KDE Frameworks 5.97, when its Secret Service API is enabled (`apiEnabled=true`) **[F]** | search summaries; [KDE bug 466197](https://bugs.kde.org/show_bug.cgi?id=466197) (the portal side) |

KWallet stores the value as bytes; it was not tested in this phase (see [qualification](QUALIFICATION.md)).

## 7. Pages not read

The Arch bug 55950 page (search summary only) and the GNOME Keyring FAQ (blocked to automated reading). No conclusion rests on either alone.
