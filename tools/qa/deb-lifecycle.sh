#!/usr/bin/env bash
# The Ubuntu package's lifecycle, run by a person with sudo in a disposable Ubuntu 26.04 machine (the QA VM or a clone):
#   tools/qa/deb-lifecycle.sh <previous.deb> <candidate.deb>
# It installs the previous package (if given and different), upgrades to the candidate, then removes, purges and
# reinstalls it, checking after each step what docs/release/RELEASE.md ("The Ubuntu package") says should be there. It
# writes a log next to the packages and ends with a PASS or FAIL line per check. Needs `sudo` (it asks; nothing is
# stored) and `sha256sum`, `dpkg`, `apt-get`. It never touches ~/.local/share/reflux: a marker file placed there is
# checked to survive every step. With DISPLAY set it also starts Reflux for 15 s after each install and checks for a
# window of class "reflux" (needs `wmctrl`).
set -u
prev="${1:-}"; cand="${2:-}"
[ -n "$prev" ] && [ -n "$cand" ] || { echo "usage: $0 <previous.deb> <candidate.deb>" >&2; exit 2; }
log="$(dirname "$cand")/deb-lifecycle-$(date -u +%Y%m%dT%H%M%SZ).log"
exec > >(tee "$log") 2>&1
fail=0
check() { if eval "$2" >/dev/null 2>&1; then echo "PASS  $1"; else echo "FAIL  $1  [$2]"; fail=1; fi; }
state() { echo "--- dpkg state: $(dpkg-query -W -f='${Package} ${Version} ${db:Status-Abbrev}' reflux 2>&1)"; }
files_present() { check "/opt/reflux/bin/Reflux is executable" "test -x /opt/reflux/bin/Reflux"
  check "menu entry installed" "test -f /usr/share/applications/reflux.desktop"
  check "menu entry names the window class" "grep -q '^StartupWMClass=reflux' /usr/share/applications/reflux.desktop"
  for s in 48 64 128 256 512; do check "icon ${s}x${s}" "test -f /usr/share/icons/hicolor/${s}x${s}/apps/reflux.png"; done; }
files_absent() { check "no /opt/reflux/bin/Reflux" "! test -e /opt/reflux/bin/Reflux"
  check "menu entry removed" "! test -e /usr/share/applications/reflux.desktop"
  check "icons removed" "! ls /usr/share/icons/hicolor/*/apps/reflux.png"; }
home_kept() { check "user data marker kept ($1)" "test -f \"\$HOME/.local/share/reflux/.lifecycle-marker\""; }
launch() { if [ -n "${DISPLAY:-}" ] && command -v wmctrl >/dev/null; then
    /opt/reflux/bin/Reflux >/dev/null 2>&1 & pid=$!; sleep 15
    check "a window of class reflux appears ($1)" "wmctrl -lx | grep -qi 'reflux'"
    kill "$pid" 2>/dev/null; sleep 3; check "Reflux ended after being closed ($1)" "! pgrep -f '/opt/reflux/lib/app/' >/dev/null"
  else echo "SKIP  launch ($1): no DISPLAY or no wmctrl"; fi; }

echo "== $(date -u +%FT%TZ) $(. /etc/os-release; echo "$PRETTY_NAME") kernel $(uname -r)"
sha256sum "$prev" "$cand"
for f in "$prev" "$cand"; do echo "--- $f"; dpkg-deb -f "$f" Package Version Architecture Depends; done
mkdir -p "$HOME/.local/share/reflux"; echo marker > "$HOME/.local/share/reflux/.lifecycle-marker"
echo "== 0. original state"; state
echo "== 1. install the previous package (or the candidate if they are the same file)"
sudo apt-get install -y "$prev" || fail=1; state; files_present; home_kept install; launch previous
echo "== 2. upgrade to the candidate"
sudo apt-get install -y "$cand" || fail=1; state
check "installed version is the candidate's" "[ \"\$(dpkg-query -W -f='\${Version}' reflux)\" = \"\$(dpkg-deb -f '$cand' Version)\" ]"
files_present; home_kept upgrade; launch upgraded
echo "== 3. remove"
sudo apt-get remove -y reflux || fail=1; state; files_absent; home_kept remove
check "package is in state rc (config-files)" "dpkg-query -W -f='\${db:Status-Abbrev}' reflux | grep -q '^rc'"
echo "== 4. purge"
sudo apt-get purge -y reflux || fail=1; state; files_absent; home_kept purge
check "package is no longer known to dpkg" "! dpkg-query -W reflux"
check "/opt/reflux is gone" "! test -e /opt/reflux"
echo "== 5. reinstall the candidate"
sudo apt-get install -y "$cand" || fail=1; state; files_present; home_kept reinstall; launch reinstalled
echo "== 6. package-owned files and verification"
check "dpkg --verify reflux is clean" "[ -z \"\$(dpkg --verify reflux 2>&1)\" ]"
check "every file under /opt/reflux is owned by reflux" "! find /opt/reflux -type f | head -200 | while read -r f; do dpkg -S \"\$f\" >/dev/null 2>&1 || echo \"\$f\"; done | grep ."
echo "== log: $log"; echo "== result: $([ $fail = 0 ] && echo PASS || echo FAIL)"
exit $fail
