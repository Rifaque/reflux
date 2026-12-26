# Development environments

The virtual machines, emulators, WSL distributions and containers on the Windows 11 development machine that Reflux uses or that take its space: what each is for, and when it goes. The rules are in [AGENTS.md](../../AGENTS.md#development-environment-and-storage-hygiene). Sizes are what was allocated on disk, not maxima.

**State of 2026-12-23.** Since the first inventory (2026-12-20) the two replaced Windows VMs are gone, 50.8 GB as measured then, and one Ubuntu QA VM was made. The system drive has 36 GB free of 1,022 GB, as before: what was freed has been taken up again, by the new VM and its installation image (25 GB), WSL's `Ubuntu` (11 GB more) and `-Final` (6 GB more), among others; Docker's disk is as large as it was. What was removed since is said below.

## Android emulators (`~/.android/avd`)

| AVD | Purpose | Size | Last used | Keep |
| --- | --- | --- | --- | --- |
| `Reflux_Phone` | Phone layouts and walks without the physical phone | 8.7 GB | 2026-12-25 | Yes |
| `Reflux_Tablet` | 2560 × 1600: the desktop sidebar on Android; at 1920 × 1200 by override, the tablet rail and store captures | 6.2 GB, 10.3 GB once started | 2026-12-25 | Yes |
| `Reflux_TV` | Google TV; there is no physical one | 8.1 GB | 2026-12-25 | Yes |
| `Medium_Phone_API_36.1` | Another project's | 10.9 GB | 2026-12-11 | Left: not Reflux's |
| `ExtendSpace_A17`, `ExtendSpace_Tablet` | Another project's | Not measured here | | Left: not Reflux's |

System images: `android-36.1` `google_apis_playstore` (2.4 GB, phones and tablets, shared with other projects) and `android-36` `google-tv` (8.3 GB, televisions). Both are in use and stay.

**Android emulator reuse policy:** Reuse the project's existing AVDs instead of creating new ones. The standard devices are `Reflux_Phone`, `Reflux_Tablet` and `Reflux_TV`. Before creating, cloning or modifying an AVD, look at the existing inventory and get the developer's explicit approval. Use ADB display-size and density overrides, and build variants, to cover other device dimensions and release configurations where practical. Never modify or delete an AVD used by another project, especially any `ExtendSpace_*` AVD, or shared Android system images.

**AVD cleanup of 2026-12-25.** `Reflux_Tablet7` was looked into with a read-only start (a debug build with the documented demo library, nothing that exists nowhere else) and deleted: 9.1 GB freed, measured. What it was for was first seen on `Reflux_Tablet` at 1920 × 1200: 960 × 600 dp, the rail, and a 1920 × 1200 picture. `Reflux_Tablet`'s `default_boot` of 2026-11-19 went too, 4.3 GB. It was no snapshot that could be loaded, only the file the emulator keeps its memory in (`ram.img`), and every start makes it again: deleting it saves nothing that lasts. `Reflux_TV_Release` followed, on the developer's decision: 4.1 GB freed, measured. It held a release-signed `0.9.0-alpha.2` under the old application ID, two small sample titles, and three sources: a local folder, an SMB share and a WebDAV share of test servers (the types as the check of 2026-11-08 records them; the app names both shares "Network share"). None of it is needed any more. `Reflux_Phone`, `Reflux_Tablet` and `Reflux_TV` were each started after the first deletion and reached the home screen. To use the small size: for the tablet rail and 1920 × 1200 captures, on `Reflux_Tablet`: `adb shell wm size 1920x1200` (960 × 600 dp at its own 320 dpi), and `adb shell wm size reset` and `wm density reset` afterwards, also when the run fails.

## VirtualBox

| VM | UUID | Purpose | Size | Keep |
| --- | --- | --- | --- | --- |
| `Reflux-QA-Windows-11-Final` | `1dbe5c8f-1c86-4e16-90c3-d3f7f44efe71` | The maintained Windows QA VM. Its disk is independent; Beta 4's candidate was installed, updated, played and removed in it. It has no snapshot | 28 GB | Yes |
| `Reflux-QA-Ubuntu-26.04` | `b4d98b08-ca69-41cd-ad49-069cc0ce751b` | The Linux gate (D-90): a desktop session with GNOME | 19 GB | Until Linux acceptance no longer asks for it |
| `ExtendSpace-QA-Ubuntu-26.04` | `28aeaf57-7e22-418f-815c-e1d0f73bbfb6` | Another project's | 11.1 GB | Left: not Reflux's |

The earlier Ubuntu and CachyOS QA VMs were deleted on 2026-12-16, on purpose ([D-76](../roadmap/v1-completion/stage-1/DECISIONS.md#decisions)). `Reflux-QA-Windows-11` (`95fdd409-9976-4411-9eaa-3396a3feacf4`) and `Reflux-QA-Windows-11-B231` (`53849f1e-1edf-4e03-983f-a4f8f5deeb0a`) are no longer registered, and their folders are gone. The installation images of CachyOS (3.0 GB) and Ubuntu (6.0 GB) are kept beside the VMs, and that of Windows 11 (8.4 GB) in Downloads. The folder `Ubuntu` holds four small files of an installation that was never finished.

## WSL and Docker

| Environment | Purpose | Size | Keep |
| --- | --- | --- | --- |
| WSL `Ubuntu` | Linux unit and engine tests, packaging | 25.8 GB | Yes, until its contents are reviewed |
| WSL `docker-desktop`, `docker_data.vhdx` | Docker Desktop's own | 58.6 GB | Yes: never removed by hand. What is in it is below |

Inside Docker (2026-12-23, listed, nothing removed; in Docker's own decimal gigabytes, and layers shared by images and cache are counted twice):

| What | Size | Whose | Keep |
| --- | --- | --- | --- |
| 581 unnamed volumes, 573 of them used by no container | 52.0 GB | Mostly other projects': of twelve looked into, nine are MongoDB and one PostgreSQL databases of September and October, two belong to test servers for media | Left: not known to be disposable |
| 35 images | 22.4 GB | Reflux's distributions and test servers, and other projects' | Left |
| Build cache | 23.2 GB, 16.6 GB of it reclaimable | Mixed | Left |
| `reflux-gradle` | 1.6 GB | Reflux: the Gradle cache of the Linux check (`tools/ci/linux-check.sh`) | Yes |
| `reflux-libmpv-fresh` | 63 MB | Reflux: named by no script or document | Until the developer decides |

The 17 `reflux-qualify-*` volumes and the SMB and WebDAV test servers were removed on 2026-12-25, Beta 4 being published; `qualify.sh` makes its volumes again when it runs.
| `nexus*`, `n8n_data`, `docker_postgres_data` | 0.4 GB | Other projects' data | Yes |
