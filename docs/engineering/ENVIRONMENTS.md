# Development environments

The virtual machines, emulators, WSL distributions and containers on the Windows 11 development machine that Reflux uses or that take its space: what each is for, and when it goes. The rules are in [AGENTS.md](../../AGENTS.md#development-environment-and-storage-hygiene), those for the shared `Dev-*` devices [in a section of their own](../../AGENTS.md#shared-test-devices). Sizes are what was allocated on disk, not maxima.

**Renamed on 2026-12-26, old name to new** (records from before keep the old ones; so do the AVD folders and some VM disk files, on purpose): `Reflux_Phone` → `Dev-Phone`; `Reflux_Tablet` → `Dev-Tablet`, a different AVD, formerly `ExtendSpace_Tablet`; `Reflux_TV` → `Dev-TV`; `Reflux-QA-Ubuntu-26.04` → `Dev-Ubuntu`; `Reflux-QA-Windows-11-Final` → `Dev-Windows`.

**State of 2026-12-26.** The system drive has 213 GB free. There is one checkout, `Documents/Projects/reflux`, and no worktree.

## Android emulators (`~/.android/avd`)

| AVD | Purpose | Size | Last used | Keep |
| --- | --- | --- | --- | --- |
| `Dev-Phone` | Phone layouts and walks without the physical phone. 1080 × 2400, 420 dpi | 8.5 GB | 2026-12-26 | Yes, shared |
| `Dev-Tablet` | Tablet layouts, by size override: the desktop sidebar, and the tablet rail with 1920 × 1200 captures. 1600 × 2560, 320 dpi | 6.9 GB | 2026-12-26 | Yes, shared |
| `Dev-TV` | Google TV; there is no physical one | 7.9 GB | 2026-12-25 | Yes, shared |
| `Medium_Phone_API_36.1` | Another project's (Layers) | 10.9 GB | 2026-12-11 | Left: not Reflux's |
| `ExtendSpace_A17` | Another project's | 6.1 GB | | Left: not Reflux's |

System images: `android-36.1` `google_apis_playstore` (2.4 GB, phones and tablets, shared with other projects) and `android-36` `google-tv` (8.3 GB, televisions). Both are in use and stay.

**`Reflux_Tablet` was retired on 2026-12-26; `Dev-Tablet` replaces it.** The same build gave the same results and identical pictures on both, at both tablet sizes ([comparison](../verification/VERIFICATION.md#dev-tablet-compared-with-reflux_tablet-emulators-2026-12-26)). It held a debug build with the demo library; two pictures of a test video are kept in `.reflux/kept`. 10.0 GB freed, measured.

**AVD cleanup of 2026-12-25.** `Reflux_Tablet7` was looked into with a read-only start (a debug build with the documented demo library, nothing that exists nowhere else) and deleted: 9.1 GB freed, measured. What it was for was first seen on `Reflux_Tablet` at 1920 × 1200: 960 × 600 dp, the rail, and a 1920 × 1200 picture. `Reflux_Tablet`'s `default_boot` of 2026-11-19 went too, 4.3 GB. It was no snapshot that could be loaded, only the file the emulator keeps its memory in (`ram.img`), and every start makes it again: deleting it saves nothing that lasts. `Reflux_TV_Release` followed, on the developer's decision: 4.1 GB freed, measured. It held a release-signed `0.9.0-alpha.2` under the old application ID, two small sample titles, and three sources: a local folder, an SMB share and a WebDAV share of test servers (the types as the check of 2026-11-08 records them; the app names both shares "Network share"). None of it is needed any more. `Reflux_Phone`, `Reflux_Tablet` and `Reflux_TV` were each started after the first deletion and reached the home screen.

## VirtualBox

| VM | UUID | Purpose | Size | Keep |
| --- | --- | --- | --- | --- |
| `Dev-Windows` | `1dbe5c8f-1c86-4e16-90c3-d3f7f44efe71` | The maintained Windows QA VM. Its disk is independent; Beta 4's candidate was installed, updated, played and removed in it. Starting snapshot "dev-baseline-2026-12-26": as Reflux's tests left it, not a fresh installation. Looked into on 2026-12-26: Windows 11 Home 26H2 (26300.10251), the published Beta 4 installed (282 files, each as in its archive), no server sign-in found in its current library, and about 1.4 GB of leftovers from tests: `C:\click`, `b3`, `starts-home*`, `boots*` and `silent.log` in the user's folder, `Videos\films`, three installers and archives in Downloads, three spare Reflux data folders, `reflux-*` in Temp; and a shared folder `q` into Reflux's `.reflux/kept` | 27.4 GB | Yes, shared |
| `Dev-Ubuntu` | `b4d98b08-ca69-41cd-ad49-069cc0ce751b` | The Linux gate (D-90): a desktop session with GNOME. Starting snapshot "clean desktop, no media libraries" | 18.3 GB | Yes, shared |

The earlier Ubuntu and CachyOS QA VMs were deleted on 2026-12-16, on purpose ([D-76](../decisions/DECISIONS.md#beta-4-programme)). `Reflux-QA-Windows-11` (`95fdd409-9976-4411-9eaa-3396a3feacf4`) and `Reflux-QA-Windows-11-B231` (`53849f1e-1edf-4e03-983f-a4f8f5deeb0a`) are no longer registered, and their folders are gone. The installation images of CachyOS (3.0 GB) and Ubuntu (6.0 GB) are kept beside the VMs, and that of Windows 11 (8.4 GB) in Downloads. The folder `Ubuntu` holds four small files of an installation that was never finished.

## WSL and Docker

| Environment | Purpose | Size | Keep |
| --- | --- | --- | --- |
| WSL `Ubuntu` | Linux unit and engine tests, packaging | 22.2 GB in use; its disk file is larger until compacted | Yes |
| WSL `docker-desktop`, `docker_data.vhdx` | Docker Desktop's own | 58.6 GB | Yes: never removed by hand. What is in it is below |

Inside Docker (2026-12-23, listed, nothing removed; in Docker's own decimal gigabytes, and layers shared by images and cache are counted twice):

| What | Size | Whose | Keep |
| --- | --- | --- | --- |
| 581 unnamed volumes, 573 of them used by no container | 52.0 GB | Mostly other projects': of twelve looked into, nine are MongoDB and one PostgreSQL databases of September and October, two belong to test servers for media | Left: not known to be disposable |
| 35 images | 22.4 GB | Reflux's distributions and test servers, and other projects' | Left |
| Build cache | 23.2 GB, 16.6 GB of it reclaimable | Mixed | Left |
| `reflux-gradle` | 1.6 GB | Reflux: the Gradle cache of the Linux check (`tools/ci/linux-check.sh`) | Yes |
| `nexus*`, `n8n_data`, `docker_postgres_data` | 0.4 GB | Other projects' data | Yes |

The 17 `reflux-qualify-*` volumes and the SMB and WebDAV test servers were removed on 2026-12-25, Beta 4 being published; `qualify.sh` makes its volumes again when it runs. The unused volume `reflux-libmpv-fresh` went on 2026-12-26.
