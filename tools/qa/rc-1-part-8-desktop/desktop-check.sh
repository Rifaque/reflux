#!/usr/bin/env bash
# RC 1 Part 8 desktop checks, run as `tester` (passwordless sudo) inside a disposable VM made by create-vm.sh and
# prepared by prepare-guest.sh, with GNOME logged in on the VM's screen. One step per call, so that steps driven on the
# screen (signing in, playing) can come between them. Every line it prints is PASS, FAIL, INFO or SKIP.
#
#   bash desktop-check.sh <deb|rpm|arch> env
#   bash desktop-check.sh <family> install <package file>      (also upgrade and downgrade: install of another version)
#   bash desktop-check.sh <family> launch [label]              (from the menu entry, in the session; leaves it running)
#   bash desktop-check.sh <family> running [label]             (the window and the log of a running Reflux)
#   bash desktop-check.sh <family> stop                        (asks Reflux to end, as the session's logout would)
#   bash desktop-check.sh <family> keyring
#   bash desktop-check.sh <family> remove | purge | leftovers
set -uo pipefail
family=$1; step=$2; shift 2
here=$(cd "$(dirname "$0")" && pwd)
ses() { bash "$here/in-session.sh" "$@"; }
log=$HOME/.local/share/reflux/reflux.log
pass() { echo "PASS $*"; }
fail() { echo "FAIL $*"; }
info() { echo "INFO $*"; }
check() { local what=$1; shift; if "$@" >/dev/null 2>&1; then pass "$what"; else fail "$what"; fi; }
version() {
    case "$family" in
        deb) dpkg-query -W -f='${Version}' reflux 2>/dev/null ;;
        rpm) rpm -q --qf '%{VERSION}-%{RELEASE}' reflux 2>/dev/null | grep -v 'not installed' ;;  # rpm prints that on stdout
        arch) pacman -Q reflux 2>/dev/null | cut -d' ' -f2 ;;
    esac
}
reflux_pids() { pgrep -u "$(id -u)" -f '^/opt/reflux/(bin/Reflux|lib/runtime/bin/java)' ; }
window() {  # the X window (through XWayland) whose WM_CLASS is reflux's
    ses xwininfo -root -tree 2>/dev/null | awk '/^ +0x/ {print $1}' | while read -r id; do
        cls=$(ses xprop -id "$id" WM_CLASS 2>/dev/null)
        case "$cls" in *'"reflux"'*|*'"Reflux"'*) echo "$id $cls"; break ;; esac
    done
}

case "$step" in
env)
    info "distribution: $(. /etc/os-release; echo "$PRETTY_NAME")"
    info "kernel: $(uname -r)"
    info "desktop: $(gnome-shell --version 2>/dev/null), session $(ses printenv XDG_SESSION_TYPE)"
    info "renderer: $(ses sh -c 'command -v glxinfo >/dev/null && glxinfo -B 2>/dev/null | grep -E "OpenGL renderer|OpenGL version" | tr "\n" ";"' || true)"
    info "sound sinks: $(ses wpctl status 2>/dev/null | sed -n '/Sinks:/,/Sources:/p' | grep -E '[0-9]+\.' | sed 's/^[^0-9*]*//' | tr '\n' ';')"
    info "Secret Service owner: $(ses busctl --user status org.freedesktop.secrets 2>/dev/null | grep -E '^Comm=' || echo none)"
    command -v getenforce >/dev/null && info "SELinux: $(getenforce)"
    ;;
install)
    pkg=$1; before=$(version)
    case "$family" in
        deb) sudo DEBIAN_FRONTEND=noninteractive apt-get -qq install -y --allow-downgrades "$pkg" >/dev/null 2>&1 ;;
        rpm) # GNOME Software's background transaction can hold dnf's lock for a while after login: retry, and say so.
             verb=install
             if [ -n "$before" ] && [ "$(rpm -qp --qf '%{VERSION}-%{RELEASE}' "$pkg")" \< "$before" ]; then verb=downgrade; fi
             for try in 1 2 3 4 5 6; do
                 out=$(sudo dnf -q -y "$verb" "$pkg" 2>&1) && break
                 echo "INFO dnf $verb failed (try $try): $(printf '%s\n' "$out" | tail -n 1)"; sleep 20
             done ;;
        arch) sudo pacman -U --noconfirm "$pkg" >/dev/null 2>&1 ;;
    esac
    after=$(version)
    if [ -n "$after" ] && [ "$after" != "$before" ]; then pass "installed $(basename "$pkg"): ${before:-nothing} -> $after"; else fail "install of $(basename "$pkg") (${before:-nothing} -> ${after:-nothing})"; fi
    case "$family" in
        deb) check "dpkg --verify" sudo dpkg --verify reflux ;;
        rpm) check "rpm -V" rpm -V reflux ;;
        arch) check "pacman -Qkk" pacman -Qkk reflux ;;
    esac
    check "libmpv.so.2 present (from the distribution, by the package's dependency)" sh -c 'PATH=$PATH:/usr/sbin:/sbin ldconfig -p | grep -q "libmpv.so.2 "'
    if command -v secret-tool >/dev/null; then pass "secret-tool installed ($(command -v secret-tool))"; else info "secret-tool not installed"; fi
    check "menu entry valid" desktop-file-validate /usr/share/applications/reflux.desktop
    check "GIO sees the menu entry" ses gio info /usr/share/applications/reflux.desktop
    ;;
launch|running)
    label=${1:-}
    if [ "$step" = launch ]; then
        rm -f "$log"
        ses gtk-launch reflux >/dev/null 2>&1 &
        for _ in $(seq 1 90); do grep -q 'Hardware decoding (' "$log" 2>/dev/null && break; sleep 1; done
        sleep 3
    fi
    check "Reflux is running $label" sh -c "pgrep -u $(id -u) -f '^/opt/reflux/' >/dev/null"
    check "started (its log) $label" grep -q ' started' "$log"
    w=$(window)
    if [ -n "$w" ]; then pass "a window of class reflux on the desktop (XWayland) $label: $w"; else fail "no window of class reflux $label"; fi
    if [ -e "$HOME/.local/share/applications/reflux.desktop" ]; then fail "a per-user menu entry was written"; else pass "no per-user menu entry (installed by a package)"; fi
    grep -E ' started$|Hardware decoding \(|Display for playback|Sign-ins cannot|Secret Service|renderer|linux-mpv-gl' "$log" 2>/dev/null | sed -E 's/^[0-9TZ:.-]+ +/INFO log: /' | cut -c1-400
    ;;
stop)
    for p in $(reflux_pids); do kill -TERM "$p" 2>/dev/null; done
    for _ in $(seq 1 30); do reflux_pids >/dev/null || break; sleep 1; done
    if reflux_pids >/dev/null; then fail "Reflux still running 30 s after SIGTERM"; else pass "Reflux ended"; fi
    ;;
keyring)
    info "keyrings: $(ls "$HOME/.local/share/keyrings" 2>/dev/null | tr '\n' ' ')"
    n=$(ses secret-tool search --all application reflux 2>/dev/null | grep -c '^\[/' || true)
    info "Reflux items in the Secret Service (service=reflux): $n"
    ses secret-tool search --all application reflux 2>/dev/null | grep -E '^(label|attribute\.)' | grep -v -i -E 'secret|token|password' | sed 's/^/INFO   /'
    ;;
remove|purge)
    case "$family:$step" in
        deb:remove) sudo apt-get -qq remove -y reflux >/dev/null 2>&1 ;;
        deb:purge) sudo apt-get -qq purge -y reflux >/dev/null 2>&1 ;;
        rpm:*) sudo dnf -q -y remove reflux >/dev/null 2>&1 ;;
        arch:*) sudo pacman -Rns --noconfirm reflux >/dev/null 2>&1 ;;
    esac
    if [ "$family" = deb ]; then gone=$(dpkg-query -W -f='${db:Status-Abbrev}' reflux 2>/dev/null | grep -c '^ii'); else gone=$([ -n "$(version)" ] && echo 1 || echo 0); fi
    if [ "$gone" = 0 ]; then pass "$step"; else fail "$step"; fi
    check "no /opt/reflux" test ! -e /opt/reflux
    check "no menu entry" test ! -e /usr/share/applications/reflux.desktop
    check "the user's data is still there" test -d "$HOME/.local/share/reflux"
    ;;
leftovers)
    # The QA setup itself is named after Reflux: the VM's cloud-init instance and prepare-guest.sh's dconf file.
    left=$(sudo find / -xdev \( -path /proc -o -path /sys -o -path /home -o -path /var/cache -o -path /var/log -o -path /var/lib/dpkg -o -path /var/lib/apt -o -path /var/lib/rpm -o -path /var/lib/dnf -o -path /var/lib/pacman -o -path /usr/share/doc -o -path /var/lib/cloud \) -prune -o -iname '*reflux*' -print 2>/dev/null | grep -v -e '/tmp/' -e '/etc/dconf/db/local.d/00-reflux-qa' -e '/etc/dconf/db/local$' | head)
    if [ -z "$left" ]; then pass "nothing named reflux left outside home, caches and package databases"; else fail "left: $left"; fi
    ;;
selinux)
    if command -v ausearch >/dev/null; then
        n=$(sudo ausearch --input-logs -m AVC,USER_AVC -ts today 2>/dev/null | grep -c -i -E 'reflux|java|/opt/reflux' || true)
        if [ "$n" = 0 ]; then pass "no SELinux denial naming Reflux or its runtime today ($(getenforce))"; else fail "$n SELinux denial lines naming Reflux"; sudo ausearch --input-logs -m AVC -ts today 2>/dev/null | grep -i -E 'reflux|java' | head -5; fi
    else echo "SKIP SELinux: no ausearch"; fi
    ;;
*) echo "unknown step $step" >&2; exit 2 ;;
esac
