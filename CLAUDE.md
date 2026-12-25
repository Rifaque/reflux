# Reflux — Claude Code

**Read [AGENTS.md](AGENTS.md) first.** It is the project's instructions for every agent: mission, principles, architecture rules, workflow, quality bar, and the documents that are the source of truth. This file only adds what is specific to working here with Claude Code: where to find the current state, and the machines and rules for testing.

### Contributor Attribution Policy
- Never add Claude, Anthropic, any AI agent, AI assistant, or yourself as a contributor, author, co-author, committer, or sign-off in any repository metadata.
- Never add `Co-Authored-By` trailers, AI attribution lines, bot identities, or AI-related credits to commit messages.
- Never add yourself to `CONTRIBUTORS`, `AUTHORS`, `README`, release notes, changelogs, package metadata, copyright notices, or other project attribution records.
- All commits and project contributions must be attributed solely according to the repository's existing human author identity and the actual human contributors.
- Do not modify Git author/committer identity or attribution settings to introduce an AI identity.
- This policy applies to every Claude session, subagent, spawned agent, and future AI-assisted workflow operating in this repository.

**Enforcement:** Treat this as a mandatory, repository-wide instruction. Preserve it across future edits to `CLAUDE.md`. Do not remove, weaken, or override it unless the repository owner explicitly requests it.

## Where the work stands

- **Status:** [docs/ROADMAP.md](docs/ROADMAP.md), "Where Reflux is", is the one statement of it. Which document is authoritative for what: [README.md](README.md#documentation). Anything under [docs/history/](docs/history/README.md) is the past, never current.
- **Current state:** not repeated here; read ROADMAP.md, "Where Reflux is". The active programme is **Beta 4** (`0.9.0-beta.4`): [its index](docs/roadmap/v1-completion/README.md), with the features, criteria and decisions in `stage-1/`, the implementation plan in `stage-2/` and the qualification in `stage-3/`. A stage starts only when the developer opens it. Release candidates are a separate, later programme; [RC 1](docs/history/RC1-REHEARSAL.md)'s Parts 1 to 8.10 are history and Beta 4's baseline, and published nothing.
- **Durable facts:** `0.9.0-beta.3` is tag `v0.9.0-beta.3` on `7113a04` (versionCode 90033). Branches: `beta-4` is active, Stage 2 works on feature branches from it; `rc-1` is kept as history and not changed; `main` and `beta-3`. The source declares `0.9.0-beta.4` since 2026-12-13, not published; `1.0.0-rc.1`, which it declared before, was never published either.
- **Issues:** every issue's detail and state is in [docs/BETA-BUG-TRACKER.md](docs/BETA-BUG-TRACKER.md) (B-001 onward, F-001 onward, F-P1 to F-P4, the index of the personal issues B2-001 to B2-019, and the open decisions carried from Beta 3). Read an issue's entry before working on it and update it *as the work happens*: investigation, cause, fix, tests, each kind of verification, blockers. Code changed without its entry updated is incomplete work. New issues take the next free ID (the tracker's current status names it); phase changes and deferrals are the developer's decisions. Evidence and status rules: [AGENTS.md](AGENTS.md#evidence-and-status).
- **Rewritten history:** commits cited by an old short hash are found in [COMMIT-MAP-2026-11-27.md](docs/history/verification/COMMIT-MAP-2026-11-27.md) (attribution trailers removed from `main` and `beta-3`) and [COMMIT-MAP-2026-12-03.md](docs/history/verification/COMMIT-MAP-2026-12-03.md) (seven `beta-3` messages reworded). The tags were not moved: `v0.9.0-beta.1`, `v0.9.0-beta.2` and `v0.9.0-alpha.2` point at commits that are no longer on a branch.
- Versions change only when the developer asks, following [docs/release/VERSIONING.md](docs/release/VERSIONING.md).
- Nothing is merged, pushed, deployed, released, or changed in a store console without the developer's explicit approval for that action.
- Defaults that are acceptance criteria, not preferences: phone and tablet interface haptics **off** (opt-in); controller rumble **off** until turned on (F-006, decided 2026-11-30); video haptics **off**, separately from both; statistics **off** (informed opt-in, nothing sent before it, no third-party SDK without review).
- Store assets per release live in `store-assets/release-<version>/` (LaunchFrame, the plugin `launch-frame@launch-frame`; its skill is `launch-frame:launch-frame`).

## Testing environment

Record every result in docs/verification/VERIFICATION.md with the environment it ran in, and **never report an emulator, VM, or container result as a physical-device result.** Device serials, network addresses, and credentials are kept out of the repository: find devices with `adb devices`, and ask the owner when one is missing. Never write a password, token, or key into a file.

| Environment | Kind | Used for |
| --- | --- | --- |
| Windows 11 development machine | Physical | Desktop app, packaged builds, the full `./gradlew check`, window tests (`-Preflux.windowTests=true`) |
| Xiaomi Pad 7 (HyperOS, Android 16) | Physical, USB adb | Tablet. HyperOS refuses USB installs (`INSTALL_FAILED_USER_RESTRICTED`) until the owner accepts them on the device |
| Nothing Phone (2a) (Android 17) | Physical, USB adb | Phone |
| Fire TV Stick 4K Plus | Physical, network adb (its address changes; ask) | Fire TV |
| Google TV emulator (AVD `Reflux_TV`, Android 16) | **Emulator** | Android TV / Google TV. There is no physical Google TV; results are "Verified on emulator" |
| Phone and tablet emulators (AVDs `Reflux_Phone`; `Reflux_Tablet`, 2560 × 1600 at 320 dpi, made 2026-11-19) | **Emulator** | When the physical phone or tablet is not attached, or cannot be used. Run them headless (`-no-window`) so nothing appears on the owner's screens. At 1280 dp wide `Reflux_Tablet` is laid out with the desktop sidebar. For the tablet rail and 1920 × 1200 captures, on `Reflux_Tablet`: `adb shell wm size 1920x1200` (960 × 600 dp at its own 320 dpi), and `adb shell wm size reset` and `wm density reset` afterwards, also when the run fails. `Reflux_Tablet7` was that size and was deleted on 2026-12-25 |
| WSL2 Ubuntu 24.04 (JDK 21, libmpv2, `de_DE` locale, Xvfb, ffmpeg) | **VM** | Linux unit and engine tests, packaging the Linux tarball. Not a Linux desktop: no real display or sound |
| Docker Desktop containers (Ubuntu 22.04 and 24.04, Debian 12, Fedora 41, Arch) | **Containers** | Clean-distribution checks of the tarball and the libmpv hint |
| Ubuntu QA virtual machine `Reflux-QA-Ubuntu-26.04` (VirtualBox 7.2, host name `rs-vm`) | **VM** | A Linux desktop session for walks. Created 2026-11-19 from the Ubuntu 26.04 desktop ISO: 4 vCPU, 8 GB RAM, 60 GB disk, EFI, VMSVGA with 3D acceleration and 128 MB video memory, NAT. Ubuntu 26.04 installed (GNOME on Wayland; Reflux runs through XWayland), with `libmpv2` 0.41, ffmpeg, OpenJDK 21 (for the CLI), wmctrl, the `de_DE.UTF-8` locale, and an SSH server reached at `127.0.0.1:2222` through a VirtualBox NAT forward, by key only (a session adds its own key through the VM's terminal). Drive it with `VBoxManage controlvm … keyboardputscancode` and `screenshotpng`; xdotool's input asks GNOME for remote-desktop permission, which is not to be granted. Its sign-in is the owner's and is never written down. An older, unregistered `Ubuntu` VM folder (6 vCPU, 6 GB, no 3D, saved state) is left as it was; say which VM a result came from |
| Windows QA virtual machine `Reflux-QA-Windows-11-Final` (VirtualBox 7.2) | **VM** | Setup, update from Beta 3, removal, the scheduled check and its notification, start-up after a restart, and what a screen reader is given. Windows 11 Home, Defender on, 3D off: it says nothing about hardware decoding or the picture's speed. It now and then stops (its clock stands still) and has to be reset; a run that overlaps that is not counted. Snapshots only while it is off. Its sign-in is the developer's and is never written down |
| CachyOS QA virtual machine `Reflux-QA-CachyOS` (VirtualBox 7.2) | **VM** | A second Linux desktop, two window managers in one installation. Created 2026-12-09 (RC 1 Part 5, Phase 1): 4 vCPU, 6 GB RAM, EFI, VMSVGA with 3D acceleration and 128 MB video memory, NAT, audio output off. CachyOS rolling, KDE Plasma and GNOME, each a Wayland session chosen at Plasma Login Manager (Reflux runs through XWayland), mpv (libmpv) from CachyOS's repositories, OpenJDK 21, ffmpeg; SSH by key through a VirtualBox NAT forward; snapshot "clean, before Reflux". No VA-API in the guest: every play is software-decoded. On this host, while another VM writes a live snapshot, guests stall for minutes ("Guest seems to be unresponsive" in VirtualBox's log); a run that overlaps a stall is not counted. Its sign-in is the developer's and is never written down |

**Android emulator reuse policy:** Reuse the project's existing AVDs instead of creating new ones. The standard devices are `Reflux_Phone`, `Reflux_Tablet` and `Reflux_TV`. Before creating, cloning or modifying an AVD, look at the existing inventory and get the developer's explicit approval. Use ADB display-size and density overrides, and build variants, to cover other device dimensions and release configurations where practical. Never modify or delete an AVD used by another project, especially any `ExtendSpace_*` AVD, or shared Android system images.

**Linux acceptance is the Ubuntu QA VM's** (DECISIONS.md, 2026-12-04, "RC 1 Part 1: how it is accepted"): an issue whose acceptance criteria pass in `Reflux-QA-Ubuntu-26.04` is **Verified (Linux VM)** and closed; physical Linux testing is not required, and a VM result is never called physical. It closes an issue only where the VM exercises the issue's own conditions: B-159 (Intel hardware decoding) and B-161 (a 4K HDMI screen on another GPU) are out of a VirtualBox guest's reach, so a clean VM run for them is "not reproduced in the VM", never Verified (DECISIONS.md, 2026-12-09, RC 1 Part 5). Exercise the integrated renderer there (`linux-mpv-gl-integrated` in the log): CI's Linux runs use the fallback and are not evidence for it. A container never stands for a desktop. No live Jellyfin server at two addresses is available; that check is a procedure in VERIFICATION.md. Acceptance is automated, simulated, emulator or VM evidence; nobody is asked to test by hand, and what automation cannot reach is recorded as a limitation.

**Android instrumented tests** run with `am instrument` against the debug build (`dev.rsxdevelops.reflux.debug`), installed beside the store build, never over it. **Website checks** (`website/`): `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots` (screenshots in `website/test-results/layout/`, to be looked at, not only counted).

**Never drive the owner's desktop or devices while they are in use.** Before any SendKeys, window move, or screen capture on Windows, or an instrumented run on the phone or tablet, check what is in front, and ask if unsure. On 2026-11-19 a script's keystrokes reached the owner's game. The Pad 7's debug build has a PIN on Main: never guess it, clear the app, change it, or remove it. When the owner gives it for a session, pass it only on the command line (`am instrument -e unlockPin …`, read by `PhaseTwoWalkOnDeviceTest`), never into a file. The Pad 7 has no vibrator, so it shows no Interface haptics switch.

**Input and haptics rules (Phase 2):**
- Every text field goes through `Modifier.textEntry`; no screen sets `textInputActive`.
- Everything felt goes through `Haptics`; `HapticsTest` fails otherwise.
- X opens Media Quick View on a focused film or show (F-P3), and a remote's Menu does on a card; Y toggles the sidebar (F-P2); a controller's Start (≡) shrinks the sidebar to its icons and back where there is a sidebar, and opens Sources where there is none (F-P1, 2026-11-24); on the Reflux keyboard the left stick's press is Shift and LT the symbols page (CACHY-005); the right stick moves through scenes in the full player (B-029), and pressing it brings the mini-player back to the full player (B-068); RT, or B held, closes the mini-player (B-052); LT hides and shows every hint, in the player too, kept across restarts (B-067); View stays fullscreen; see INPUT_MODEL.md, "Controller mapping".
- A physical keyboard never presses, lights or moves a key of the Reflux keyboard (F-P4, D5).
- Desktop input automation goes through a guard: send keys only after checking the foreground window is the Reflux test process (raise it with `AttachThreadInput`, never by sending keys), move the pointer only where Reflux's window is under it, and capture only Reflux's own windows (PrintWindow), never the screen.

**Known intermittents** (not to be "fixed" by weakening the test): `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` and `AccessibilityTest.withoutAScreenReaderTheyStillGo` (B-044: the player's chrome mixes the test clock and the wall clock). Re-run, and record both runs. `AboutWindowTest`'s failure was a stale test, fixed in Phase 3 (B-045).

## Clean up VMs and test environments

Applies to VirtualBox VMs, WSL distributions and chroots, Docker containers, images and volumes, and Android emulators. It binds everyone who works here, in every worktree. The inventory is [docs/engineering/ENVIRONMENTS.md](docs/engineering/ENVIRONMENTS.md); the general rules are in [AGENTS.md](AGENTS.md#development-environment-and-storage-hygiene).

1. **Reuse before creating.** Use an existing environment if it can do the job. Create a new one only if none can, and say why.
2. **Track what you create.** Prefix names with `reflux-tmp-` and record each item in the task notes, including snapshots, extra disks, ISOs, containers, volumes and chroots.
3. **Clean up when the work is done,** including when it fails or is abandoned. First copy out any logs, screenshots or builds worth keeping. Then:
   - **VirtualBox:** shut down the VM, then `VBoxManage unregistervm "<name>" --delete`. Delete temporary snapshots with `VBoxManage snapshot`, never by deleting `.vdi` files.
   - **Docker:** run throwaway containers with `--rm`. Remove the containers, volumes, images and build cache you created.
   - **WSL:** remove the chroots, packages and build files you added. Run `wsl --unregister` only on a distribution you created for this task, **never** on `Ubuntu` or `docker-desktop`.
   - **Emulators:** shut them down. Create no new AVDs; use the kept ones.
   - **Temp:** delete the `reflux-*` items your run created in `%TEMP%`.
4. **Delete only what you created in this task.** Never remove the permanent environments below, anything belonging to ExtendSpace or another project, or anything another agent is using. If unsure who owns something, ask the developer.
5. **No broad cleanup commands** such as `docker system prune`, `docker volume prune` or `wsl --shutdown` without asking the developer. They affect other projects and running work.
6. **A task is not done until its cleanup is.** End the final report with what was created, what was removed, what was kept and why, and the free space on C: before and after.

Permanent environments:

- VirtualBox: `Reflux-QA-Windows-11-Final`, `Reflux-QA-Ubuntu-26.04`
- WSL: `Ubuntu`
- Emulators: `Reflux_Phone`, `Reflux_Tablet`, `Reflux_TV`, `Medium_Phone`
- Installer ISOs, including the Windows 11 one in Downloads
