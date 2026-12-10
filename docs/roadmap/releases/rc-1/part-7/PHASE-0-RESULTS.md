# RC 1 Part 7, Phase 7.0: results (2026-12-11)

Plan: [PHASE-0-BASELINE.md](PHASE-0-BASELINE.md). Part 7: [PART-7.md](PART-7.md).

## 1. Verdict

**PASS WITH LIMITATIONS.**
- Every exit criterion is met (section 9).
- **Limitations:** `sudo` in the Ubuntu QA VM needs the developer; the VM holds Part 5's installed `.deb`, so a fresh install needs a decision; Docker's engine is not running; no physical device is attached; repository webhooks and the immutable-releases setting could not be read with the local token.
- None of these blocks Phase 7.0. Each is a dependency of a later phase ([RISK-REGISTER.md](RISK-REGISTER.md)).

Nothing was tagged, drafted, released, dispatched, uploaded, submitted or deployed.

## 2. Windows workstation

The same laptop Part 6 used under Ubuntu, now booted into Windows: the same CPU and GPUs, and the QA VMs Part 6 could not reach are registered here.

| Item | Value |
| --- | --- |
| OS | Windows 11 Home, version 26H2, build 26300, 64-bit; last boot 2026-12-10 18:30 (local) |
| Machine | Lenovo 83KY |
| CPU | Intel Core Ultra 7 255HX, 20 cores, 20 threads, x64 |
| Memory | 31.4 GB (16.4 GB free when read) |
| Disk | C: 76.9 GB free of 951.6 GB |
| GPUs | Intel Graphics (Arrow Lake), driver 32.0.101.8860; NVIDIA GeForce RTX 5060 Laptop GPU, driver 32.0.16.2135; a "Virtual Display Driver" (VDD by MTT), 11.30.4.434 |
| Displays | The panel, 2560 × 1600 at 165 Hz (Intel); an external VG271U M3, 2560 × 1440 at 143 Hz (NVIDIA); the virtual display, as Windows reports them |
| Virtualisation | Virtualisation-based security running; VirtualBox 7.2.22 |

The host was not rebooted or reconfigured; nothing was installed or upgraded.

## 3. Development tools

| Tool | Version | Needed |
| --- | --- | --- |
| Git | 2.52.0.windows.1 | Now |
| Git LFS | 3.7.1 | Not applicable (no LFS in `.gitattributes`) |
| Java on `PATH` | Temurin 22.0.2 (`JAVA_HOME` unset) | Runs Gradle. The build's toolchain is JDK 21 (`jvmToolchain(21)`), found in Gradle's provisioned JDKs (Adoptium 21, Azul 21; also 17 and 25) |
| Gradle | Wrapper 9.7.1 (`./gradlew --version --offline` ran) | 7.1, 7.2 (local builds) |
| Android SDK | `%LOCALAPPDATA%\Android\Sdk`: platforms 36, 36.1, 37.0; build tools 35.0.0, 36.0.0, 36.1.0; adb 1.0.41 (37.0.1); AVDs `Reflux_Phone`, `Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_TV`, `Reflux_TV_Release` (and other projects' AVDs) | 7.1 (B-169 fallback), 7.2, 7.5 |
| Node.js / npm | 22.14.0 / 10.9.2 (the website uses `npm ci`; CI uses Node 22) | 7.3 |
| pnpm / yarn | 10.30.1 / absent | Not applicable |
| Python | `python` 3.11.9, `python3` 3.14.2 (`release.py` runs with `python -I`) | 7.2 |
| Docker | Client 29.9.3; Docker Desktop's engine not running | Later, optional (container checks) |
| WSL | 2.6.3, kernel 6.6.87.2; distributions `Ubuntu` and `docker-desktop`, both stopped | Optional |
| GitHub CLI | 2.94.0 | Now |
| VirtualBox | 7.2.22r175245 (`VBoxManage` not on `PATH`; in `C:\Program Files\Oracle\VirtualBox`) | 7.1, 7.2 |
| Vercel CLI | Not installed | Not needed: deployments come from Vercel's Git integration; the preview is audited in a browser (7.3) |
| Inno Setup | Not installed | Not needed: `inno_setup.py` fetches the pinned 7.1.1 and checks it |
| `dpkg-deb`, `fakeroot` | Not on Windows | The `.deb` is built on Linux (the release workflow, or the VM) |

**Authentication.**
- **GitHub CLI:** signed in as the repository's account (keyring), with scopes `repo`, `workflow`, `read:org`, `gist`; the token was neither printed nor recorded.
- **The remote:** `git fetch` succeeded.
- **Secrets and variables:** read by name only.
  - Secrets: `REFLUX_UPLOAD_KEYSTORE_BASE64`, `REFLUX_UPLOAD_KEY_ALIAS`, `REFLUX_UPLOAD_KEY_PASSWORD`, `REFLUX_UPLOAD_STORE_PASSWORD`.
  - Variables: `REFLUX_TRAKT_CLIENT_ID`, `REFLUX_UPLOAD_CERT_SHA256`.
- **Vercel:** no CLI session; not needed in 7.0.

## 4. Repository

| Item | State |
| --- | --- |
| Directory | `C:\Users\<user>\Documents\Projects\reflux` |
| Branch | `rc-1`, tracking `origin/rc-1`, 0 ahead, 0 behind |
| HEAD | `710312a` ("docs: record RC 1 Part 6's commit and hosted CI"), equal to `origin/rc-1` |
| Working tree | Clean: no modified or untracked files |
| Since Part 5 (`692cb9f`) | `a604cb2` (B-159 fix, Part 6 closeout), `710312a` (Part 6's CI record) |
| `main`, `beta-3` | Both `d034c05` (2026-12-03), level with `origin` |
| Other local branch | `rehearsal/1.0.0-rc.1` at `ecb70a1` ("release: 1.0.0-rc.1"), Part 5's local rehearsal, never pushed, checked out in a worktree in a temporary folder. Left as it is |
| Tags | `v0.9.0-beta.3`, `v0.9.0-beta.2`, `v0.9.0-beta.1`, `v0.9.0-alpha.2`. **No `v1.0.0*` tag**, locally or on `origin` |
| GitHub releases | `v0.9.0-beta.3`, `v0.9.0-beta.2`, `v0.9.0-beta.1` (pre-releases); a draft "store listing assets" for 0.9.0-beta.2. **No RC 1 release or draft** |
| Version | `reflux.version=0.9.0-beta.3` |
| Branch protection | None on `main`; no rulesets |
| Documentation links | `tools/docs/check_links.py`: 2721 relative links, 0 broken (before this phase's changes) |

## 5. CI and the release rehearsal

Times are UTC.

| Commit | Workflow | Run | Result |
| --- | --- | --- | --- |
| `a604cb2` | CI | 48609387653 | **success**: 19 jobs (as Part 6 recorded) |
| `a604cb2` | Release (rehearsal) | 48609387870 | **success**: 3 jobs passed; Promote, Draft, Verify skipped (no tag or candidate) |
| `710312a` | CI | 48615483535 | **success**: 19 of 19 jobs, ended 18:53:13 (Windows UI shard 1 the last, 18:52:14; "All checks passed" success) |
| `710312a` | Release (rehearsal), attempt 1 | 48615483756 | **failure**: "Linux archive and Ubuntu package" failed in `:desktop:app:checkRuntime`: Maven Central answered **429 Too Many Requests** for `org.jetbrains.compose:gradle-plugin-internal-jdk-version-probe:1.12.1`. External; the kind B-162 records. Android, Windows, and provenance skipped |
| `710312a` | Release (rehearsal), attempt 2 | 48615483756 | **success** (re-run of the failed jobs, a push-event rehearsal: no tag, no candidate, no secret): Linux archive and Ubuntu package, Windows libmpv, Android, Windows, and provenance passed; Promote, Draft, Verify skipped as expected. Ended 18:58:29 |

When Part 6's session ended, `710312a`'s CI was still running. It finished green before this phase's push, so the push did not cancel it.

## 6. VM availability

VirtualBox 7.2.22r175245. Four VMs are registered, all powered off at the start:

| VM | Guest | Resources | Network | Snapshot (current) | Last state change |
| --- | --- | --- | --- | --- | --- |
| `Reflux-QA-Ubuntu-26.04` | Ubuntu 26.04 LTS | 4 vCPU, 8 GB, EFI, VMSVGA with 3D, 128 MB | NAT; SSH forward 127.0.0.1:2222 | "before-part5-phase1" (the disk is its differencing image) | 2026-12-10 05:45 |
| `Reflux-QA-CachyOS` | CachyOS (Arch) | 4 vCPU, 6 GB, EFI, VMSVGA with 3D, 128 MB | NAT; SSH forward 127.0.0.1:2223 | "clean, before Reflux" | 2026-12-10 06:02 |
| `Reflux-QA-Windows-11` | Windows 11 | 4 vCPU, 8 GB, EFI, VBoxSVGA, no 3D | NAT; no forward | "clean, before Reflux" | 2026-12-06 08:23 |
| A fourth VM, another project's | Ubuntu | — | NAT; SSH forward 127.0.0.1:**2222** | — | Another project's VM; not Reflux's, not touched |

Audio output is off in the Ubuntu and CachyOS VMs, on in the Windows VM. No shared folders were listed. **No snapshot was taken, restored or deleted.**

**Access check, `Reflux-QA-Ubuntu-26.04` only:** started headless (nothing on the developer's screens), reached over SSH with the existing key, the stored host key matched; read-only commands; shut down by the ACPI power button; back to "poweroff" within about 5 s, the snapshot unchanged.

| Read | Value |
| --- | --- |
| Host name, system | `rs-vm`; Ubuntu 26.04 LTS, kernel 7.0.0-48-generic; `systemctl is-system-running`: running |
| SSH | Works by key for the VM's user; the guest's uptime read 2 minutes at the first successful command |
| Installed | `reflux 1.0.0~rc.1` (Part 5's qualification `.deb`, status `ii`), `/opt/reflux` present; `libmpv2 0.41.0-2ubuntu4` |
| User data | `~/.local/share/reflux` present (from Part 5's runs) |
| `sudo` | Needs a password (`sudo -n`: "interactive authentication is required") |
| Disk, memory | `/` 58 GB, 35 GB free; 7.2 GiB memory |

**What this means for Phase 7.1:**
- The VM is usable for the `.deb`'s lifecycle.
- A fresh install needs Part 5's package purged first (with `sudo`) or the snapshot restored. Both are the developer's decision.
- `dpkg` needs `sudo`, which the developer must provide without it being written down.
- The CachyOS and Windows VMs were not started; their configuration was read only.
- **What these VMs cannot show:**
  - a VM result qualifies packaging and desktop behaviour in that guest, not a physical GPU, display path or sound card;
  - no VM here can establish B-161's condition (Intel drawing, NVIDIA scanning out a 4K HDMI screen);
  - B-159's condition (Intel hardware decoding) is out of reach for the same reason.

## 7. Release automation

Mapped in [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md).
- **Nothing in the repository publishes.** The only release action in a workflow is a draft. It is created by `release.yml` dispatched with an existing tag.
- **Store uploads are manual.**
- **The website deploys through Vercel's Git integration:** previews from `rc-1`, production from `main`.
- **No workflow reacts to GitHub release events.**
- **The safe route to a candidate:** the promotion commit on `rc-1`, then a dispatch with `candidate: true`, each on the developer's word. Neither creates a tag or a draft.

## 8. Publication actions

None. No tag was created or pushed. No release or draft was made, no workflow was dispatched, and nothing was uploaded to Google Play or Amazon. No production deployment was made, and nothing was merged into `main`. The only GitHub action was re-running the failed jobs of a push-event rehearsal. Pushing this phase's commit to `rc-1` starts CI, a rehearsal and a team-only Vercel preview, as every push does.

## 9. Exit criteria

| Criterion | Result |
| --- | --- |
| Windows environment documented | **PASS** (sections 2, 3) |
| Repository state verified | **PASS** (section 4) |
| Relevant CI results checked | **PASS** (section 5: `a604cb2` green; `710312a` green, its rehearsal after one external failure) |
| Release automation understood | **PASS** ([trigger map](RELEASE-TRIGGER-MAP.md); webhooks and immutable releases not readable, recorded) |
| Available VMs identified | **PASS** (section 6; Ubuntu QA VM access verified) |
| Part 7 plan documented | **PASS** ([PART-7.md](PART-7.md), this folder) |
| No publication actions performed | **PASS** (section 8) |

## 10. Next: Phase 7.1

Not started. Its scope is in [PART-7.md](PART-7.md#phase-71-final-qualification-and-release-blockers). It needs these from the developer:
- how `sudo` is given in the Ubuntu VM;
- a clean starting state: purge or snapshot restore;
- whether B-161 is re-run on the laptop's Ubuntu;
- whether B-165 is re-run in the CachyOS VM.
