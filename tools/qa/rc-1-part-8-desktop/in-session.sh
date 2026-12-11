#!/usr/bin/env bash
# Runs a command as `tester` inside the GNOME session that is logged in on the VM's screen, with that session's
# environment (D-Bus, Wayland, XWayland's DISPLAY and XAUTHORITY), taken from the running gnome-shell. Used over SSH, so
# that what is launched is launched as the desktop would launch it.
#
#   bash in-session.sh <command...>
set -euo pipefail
pid=$(pgrep -u "$(id -u)" -x gnome-shell | head -n 1 || true)
[ -n "$pid" ] || { echo "no GNOME session of $(id -un) is running" >&2; exit 3; }
while IFS= read -r -d '' kv; do
    case "$kv" in
        DBUS_SESSION_BUS_ADDRESS=*|WAYLAND_DISPLAY=*|DISPLAY=*|XAUTHORITY=*|XDG_RUNTIME_DIR=*|XDG_SESSION_TYPE=*|\
        XDG_CURRENT_DESKTOP=*|XDG_SESSION_DESKTOP=*|XDG_DATA_DIRS=*|DESKTOP_SESSION=*|GNOME_SETUP_DISPLAY=*) export "${kv?}" ;;
    esac
done < "/proc/$pid/environ"
# gnome-shell itself carries no DISPLAY (it starts XWayland on demand); its session's other processes do.
if [ -z "${DISPLAY:-}" ]; then
    for p in $(pgrep -u "$(id -u)"); do
        d=$( { tr '\0' '\n' < "/proc/$p/environ"; } 2>/dev/null | grep -E '^(DISPLAY|XAUTHORITY)=' || true)
        if printf '%s' "$d" | grep -q '^DISPLAY='; then while IFS= read -r kv; do export "${kv?}"; done <<< "$d"; break; fi
    done
fi
# The Wayland socket is not in gnome-shell's own environment either.
[ -n "${WAYLAND_DISPLAY:-}" ] || { [ -S "${XDG_RUNTIME_DIR:-/run/user/$(id -u)}/wayland-0" ] && export WAYLAND_DISPLAY=wayland-0; }
exec "$@"
