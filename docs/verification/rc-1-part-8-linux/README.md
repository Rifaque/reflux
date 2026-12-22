# RC 1 Part 8: Linux package evidence (2026-12-11)

The logs behind [RC 1 Part 8](../../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)'s results. The `lifecycle/` logs and `archive-to-package-ubuntu-24.04.log` come from **containers** on the Windows 11 development machine (Docker Desktop, WSL2 backend). The three `desktop-*` folders come from **disposable VMs** (VirtualBox 7.2.22 on the same machine), each made from the distribution's official cloud image, given a GNOME session, and deleted after its run. Nothing here is physical hardware.

| Folder | Environment (VM) | Package |
| --- | --- | --- |
| [`desktop-ubuntu-26.04/`](desktop-ubuntu-26.04/README.md) | Ubuntu 26.04.1, GNOME 50.1 on Wayland, GNOME Keyring | `.deb`, and the archive before it |
| [`desktop-fedora-45/`](desktop-fedora-45/README.md) | Fedora 45, GNOME 51.1 on Wayland, SELinux enforcing, `oo7-daemon` | RPM |
| [`desktop-arch/`](desktop-arch/README.md) | Arch Linux, GNOME 51.2 on Wayland, GNOME Keyring | Arch package |

Each holds `desktop-check.log`, the output of `tools/qa/rc-1-part-8-desktop/desktop-check.sh` run inside the session, and the VM's own screenshots. The VMs were made and removed with `create-vm.sh` and `destroy-vm.sh` in the same folder.

| File | What it is | Made by |
| --- | --- | --- |
| `lifecycle/lifecycle-<distribution>.log` | A package's install, verification, start, upgrade, downgrade, reinstall, removal, purge and leftover checks (27 steps). The `portable-` logs are the archive's (10 steps) | `tools/packaging/linux/qualify.sh <dir>` (which runs `lifecycle.sh` and `portable.sh`) |
| `archive-to-package-ubuntu-24.04.log` | From the archive to the `.deb`: per-user menu entry removed, data kept | `tools/packaging/linux/archive-to-package.sh` |

**What was tested.** The `1.0.0-rc.1` archive and `.deb` were built locally from `ff92770` plus the uncommitted Part 8 work, so their `release-info.json` says `"modified": true`. The RPM and Arch package were made from that archive, and the upgrade target `1.0.0-rc.2` is the same contents relabelled. Part 8 changed no application file. The `INFO Hardware decoding` line in each log is Reflux's own start-up probe: bundled samples decoded by the distribution's libmpv, in software.

| Archive or package | SHA-256 |
| --- | --- |
| `reflux-1.0.0-rc.1-linux-x64.tar.gz` | `4e1fc2284a8b5c4792dc92d19f8f64b24c27eb0659cd6152264ece7fd617ba5d` |
| `reflux-1.0.0-rc.1-linux-amd64.deb` | `e978a5e952d9811abbede2b16160b4dfb516139f6019ddbbbacd2f9d0fbb5853` |
| `reflux-1.0.0-rc.1-linux-x86_64.rpm` | `8edf149e0dcac6cd60e7e952fb64be9f98e2ff1d6202c61250daa79cc511d9e0` |
| `reflux-1.0.0-rc.1-linux-x86_64.pkg.tar.zst` | `9414bfb9a4e8835d3644ccf9f7b5ff9171705fed326ae7dbf01aabb889106632` |

These files are local builds and were not kept: the hashes identify what the logs describe, not anything published. The logs are as the scripts wrote them, with line endings and trailing spaces normalised.

The container images were the distributions' current tags on the day (`ubuntu:24.04`, `ubuntu:26.04`, `ubuntu:22.04`, `debian:13`, `debian:12`, `fedora:44`, `fedora:45`, `rockylinux/rockylinux:10`, `almalinux:10`, `archlinux:latest`, `cachyos/cachyos:latest`, `manjarolinux/base:latest`, `opensuse/tumbleweed:latest`). Each log's first line names the distribution's own `PRETTY_NAME`.
