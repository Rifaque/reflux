# Development environments

The virtual machines, emulators, WSL distributions and containers on the Windows 11 development machine that Reflux uses or that take its space: what each is for, and when it goes. The rules are in [AGENTS.md](../../AGENTS.md#development-environment-and-storage-hygiene). Sizes are what was allocated on disk, not maxima.

**State of 2026-12-20, before the cleanup.** Nothing has been removed yet. The system drive had 36 to 39 GB free of 1,022 GB.

## Android emulators (`~/.android/avd`)

| AVD | Purpose | Size | Last used | Keep |
| --- | --- | --- | --- | --- |
| `Reflux_Phone` | Phone layouts and walks without the physical phone | 8.7 GB | 2026-12-13 | Yes |
| `Reflux_Tablet` | 2560 × 1600: the desktop sidebar on Android | 10.3 GB | 2026-12-10 | Yes |
| `Reflux_Tablet7` | 1920 × 1200: the tablet rail, store captures | 8.7 GB | 2026-12-10 | Yes |
| `Reflux_TV` | Google TV; there is no physical one | 8.1 GB | 2026-12-10 | Yes |
| `Reflux_TV_Release` | An earlier release check on a TV image | 3.9 GB | 2026-11-08 | Candidate for removal, after its contents are looked at |
| `Medium_Phone_API_36.1` | Not known | 10.9 GB | 2026-12-11 | Left: purpose not known |
| `ExtendSpace_Tablet`, `ExtendSpace_Tablet_169` | Another project's | 7.0 and 5.6 GB | 2026-12-04, 2026-12-03 | Left: not Reflux's |

System images: `android-36.1` `google_apis_playstore` (2.4 GB, phones and tablets) and `android-36` `google-tv` (8.3 GB, televisions). Both are in use.

## VirtualBox

| VM | UUID | Purpose | Size | Keep |
| --- | --- | --- | --- | --- |
| `Reflux-QA-Windows-11-Final` | `1dbe5c8f-1c86-4e16-90c3-d3f7f44efe71` | The maintained Windows QA VM. Its disk is independent. Set up; updates, the runtime and a baseline snapshot are still to do | 22.3 GB | Yes |
| `Reflux-QA-Windows-11` | `95fdd409-9976-4411-9eaa-3396a3feacf4` | Replaced: a disk of its chain is missing | 24.2 GB | Goes when `-Final` is verified |
| `Reflux-QA-Windows-11-B231` | `53849f1e-1edf-4e03-983f-a4f8f5deeb0a` | B-231's runs | 26.6 GB | Goes when `-Final` is verified and B-231's evidence is copied out |
| `ExtendSpace-QA-Ubuntu-26.04` | `28aeaf57-7e22-418f-815c-e1d0f73bbfb6` | Another project's | 11.1 GB | Left: not Reflux's |

The earlier Ubuntu and CachyOS QA VMs were deleted on 2026-12-16, on purpose ([D-76](../roadmap/v1-completion/stage-1/DECISIONS.md#decisions)). One Ubuntu QA VM is to be made for the Linux gate (D-90); it goes when Linux acceptance no longer asks for it. An installation image of CachyOS (3.1 GB) is left from the deleted one.

## WSL and Docker

| Environment | Purpose | Size | Keep |
| --- | --- | --- | --- |
| WSL `Ubuntu` | Linux unit and engine tests, packaging | 14.4 GB | Yes, until its contents are reviewed |
| WSL `docker-desktop`, `docker_data.vhdx` | Docker Desktop's own | 58.6 GB | Yes: never removed by hand. Images, volumes and build cache are to be listed and removed by name |
