#!/usr/bin/env bash
# Reflux Setup as built, from its first start to its removal, in a home folder of its own (docs/release/LINUX-SETUP.md, "Qualification"):
#
#   tools/packaging/linux/setup.sh OUT/reflux-<version>-linux-x64-setup.AppImage
#
# Nothing in the person's own home is read or written: the home and the XDG folders are the check's, and it stops at once if Setup names another.
# (Java takes the home from the account, not from HOME: it is told, too.) Needs xvfb-run for the two starts with a window
# (left out and said so without it). Works without FUSE: the file is then unpacked by its own runtime. Run as an ordinary user.
set -uo pipefail

file=$(readlink -f -- "$1")
version=$(basename "$file" | sed -n 's/^reflux-\(.*\)-linux-x64-setup\.AppImage$/\1/p')
[ -n "$version" ] || { echo "not Reflux Setup: $file" >&2; exit 2; }
[ "$(id -u)" != 0 ] || { echo "run it as an ordinary user" >&2; exit 2; }
work=$(mktemp -d)
trap 'chmod -R u+w "$work" 2>/dev/null; rm -rf -- "$work"' EXIT
export HOME="$work/home" XDG_DATA_HOME="$work/home/.local/share" XDG_CONFIG_HOME="$work/home/.config" XDG_CACHE_HOME="$work/home/.cache"
export JAVA_TOOL_OPTIONS="-Duser.home=$HOME"
mkdir -p "$HOME/Desktop" "$XDG_DATA_HOME/reflux/downloads"
failures=0
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1"; failures=$((failures + 1)); }
check() { local what=$1; shift; if "$@" >"$work/said" 2>&1; then pass "$what"; else fail "$what"; tail -n 12 "$work/said" | sed 's/^/     /'; fi; }
refuses() { local what=$1 words=$2; shift 2; "$@" >"$work/said" 2>&1; local code=$?; if [ $code = 1 ] && grep -qF -- "$words" "$work/said"; then pass "$what"; else fail "$what (exit $code)"; tail -n 12 "$work/said" | sed 's/^/     /'; fi; }

setup="$work/setup.AppImage"
cp "$file" "$setup"; chmod +x "$setup"
if "$setup" --appimage-version >/dev/null 2>&1 && "$setup" --status >/dev/null 2>&1; then echo "     FUSE: the file is mounted"; else echo "     no FUSE here: the file is unpacked to run"; export APPIMAGE_EXTRACT_AND_RUN=1; fi

app="$HOME/.local/opt/reflux" entry="$XDG_DATA_HOME/applications/reflux.desktop" state="$XDG_DATA_HOME/reflux-setup"
"$setup" --status 2>/dev/null | grep -qxF "Installs into: $app" || { echo "Setup would not install into the check's own home: stopped" >&2; exit 2; }
echo "a library" > "$XDG_DATA_HOME/reflux/library.keep"; echo "a film" > "$XDG_DATA_HOME/reflux/downloads/film.mkv"
library() { (cd "$XDG_DATA_HOME/reflux" && find . -type f -exec sha256sum {} + | sort); }
before=$(library)
whole() { (cd "$app" && sha256sum --quiet -c install-manifest.txt) && [ "$(find "$app" -type f | wc -l)" = "$(($(wc -l < "$app/install-manifest.txt") + 1))" ] && "$app/bin/Reflux" --setup-trial | grep -qF "Reflux starts: $version"; }
clean() { [ -z "$(find "$HOME/.local/opt" -name '.reflux-*' 2>/dev/null)" ] && [ ! -e "$state/unfinished" ]; }

check "says what is here" "$setup" --status
# Only what the start needs, so that no dialog of the system's is asked to open.
mkdir -p "$work/other" "$work/quiet"; for tool in sh uname id dirname readlink env printf fusermount fusermount3 rm mkdir sed bash; do found=$(command -v "$tool") && [ -x "$found" ] && ln -sf "$found" "$work/quiet/$tool"; done
printf '#!/bin/sh\necho aarch64\n' > "$work/other/uname"; chmod +x "$work/other/uname"
refuses "another processor is told so" "this one is aarch64" env -u DISPLAY -u WAYLAND_DISPLAY PATH="$work/other:$PATH" "$setup"
refuses "without a desktop it says what to do" "--install" env -u DISPLAY -u WAYLAND_DISPLAY "$setup"
refuses "without XWayland it says so" "XWayland" env -u DISPLAY WAYLAND_DISPLAY=nothing PATH="$work/quiet" "$setup"
refuses "nothing installed, nothing to uninstall" "has not installed Reflux here" "$setup" --uninstall --yes
check "installs for one person" "$setup" --install --desktop-shortcut
refuses "without --yes it does not uninstall" "--yes" "$setup" --uninstall --no-menu
refuses "nor without a desktop" "Add --yes" env -u DISPLAY -u WAYLAND_DISPLAY setsid "$setup" --uninstall
check "every file is the one listed, and it starts" whole
check "nothing half done is left" clean
if command -v desktop-file-validate >/dev/null 2>&1; then check "the menu entry is valid" desktop-file-validate "$entry"; fi
check "the menu starts it" grep -qF "Exec=\"$app/bin/Reflux\"" "$entry"
check "the desktop shortcut is there and can be started" test -x "$HOME/Desktop/reflux.desktop"

# An older one with files of its own, and a file somebody put there.
sed -i 's/^version=.*/version=0.1.0/' "$state/installed"
echo old > "$app/lib/app/old.jar"; (cd "$app" && sha256sum lib/app/old.jar >> install-manifest.txt); echo mine > "$app/mine.txt"
check "updates" "$setup" --install
check "the old one's file is gone, the person's is kept" sh -c "[ ! -e '$app/lib/app/old.jar' ] && [ \"\$(cat '$app/mine.txt')\" = mine ]"
rm -f "$app/mine.txt"
check "whole after the update" whole
check "the choices were kept" test -x "$HOME/Desktop/reflux.desktop"

sed -i 's/^version=.*/version=99.0.0/' "$state/installed"
refuses "an older one is not put over a newer one" "--allow-older" "$setup" --install
check "unless asked" "$setup" --install --allow-older

# Killed, as by the power, at five moments of an update; the next Setup has to leave a Reflux that works.
for wait in 0.6 1.0 1.4 1.8 2.4; do
    setsid "$setup" --install >/dev/null 2>&1 & group=$!
    sleep "$wait"; kill -KILL -- "-$group" 2>/dev/null; wait "$group" 2>/dev/null
    # Its lock goes with its last process, which on a busy computer takes a moment.
    for _ in $(seq 100); do pgrep -r D,R,S -g "$group" >/dev/null || break; sleep 0.1; done
    if "$setup" --install >"$work/said" 2>&1 && whole >/dev/null 2>&1 && clean; then pass "killed after $wait s, then right again"; else fail "killed after $wait s"; tail -n 5 "$work/said"; fi
done

mkdir -p "$work/ro/reflux"; "$setup" --uninstall --yes >/dev/null 2>&1; chmod a-w "$work/ro"
refuses "a folder that can't be written to is refused" "" "$setup" --install --folder="$work/ro/there"
check "and nothing came of it" test ! -e "$app"
check "installs again" "$setup" --install

if command -v xvfb-run >/dev/null 2>&1; then
    setsid timeout 60 xvfb-run -a -s "-screen 0 1280x800x24" "$app/bin/Reflux" >"$work/out" 2>&1 & group=$!
    for _ in $(seq 40); do sleep 1; grep -q " Reflux $version (" "$XDG_DATA_HOME/reflux/reflux.log" 2>/dev/null && break; done
    check "the installed Reflux opens" sh -c "grep -q ' Reflux $version (' '$XDG_DATA_HOME/reflux/reflux.log' || { tail -n 8 '$work/out'; false; }"
    refuses "it is not replaced while it is open" "is open" "$setup" --install
    refuses "nor uninstalled" "is open" "$setup" --uninstall --yes
    # Reflux is told to quit while its display is still there, as when a person quits; the display goes after it (B-300).
    pkill -TERM -g "$group" -x Reflux
    for _ in $(seq 50); do pgrep -g "$group" -x Reflux >/dev/null || break; sleep 0.2; done
    check "it quits when it is told to" sh -c "! pgrep -g '$group' -x Reflux >/dev/null"
    kill -TERM -- "-$group" 2>/dev/null; wait "$group" 2>/dev/null; sleep 1
else echo "     no xvfb-run: no window was opened"; fi

check "uninstalls" "$setup" --uninstall --yes
check "nothing of it is left" sh -c "[ ! -e '$app' ] && [ ! -e '$entry' ] && [ ! -e '$HOME/Desktop/reflux.desktop' ] && [ ! -e '$state/installed' ]"
kept=$(library | grep -E 'library.keep|film.mkv')
if [ "$kept" = "$before" ]; then pass "the library is as it was"; else fail "the library changed"; fi
echo "== $failures failure(s)"
[ "$failures" = 0 ]
