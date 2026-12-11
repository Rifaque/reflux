#!/usr/bin/env bash
# Builds Reflux's RPM and Arch packages from a Linux archive and runs every package's lifecycle in disposable containers
# (docs/release/LINUX-PACKAGES.md, "Qualification"). Needs Docker; nothing is installed on the host.
#
#   tools/packaging/linux/qualify.sh DIR [MATRIX]
#
# DIR holds reflux-<version>-linux-x64.tar.gz and reflux-<version>-linux-amd64.deb (a release build's, or
# tools/ci/linux-check.sh package's). Packages and one log per container are written to DIR/qualify/.
# MATRIX names the containers to run (default: all); see the table below. Rows named portable-* test the archive itself
# (tools/packaging/linux/portable.sh); the others, a package's whole life (lifecycle.sh).
#
# The upgrade step needs a higher version of each package. It is made here from the same contents under the next
# pre-release number (1.0.0-rc.1 -> 1.0.0-rc.2): what is exercised is the package manager's upgrade path (files replaced,
# scripts run, the menu entry kept), not a change of Reflux itself.
set -euo pipefail

dir=$(CDPATH='' cd -- "$1" && pwd -P)
only=${2:-}
src=$(CDPATH='' cd -- "$(dirname -- "$0")/../../.." && pwd -P)
archive=$(ls "$dir"/reflux-*-linux-x64.tar.gz | head -n 1)
deb=$(ls "$dir"/reflux-*-linux-amd64.deb 2>/dev/null | head -n 1 || true)
version=$(basename "$archive" | sed -n 's/^reflux-\(.*\)-linux-x64\.tar\.gz$/\1/p')
# The last number raised: 1.0.0-rc.1 -> 1.0.0-rc.2, 1.0.0 -> 1.0.1.
next="${version%.*}.$(( ${version##*.} + 1 ))"
out="$dir/qualify"
mkdir -p "$out"
# Docker Desktop on Windows takes Windows paths for volumes; elsewhere they are used as they are.
host() { if command -v cygpath >/dev/null; then cygpath -w "$1"; else printf '%s' "$1"; fi; }
run() { MSYS_NO_PATHCONV=1 docker run --rm -v "$(host "$src"):/src:ro" "$@"; }

echo "version $version, upgrade target $next"
if [ ! -f "$out/reflux-$next-linux-x64.tar.gz" ]; then
    cp "$archive" "$out/"
    # The same archive under the next version's name and folder.
    run -v "$(host "$out"):/w" ubuntu:24.04 sh -c "
        set -e; cd /tmp; tar -xzf /w/reflux-$version-linux-x64.tar.gz
        mv reflux-$version-linux-x64 reflux-$next-linux-x64
        tar --sort=name --mtime=1980-01-01 --owner=0 --group=0 --numeric-owner -czf /w/reflux-$next-linux-x64.tar.gz reflux-$next-linux-x64"
fi
if [ -n "$deb" ] && [ ! -f "$out/reflux-$next-linux-amd64.deb" ]; then
    cp "$deb" "$out/"
    # The Ubuntu package with only its version raised.
    run -v "$(host "$out"):/w" ubuntu:24.04 sh -c "
        set -e; cd /tmp; dpkg-deb -R /w/$(basename "$deb") d
        sed -i 's/^Version: .*/Version: ${next/-/\~}/' d/DEBIAN/control
        dpkg-deb --root-owner-group -Zxz -b d /w/reflux-$next-linux-amd64.deb >/dev/null"
fi
for v in "$version" "$next"; do
    [ -f "$out/reflux-$v-linux-x86_64.rpm" ] || run -v "$(host "$out"):/out" fedora:45 bash /src/tools/packaging/linux/build-rpm.sh "/out/reflux-$v-linux-x64.tar.gz" /out > "$out/build-rpm-$v.log" 2>&1
    [ -f "$out/reflux-$v-linux-x86_64.pkg.tar.zst" ] || run -v "$(host "$out"):/out" archlinux:latest bash /src/tools/packaging/linux/build-arch.sh "/out/reflux-$v-linux-x64.tar.gz" /out > "$out/build-arch-$v.log" 2>&1
done

# label           image                         family  package suffix
matrix="
ubuntu-24.04      ubuntu:24.04                   deb     linux-amd64.deb
ubuntu-26.04      ubuntu:26.04                   deb     linux-amd64.deb
debian-13         debian:13                      deb     linux-amd64.deb
debian-12         debian:12                      deb     linux-amd64.deb
fedora-44         fedora:44                      rpm     linux-x86_64.rpm
fedora-45         fedora:45                      rpm     linux-x86_64.rpm
rocky-10          rockylinux/rockylinux:10       el      linux-x86_64.rpm
almalinux-10      almalinux:10                   el      linux-x86_64.rpm
arch              archlinux:latest               arch    linux-x86_64.pkg.tar.zst
cachyos           cachyos/cachyos:latest         arch    linux-x86_64.pkg.tar.zst
manjaro           manjarolinux/base:latest       arch    linux-x86_64.pkg.tar.zst
portable-ubuntu-22.04 ubuntu:22.04               deb     linux-x64.tar.gz
portable-ubuntu-26.04 ubuntu:26.04               deb     linux-x64.tar.gz
portable-debian-12 debian:12                     deb     linux-x64.tar.gz
portable-fedora-45 fedora:45                     rpm     linux-x64.tar.gz
portable-arch     archlinux:latest               arch    linux-x64.tar.gz
portable-opensuse-tumbleweed opensuse/tumbleweed:latest suse linux-x64.tar.gz
"
status=0
while read -r label image family suffix; do
    [ -n "$label" ] || continue
    if [ -n "$only" ] && ! printf ' %s ' "$only" | grep -q " $label "; then continue; fi
    if [ "$family" = deb ] && [ -z "$deb" ]; then echo "--- $label: no .deb in $dir, skipped"; continue; fi
    echo "--- $label ($image)"
    # A package cache per container kept between runs, which only saves downloads: what is installed is still decided by the
    # distribution's repositories at run time (QUALIFY_NO_CACHE=1 to run without it).
    case "$family" in deb) cache=/var/cache/apt/archives ;; rpm|el) cache=/var/cache/libdnf5 ;; arch) cache=/var/cache/pacman/pkg ;; suse) cache=/var/cache/zypp ;; esac
    cached=(); [ -n "${QUALIFY_NO_CACHE:-}" ] || cached=(-v "reflux-qualify-$label:$cache")
    case "$label" in
        # The archive: extracted and run as its instructions say, with only the distribution's libmpv (portable.sh).
        portable-*) test=(bash /src/tools/packaging/linux/portable.sh "$family" "/pkgs/reflux-$version-$suffix") ;;
        *) test=(bash /src/tools/packaging/linux/lifecycle.sh "$family" "/pkgs/reflux-$version-$suffix" "/pkgs/reflux-$next-$suffix") ;;
    esac
    if run "${cached[@]}" -v "$(host "$out"):/pkgs:ro" "$image" "${test[@]}" > "$out/lifecycle-$label.log" 2>&1; then
        echo "    all steps passed"
    else
        status=1
        grep '^FAIL' "$out/lifecycle-$label.log" | sed 's/^/    /' || echo "    did not finish: see $out/lifecycle-$label.log"
    fi
done <<< "$matrix"
exit $status
