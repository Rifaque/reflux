#!/usr/bin/env bash
# Starts the AppImage and the Flatpak as built, on a virtual display, as the release workflow does
# (docs/release/LINUX-PACKAGES.md, "Qualification"):
#
#   tools/packaging/linux/smoke-portable.sh appimage OUT/reflux-<version>-linux-x86_64.AppImage
#   tools/packaging/linux/smoke-portable.sh flatpak  OUT/reflux-<version>-linux-x86_64.flatpak
#
# Reflux's own log must say the release's version started and that libmpv loaded and was probed. The Flatpak is installed
# for the user from its bundle (its runtime from Flathub), then removed with its data, and must leave nothing. Needs
# xvfb-run; the AppImage needs the system's libmpv, and is run without FUSE (--appimage-extract-and-run).
set -uo pipefail

kind=$1
file=$(CDPATH='' cd -- "$(dirname -- "$2")" && pwd -P)/$(basename "$2")
version=$(basename "$file" | sed -n 's/^reflux-\(.*\)-linux-x86_64\.\(AppImage\|flatpak\)$/\1/p')
[ -n "$version" ] || { echo "not a Reflux AppImage or Flatpak: $file" >&2; exit 2; }
id=dev.rsxdevelops.reflux
failures=0
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1"; failures=$((failures + 1)); }
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT

# started LOG COMMAND...: runs COMMAND on Xvfb until the log shows libmpv probed (or 90 s), stops it, and reads the log.
started() {
    local log=$1; shift
    rm -f -- "$log"
    setsid timeout 120 xvfb-run -a -s "-screen 0 1280x800x24" "$@" >"$work/out" 2>&1 &
    local group=$! waited=0
    while [ $waited -lt 90 ]; do
        sleep 1; waited=$((waited + 1))
        if grep -q 'Hardware decoding (' "$log" 2>/dev/null; then break; fi
    done
    [ "$kind" != flatpak ] || flatpak kill "$id" 2>/dev/null
    kill -TERM -- "-$group" 2>/dev/null; wait "$group" 2>/dev/null
    sed 's/^/     /' "$log" 2>/dev/null | head -n 8 | cut -c1-200
    grep -qF " Reflux $version (" "$log" 2>/dev/null && grep -q 'Hardware decoding (' "$log" || { tail -n 20 "$work/out"; return 1; }
}

case "$kind" in
    appimage)
        chmod +x "$file"
        export XDG_DATA_HOME="$work/data" XDG_CONFIG_HOME="$work/config" XDG_CACHE_HOME="$work/cache"
        if started "$work/data/reflux/reflux.log" "$file" --appimage-extract-and-run; then pass "AppImage: $version started, libmpv probed"; else fail "AppImage launch"; fi
        ;;
    flatpak)
        flatpak --user remote-add --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
        if flatpak --user list --app --columns=application | grep -qx "$id"; then echo "$id is installed already: not touched" >&2; exit 2; fi
        [ ! -e "$HOME/.var/app/$id" ] || { echo "$HOME/.var/app/$id exists: not touched" >&2; exit 2; }
        if flatpak install --user -y --noninteractive "$file" >"$work/install" 2>&1; then pass "Flatpak: installed from the bundle"; else tail -n 20 "$work/install"; fail "Flatpak install"; exit 1; fi
        flatpak info --user --show-permissions "$id" | sed 's/^/     /'
        if started "$HOME/.var/app/$id/data/reflux/reflux.log" dbus-run-session -- flatpak run "$id"; then pass "Flatpak: $version started, libmpv probed"; else fail "Flatpak launch"; fi
        flatpak uninstall --user -y --noninteractive --delete-data "$id" >/dev/null 2>&1
        if ! flatpak --user info "$id" >/dev/null 2>&1 && [ ! -e "$HOME/.var/app/$id" ]; then pass "Flatpak: removed with its data"; else fail "Flatpak removal"; fi
        ;;
    *) echo "appimage or flatpak" >&2; exit 2 ;;
esac
echo "== $failures failure(s)"
[ "$failures" = 0 ]
