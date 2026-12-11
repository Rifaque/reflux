#!/usr/bin/env bash
# The portable archive in a disposable container (docs/release/LINUX-PACKAGES.md, "Qualification"):
#
#   docker run --rm -v "$PWD:/src:ro" -v "$DIR:/pkgs:ro" <image> \
#       bash /src/tools/packaging/linux/portable.sh <deb|rpm|el|arch|suse> /pkgs/reflux-<version>-linux-x64.tar.gz
#
# As the archive's own instructions say (RELEASE.md, "Desktop artifacts"): only the distribution's libmpv is installed,
# by the name Reflux gives for that family; the archive is extracted by an ordinary user in their home and started on a
# virtual display (Xvfb); Reflux's log must show it started and probed libmpv, and the per-user menu entry the archive's
# Reflux writes must name the extracted launcher. Then bin/install-desktop-entry --remove and deleting the folder must
# leave nothing of Reflux but the user's own data. Prints PASS/FAIL per step; exits non-zero on any FAIL.
set -uo pipefail

family=$1
archive=$2
failures=0
xrun='xvfb-run -a -s "-screen 0 1280x800x24"'
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1: $2"; failures=$((failures + 1)); }
check() { local name=$1; shift; if "$@" >/tmp/check.out 2>&1; then pass "$name"; else fail "$name" "$(tail -n 5 /tmp/check.out | tr '\n' ' ')"; fi; }

case "$family" in
    deb)
        export DEBIAN_FRONTEND=noninteractive
        prepare() { apt-get -qq update && apt-get -qq install -y xvfb xauth >/dev/null; }
        # libmpv2 where it exists (Ubuntu 23.04 and later, Debian 12 and later), libmpv1 before (LinuxPlaybackSetup).
        libmpv() { apt-get -qq install -y libmpv2 >/dev/null 2>&1 || apt-get -qq install -y libmpv1 >/dev/null; }
        desktop() { apt-get -qq install -y libx11-6 libxext6 libxi6 libxrender1 libxtst6 fontconfig fonts-dejavu-core >/dev/null; }
        ;;
    rpm)
        prepare() { dnf -q -y install xorg-x11-server-Xvfb xorg-x11-xauth util-linux procps-ng tar gzip >/dev/null; }
        libmpv() { dnf -q -y install mpv-libs >/dev/null; }
        desktop() { dnf -q -y install libX11 libXext libXi libXrender libXtst fontconfig dejavu-sans-fonts >/dev/null; }
        ;;
    el)
        prepare() {
            dnf -q -y install epel-release dnf-plugins-core >/dev/null && dnf -q -y config-manager --set-enabled crb >/dev/null &&
            dnf -q -y install xwayland-run util-linux procps-ng tar gzip >/dev/null
        }
        libmpv() { dnf -q -y install mpv-libs >/dev/null; }
        desktop() { dnf -q -y install libX11 libXext libXi libXrender libXtst fontconfig dejavu-sans-fonts >/dev/null; }
        xrun='xwfb-run --'
        ;;
    arch)
        prepare() { pacman -Syu --noconfirm --needed xorg-server-xvfb xorg-xauth >/dev/null; }
        libmpv() { pacman -S --noconfirm --needed mpv >/dev/null; }
        desktop() { pacman -S --noconfirm --needed libx11 libxext libxi libxrender libxtst fontconfig ttf-dejavu >/dev/null; }
        ;;
    suse)
        prepare() { zypper -q -n install xvfb-run tar gzip >/dev/null; }
        libmpv() { zypper -q -n install libmpv2 >/dev/null; }
        desktop() { zypper -q -n install libX11-6 libXext6 libXi6 libXrender1 libXtst6 fontconfig dejavu-fonts >/dev/null; }
        ;;
    *) echo "unknown family $family" >&2; exit 2 ;;
esac

echo "== $(. /etc/os-release; echo "$PRETTY_NAME") ($family), $(basename "$archive")"
check "prepare (Xvfb)" prepare
check "the distribution's libmpv, by the name Reflux gives" libmpv
# A container is not a desktop: what every desktop session already has (the X11 client libraries the runtime links, and a
# font), installed and recorded as a separate step, so that its absence in a bare container is not mistaken for Reflux's.
check "what a desktop session already has (X11 client libraries, a font)" desktop
useradd -m tester 2>/dev/null || true
folder=$(basename "$archive" .tar.gz)

check "extract as an ordinary user" runuser -u tester -- tar -xzf "$archive" -C /home/tester
check "the launcher is executable" test -x "/home/tester/$folder/bin/Reflux"

launch() {
    local log=/home/tester/.local/share/reflux/reflux.log
    runuser -u tester -- sh -c "cd ~ && timeout 60 $xrun '/home/tester/$folder/bin/Reflux' >/tmp/reflux.out 2>&1" &
    local waited=0
    while [ $waited -lt 55 ]; do
        sleep 1; waited=$((waited + 1))
        if [ -f "$log" ] && grep -q 'Hardware decoding (' "$log"; then break; fi
    done
    pkill -f "/home/tester/$folder/lib/runtime" 2>/dev/null; pkill -f 'bin/Reflux' 2>/dev/null; wait 2>/dev/null
    echo "     log after ${waited}s:"; sed 's/^/       /' "$log" 2>/dev/null | head -n 12
    grep -q ' started' "$log" && grep -q 'Hardware decoding (' "$log"
}
check "launch: started, libmpv loaded and probed" launch
grep -o 'Hardware decoding (.*' /home/tester/.local/share/reflux/reflux.log 2>/dev/null | head -n 1 | sed 's/^/INFO /'
check "the archive's Reflux wrote its per-user menu entry, naming the extracted launcher" \
    grep -q "^Exec=\"/home/tester/$folder/bin/Reflux\"" /home/tester/.local/share/applications/reflux.desktop
check "bin/install-desktop-entry --remove takes it away" sh -c "runuser -u tester -- '/home/tester/$folder/bin/install-desktop-entry' --remove >/dev/null && ! test -e /home/tester/.local/share/applications/reflux.desktop"
rm -rf "/home/tester/$folder"
leftovers() {
    local left
    left=$(find / -xdev \( -path /proc -o -path /sys -o -path /src -o -path /pkgs -o -path /tmp -o -path /var/cache -o -path /var/log -o -path /home/tester/.local/share/reflux \) -prune -o -iname '*reflux*' -print 2>/dev/null)
    [ -z "$left" ] || { echo "$left"; return 1; }
}
check "after deleting the folder: nothing of Reflux left but the user's data" leftovers
check "the user's data is still there" test -d /home/tester/.local/share/reflux

echo "== $failures failure(s)"
[ "$failures" = 0 ]
