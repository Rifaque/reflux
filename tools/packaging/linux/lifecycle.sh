#!/usr/bin/env bash
# A Reflux package's whole life in a disposable container, as root inside it and nothing on the host
# (docs/release/LINUX-PACKAGES.md, "Qualification"):
#
#   docker run --rm -v "$PWD:/src:ro" -v "$PKGS:/pkgs:ro" <image> \
#       bash /src/tools/packaging/linux/lifecycle.sh <deb|rpm|el|arch> /pkgs/<package> /pkgs/<next package>
#
# <next package> is the same contents under a higher version (tools/packaging/linux/qualify.sh makes it), so the upgrade
# path is exercised. Every step prints "PASS <step>" or "FAIL <step>: why"; the script exits non-zero on any FAIL.
#
# Steps: install (dependencies from the distribution's own repositories only, EPEL on EL), package integrity, files and
# desktop integration, the menu entry validated, every bundled library's dependencies found, libmpv.so.2 present, a launch
# as an ordinary user on a virtual display (Xvfb) with Reflux's own log read back (started, libmpv probed, no menu entry of
# its own written), upgrade, downgrade, reinstall, removal (the user's data stays), purge where the format has one, a reinstall after
# removal, and, last, that nothing of Reflux is left on the system.
set -uo pipefail

family=$1
pkg=$2
next=${3:-}
failures=0
# A virtual X display for the launch: Xvfb, or on EL 10, which ships no Xorg server, a headless Xwayland (xwayland-run).
xrun='xvfb-run -a -s "-screen 0 1280x800x24"'
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1: $2"; failures=$((failures + 1)); }
check() { local name=$1; shift; if "$@" >/tmp/check.out 2>&1; then pass "$name"; else fail "$name" "$(tail -n 5 /tmp/check.out | tr '\n' ' ')"; fi; }

# ---- the distribution's own tools -------------------------------------------------------------------------------------
case "$family" in
    deb)
        export DEBIAN_FRONTEND=noninteractive
        prepare() { apt-get -qq update && apt-get -qq install -y xvfb xauth desktop-file-utils >/dev/null; }
        install_pkg() { apt-get -qq install -y "$1" >/dev/null; }
        reinstall_pkg() { apt-get -qq install -y --reinstall "$1" >/dev/null; }
        downgrade_pkg() { apt-get -qq install -y --allow-downgrades "$1" >/dev/null; }
        remove_pkg() { apt-get -qq remove -y reflux >/dev/null; }
        purge_pkg() { apt-get -qq purge -y reflux >/dev/null; }
        installed_version() { dpkg-query -W -f '${Version}' reflux 2>/dev/null; }
        is_installed() { dpkg-query -W -f '${Status}' reflux 2>/dev/null | grep -q 'install ok installed'; }
        verify_pkg() { out=$(dpkg --verify reflux); [ -z "$out" ] || { echo "$out"; return 1; }; }
        owned_files() { dpkg -L reflux; }
        ;;
    rpm|el)
        prepare() {
            if [ "$family" = el ]; then
                # EPEL 10 carries mpv; some of its packages need CodeReady Builder (CRB), as EPEL's own instructions say.
                dnf -q -y install epel-release dnf-plugins-core >/dev/null || return 1
                dnf -q -y config-manager --set-enabled crb >/dev/null || return 1
                dnf -q -y install xwayland-run util-linux procps-ng desktop-file-utils >/dev/null
                return
            fi
            dnf -q -y install xorg-x11-server-Xvfb xorg-x11-xauth util-linux procps-ng desktop-file-utils >/dev/null
        }
        install_pkg() { dnf -q -y install "$1" >/dev/null; }
        reinstall_pkg() { dnf -q -y reinstall "$1" >/dev/null; }
        downgrade_pkg() { dnf -q -y downgrade "$1" >/dev/null; }
        remove_pkg() { dnf -q -y remove reflux >/dev/null; }
        purge_pkg() { return 0; }
        installed_version() { rpm -q --qf '%{VERSION}-%{RELEASE}' reflux 2>/dev/null; }
        is_installed() { rpm -q reflux >/dev/null 2>&1; }
        verify_pkg() { rpm -V reflux; }
        owned_files() { rpm -ql reflux; }
        ;;
    arch)
        prepare() { pacman -Syu --noconfirm --needed xorg-server-xvfb xorg-xauth desktop-file-utils >/dev/null; }
        install_pkg() { pacman -U --noconfirm "$1" >/dev/null; }
        reinstall_pkg() { pacman -U --noconfirm "$1" >/dev/null; }
        downgrade_pkg() { pacman -U --noconfirm "$1" >/dev/null; }
        remove_pkg() { pacman -Rns --noconfirm reflux >/dev/null; }
        purge_pkg() { return 0; }
        installed_version() { pacman -Q reflux 2>/dev/null | cut -d' ' -f2; }
        is_installed() { pacman -Q reflux >/dev/null 2>&1; }
        verify_pkg() { pacman -Qkk reflux >/dev/null; }
        owned_files() { pacman -Qlq reflux; }
        ;;
    *) echo "unknown family $family" >&2; exit 2 ;;
esac
[ "$family" = el ] && xrun='xwfb-run --'

echo "== $(. /etc/os-release; echo "$PRETTY_NAME") ($family), $(basename "$pkg")"
check "prepare (Xvfb, desktop-file-utils)" prepare
useradd -m tester 2>/dev/null || true

# ---- install -----------------------------------------------------------------------------------------------------------
check "install with dependencies from the distribution's repositories" install_pkg "$pkg"
is_installed || { echo "FAIL install: not installed, nothing more to check"; exit 1; }
echo "     installed version: $(installed_version)"
check "package integrity (the package manager's own verification)" verify_pkg

files_and_desktop() {
    test -x /opt/reflux/bin/Reflux &&
    test -f /opt/reflux/lib/installed-by-package &&
    test -f /usr/share/applications/reflux.desktop &&
    grep -q '^Exec=/opt/reflux/bin/Reflux$' /usr/share/applications/reflux.desktop &&
    grep -q '^StartupWMClass=reflux$' /usr/share/applications/reflux.desktop &&
    ls /usr/share/icons/hicolor/*/apps/reflux.png >/dev/null
}
check "files: launcher, installed-by-package mark, menu entry, icon" files_and_desktop
check "menu entry valid (desktop-file-validate)" desktop-file-validate /usr/share/applications/reflux.desktop

bundled_libraries_resolve() {
    local missing
    missing=$(find /opt/reflux -name '*.so*' -type f -exec ldd {} \; 2>/dev/null | grep 'not found' | grep -v 'libjvm.so\|libjava.so\|libjli.so\|libawt.so\|libnet.so\|libnio.so\|libverify.so' | sort -u)
    [ -z "$missing" ] || { echo "$missing"; return 1; }
}
# The runtime's own libraries find each other through their RUNPATH at run time (ldd from outside may not); any other
# library a bundled one needs must come from the system.
check "every bundled library's system dependencies present (ldd)" bundled_libraries_resolve
check "libmpv.so.2 installed by the package's dependencies" sh -c 'ldconfig -p | grep -q "libmpv.so.2 "'

# ---- launch, as an ordinary user, on a virtual display ------------------------------------------------------------------
launch() {
    local log=/home/tester/.local/share/reflux/reflux.log
    rm -f "$log"
    runuser -u tester -- sh -c "cd ~ && timeout 60 $xrun /opt/reflux/bin/Reflux >/tmp/reflux.out 2>&1" &
    local waited=0
    while [ $waited -lt 55 ]; do
        sleep 1; waited=$((waited + 1))
        if [ -f "$log" ] && grep -q 'Hardware decoding (' "$log"; then break; fi
    done
    pkill -f /opt/reflux/lib/runtime 2>/dev/null; pkill -f 'Reflux' 2>/dev/null; wait 2>/dev/null
    echo "     log after ${waited}s:"; sed 's/^/       /' "$log" 2>/dev/null | head -n 12
    grep -q ' started' "$log" &&
    grep -q 'Hardware decoding (' "$log" &&
    ! test -e /home/tester/.local/share/applications/reflux.desktop
}
check "launch: started, libmpv loaded and probed, no menu entry of its own" launch
# Reflux's own probe, through the distribution's libmpv, names the software decoders its FFmpeg has: the codec record.
grep -o 'Hardware decoding (.*' /home/tester/.local/share/reflux/reflux.log 2>/dev/null | head -n 1 | sed 's/^/INFO /'
# Credentials: whether the package's weak dependency brought secret-tool, and what Reflux said about the keyring (a
# container runs no Secret Service, so "no Secret Service answers" is the expected message where secret-tool is present).
echo "INFO secret-tool: $(command -v secret-tool || echo 'not installed')"
grep -m1 -o 'Sign-ins cannot be kept securely: [^(;]*' /home/tester/.local/share/reflux/reflux.log 2>/dev/null | sed 's/^/INFO /'
echo marker > /home/tester/.local/share/reflux/user-data-check

# ---- upgrade, reinstall -------------------------------------------------------------------------------------------------
if [ -n "$next" ]; then
    before=$(installed_version)
    check "upgrade to a higher version" install_pkg "$next"
    after=$(installed_version)
    if [ "$after" != "$before" ]; then pass "upgrade changed the installed version ($before -> $after)"; else fail "upgrade" "version still $before"; fi
    check "after upgrade: files and menu entry" files_and_desktop
    check "after upgrade: integrity" verify_pkg
    check "after upgrade: launch" launch
    check "downgrade to the earlier version" downgrade_pkg "$pkg"
    if [ "$(installed_version)" = "$before" ]; then pass "downgrade restored $before"; else fail "downgrade" "version is $(installed_version)"; fi
    check "after downgrade: files and menu entry" files_and_desktop
fi
check "reinstall the same version" reinstall_pkg "$pkg"
check "after reinstall: files and menu entry" files_and_desktop

# ---- removal, purge, reinstall, clean state -----------------------------------------------------------------------------
owned=$(owned_files | grep -v '^/opt/reflux' | grep -v '/$' | grep -vx '/\.' | sort -u)
check "remove" remove_pkg
gone() {
    ! is_installed && ! test -e /opt/reflux && ! test -e /usr/share/applications/reflux.desktop &&
    ! ls /usr/share/icons/hicolor/*/apps/reflux.png >/dev/null 2>&1
}
check "after removal: no package, /opt/reflux, menu entry or icon" gone
check "after removal: the user's data is left" test -f /home/tester/.local/share/reflux/user-data-check
check "purge" purge_pkg
check "reinstall after removal" install_pkg "$pkg"
check "after reinstall: files and menu entry" files_and_desktop
check "final removal" remove_pkg
check "final purge" purge_pkg
leftovers() {
    local left
    left=$(find / -xdev \( -path /proc -o -path /sys -o -path /home -o -path /src -o -path /pkgs -o -path /tmp -o -path /var/cache -o -path /var/log -o -path /var/lib/dpkg -o -path /var/lib/apt -o -path /var/lib/rpm -o -path /var/lib/dnf -o -path /var/lib/pacman -o -path /usr/lib/sysimage \) -prune -o -iname '*reflux*' -print 2>/dev/null)
    [ -z "$left" ] || { echo "$left"; return 1; }
}
check "clean system: nothing named reflux left outside home, caches and package databases" leftovers
for f in $owned; do [ -e "$f" ] && fail "clean system" "$f is still there"; done

echo "== $failures failure(s)"
[ "$failures" = 0 ]
