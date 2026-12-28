#!/usr/bin/env bash
# The command the website shows for Linux, as a person runs it, from the first installation to the removal (docs/release/LINUX-SETUP.md,
# "Qualification"):
#
#   tools/packaging/linux/install-command.sh OUT/reflux-<version>-linux-x64-setup.AppImage
#
# install.sh is filled in for the file given, as the website's build does it, and both are served on 127.0.0.1 only, for which alone its HTTPS is
# taken out (and left in where that is what is checked). In a home folder of its
# own, as setup.sh. Needs curl, wget, python3 (the server) and script (util-linux: a terminal to answer in). Run as an ordinary user; no desktop needed.
set -uo pipefail

file=$(readlink -f -- "$1") here=$(dirname -- "$(readlink -f -- "$0")")
version=$(basename "$file" | sed -n 's/^reflux-\(.*\)-linux-x64-setup\.AppImage$/\1/p')
[ -n "$version" ] || { echo "not Reflux Setup: $file" >&2; exit 2; }
[ "$(id -u)" != 0 ] || { echo "run it as an ordinary user" >&2; exit 2; }
work=$(mktemp -d); server=
trap '[ -z "$server" ] || kill "$server" 2>/dev/null; chmod -R u+w "$work" 2>/dev/null; rm -rf -- "$work"' EXIT
# A space in the path, which a home may have.
export HOME="$work/a home" XDG_DATA_HOME="$work/a home/.local/share" XDG_CONFIG_HOME="$work/a home/.config" XDG_CACHE_HOME="$work/a home/.cache"
printf -- '-Duser.home="%s"\n' "$HOME" > "$work/java"; export JDK_JAVA_OPTIONS="@$work/java" JAVA_TOOL_OPTIONS="\"-Duser.home=$HOME\""
unset DISPLAY WAYLAND_DISPLAY
mkdir -p "$XDG_DATA_HOME/reflux/downloads" "$work/www"
failures=0
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1"; failures=$((failures + 1)); tail -n 12 "$work/said" 2>/dev/null | cut -c1-240 | sed 's/^/     /'; }
check() { local what=$1; shift; if "$@"; then pass "$what"; else fail "$what"; fi; }

ln -s "$file" "$work/www/setup.AppImage"
(cd "$work/www" && exec python3 -u -m http.server --bind 127.0.0.1 0 >"$work/server" 2>&1) & server=$!
for _ in $(seq 50); do port=$(sed -n 's/.*port \([0-9]*\).*/\1/p' "$work/server"); [ -n "$port" ] && break; sleep 0.1; done
[ -n "$port" ] || { echo "no server" >&2; exit 2; }
base="http://127.0.0.1:$port"
fill() {
    sed -e "s|@VERSION@|$version|" -e "s|@LINUX_NAME@|$(basename "$file")|" -e "s|@LINUX_URL@|$2|" -e "s|@LINUX_SIZE@|$(stat -Lc %s "$file")|" -e "s|@LINUX_SHA256@|$3|" \
        "$here/../../install/install.sh" > "$work/www/$1"
}
sum=$(sha256sum "$file" | cut -d' ' -f1)
fill install.sh "$base/setup.AppImage" "$sum"
fill other.sh "$base/setup.AppImage" "$(printf '0%.0s' $(seq 64))"
fill gone.sh "http://127.0.0.1:9/setup.AppImage" "$sum"
sed -i "s/'=https'/'=http'/g; s/in https:\*)/in http:*)/" "$work"/www/*.sh
fill plain.sh "$base/setup.AppImage" "$sum"
head -c 3000 "$work/www/install.sh" > "$work/www/cut.sh"

# The command with nobody at the terminal; then with somebody who types $1.
command() { local script=$1; shift; curl -fsSL "$base/$script" | setsid sh -s -- "$@" >"$work/said" 2>&1; }
answers() { local typed=$1; shift; { sleep 1; printf '%b' "$typed"; sleep 1; } | script -qec "curl -fsSL $base/install.sh | sh $*" /dev/null 2>&1 | tr '\r' '\n' >"$work/said"; }
does() { local what=$1 words=$2; shift 2; if command install.sh "$@" && grep -qF -- "$words" "$work/said"; then pass "$what"; else fail "$what"; fi; }
refuses() { local what=$1 words=$2 script=$3; shift 3; if command "$script" "$@"; then fail "$what (it did not fail)"; elif grep -qF -- "$words" "$work/said"; then pass "$what"; else fail "$what"; fi; }
chooses() { local what=$1 words=$2; shift 2; answers "$@"; if grep -qF -- "$words" "$work/said"; then pass "$what"; else fail "$what"; fi; }

app="$HOME/.local/opt/reflux" entry="$XDG_DATA_HOME/applications/reflux.desktop"
echo "a library" > "$XDG_DATA_HOME/reflux/library.keep"; echo "a film" > "$XDG_DATA_HOME/reflux/downloads/film.mkv"
library() { [ "$(cat "$XDG_DATA_HOME/reflux/library.keep" "$XDG_DATA_HOME/reflux/downloads/film.mkv")" = "a library
a film" ]; }
whole() { (cd "$app" && sha256sum --quiet -c install-manifest.txt >"$work/said" 2>&1) && [ "$(find "$app" -type f | wc -l)" = "$(($(wc -l < "$app/install-manifest.txt") + 1))" ] && [ -e "$entry" ]; }
nothing() { [ ! -e "$app" ] && [ ! -e "$entry" ]; }

command install.sh --status
grep -qxF "Installs into: $app" "$work/said" || { cat "$work/said"; echo "Setup would not install into the check's own home: stopped" >&2; exit 2; }
refuses "an argument it does not know is refused" "Not understood: --upgrade" install.sh --upgrade
refuses "two operations at once are refused" "Only one at a time" install.sh --repair --reinstall
refuses "a file that is not the published one is not opened" "its SHA-256 differs" other.sh --install
refuses "no network is said" "the download did not finish" gone.sh --install
refuses "an address without HTTPS is refused" "has to come over HTTPS" plain.sh --install
for task in --update --repair --reinstall --uninstall; do refuses "$task with nothing installed is refused" "installed" install.sh "$task" --yes; done
command cut.sh; check "a script that was cut off does nothing" nothing
check "and nothing came of any of it" nothing

chooses "in a terminal it asks first, and q leaves" "Nothing was changed." 'q\n'
check "nothing was changed" nothing
does "the command installs" "Reflux $version is installed in $app"
check "it is whole, with its menu entry" whole
refuses "run again it replaces nothing unasked" "Say what to do with it: --update, --repair, --reinstall or --uninstall" install.sh
chooses "in a terminal it offers the four, and Enter updates" "nothing to update" '\n'
check "the four are named" sh -c "grep -q '1) Update' '$work/said' && grep -q '2) Repair' '$work/said' && grep -q '3) Reinstall' '$work/said' && grep -q '4) Uninstall' '$work/said'"
does "a repair of a whole one finds nothing" "Every file is as it should be" --repair
echo x >> "$app/lib/Reflux.png"; rm "$app/lib/runtime/lib/libjava.so" "$entry"; echo mine > "$app/mine.txt"
does "a repair finds the changed and the missing one" "2 files were missing or changed" --repair
check "what somebody put there stays" test "$(cat "$app/mine.txt")" = mine
rm "$app/mine.txt"; check "and it is whole again" whole
rm "$app/install-manifest.txt" "$app/bin/Reflux"
chooses "a repair without the list and the program, chosen by its number" "Reflux is repaired" '2\n'
check "and it is whole again, list and program too" whole
echo x >> "$app/lib/Reflux.png"
chooses "a reinstall, chosen by its number" "Reflux $version is installed in" '3\n'
check "and it is whole" whole
sed -i 's/^version=.*/version=0.1.0/' "$XDG_DATA_HOME/reflux-setup/installed"
chooses "an older one is updated with Enter" "Reflux $version is installed in" '\n'
check "and it is whole" whole
sed -i 's/^version=.*/version=99.0.0/' "$XDG_DATA_HOME/reflux-setup/installed"
does "a newer one is not updated" "nothing to update" --update
refuses "nor replaced by an older one" "--allow-older" install.sh --reinstall
does "unless asked" "is installed in" --reinstall --allow-older

# Stopped while it installs, as by the power; then the command again.
for wait in 1.5 2.5; do
    curl -fsSL "$base/install.sh" | setsid sh -s -- --reinstall >/dev/null 2>&1 & sleep "$wait"
    pkill -KILL -f "$XDG_CACHE_HOME/reflux-install\." 2>/dev/null; wait $! 2>/dev/null
    for _ in $(seq 100); do pgrep -r D,R,S -f "$XDG_CACHE_HOME/reflux-install\." >/dev/null || break; sleep 0.1; done
    command install.sh --repair; check "stopped after $wait s, then repaired" whole
done
# A kill can also hit the command as it clears up. What that leaves is the kill's, and goes twelve hours later (install.sh); everything
# after this has to clear up after itself.
rm -rf "$XDG_CACHE_HOME"/reflux-install.*
check "the library is as it was" library

refuses "nothing is uninstalled without a yes" "Add --yes" install.sh --uninstall
chooses "and in a terminal only for the word" "Nothing was changed." '4\nn\n'
check "it is still there" whole
# A computer without curl, as Ubuntu's desktop is; then one without either.
mkdir "$work/tools"; for tool in /usr/bin/*; do ln -s "$tool" "$work/tools/" 2>/dev/null; done; rm -f "$work/tools/curl"
wgets() { local script=$1; shift; PATH="$work/tools" wget -qO- "$base/$script" | PATH="$work/tools" setsid sh -s -- "$@" >"$work/said" 2>&1; }
check "with wget alone, it reinstalls" wgets install.sh --reinstall; check "and it is whole, by wget" whole
if wgets other.sh --reinstall; then fail "another file is refused, by wget"; else check "another file is refused, by wget" grep -q "SHA-256 differs" "$work/said"; fi
if wgets gone.sh --reinstall; then fail "no network is said, by wget"; else check "no network is said, by wget" grep -q "did not finish" "$work/said"; fi
if wgets plain.sh --reinstall; then fail "plain HTTP is refused, by wget"; else check "plain HTTP is refused, by wget" grep -q "over HTTPS" "$work/said"; fi
rm -f "$work/tools/wget"; curl -fsSL "$base/install.sh" | PATH="$work/tools" setsid sh -s -- --reinstall >"$work/said" 2>&1
check "with neither, it says so" grep -q "curl or wget is needed" "$work/said"; check "and nothing was changed by those" whole

kill "$server"; wait "$server" 2>/dev/null; server=
if sh "$work/www/install.sh" --uninstall --yes </dev/null >"$work/said" 2>&1; then pass "uninstalls, without a network"; else fail "uninstalls, without a network"; fi
check "nothing of it is left" nothing
check "the library is as it was after that" library
check "no downloads are left behind" sh -c "! ls -d '$XDG_CACHE_HOME'/reflux-install.* 2>/dev/null"
echo "== $failures failure(s)"
[ "$failures" = 0 ]
