#!/bin/sh
# RC 1 Part 3: the Linux machine's hardware, drivers, decoders, display and sound, for the results' inventory.
#
#   tools/qa/linux-inventory.sh > inventory.txt
#
# Reads only. Prints no serial numbers, MAC or IP addresses, host name, user name or home path: the commands below are chosen
# for that (none of them prints a network address), and a last filter removes MAC addresses, home paths and serials. Read the
# output before sharing it anyway. A tool that is not installed is reported, not installed; the Part 3 plan lists the packages.

case "${1:-}" in -h|--help) sed -n '2,8p' "$0" | sed 's/^# \{0,1\}//'; exit 0;; esac

have() { command -v "$1" >/dev/null 2>&1; }
section() { printf '\n## %s\n' "$1"; }
# label tool shell-command: runs the command where the tool is installed, and says so where it is not.
run() {
  if have "$2"; then printf '%s:\n' "$1"; sh -c "$3" 2>&1 | sed 's/^/  /'; else printf '%s: (%s not installed)\n' "$1" "$2"; fi
}

{
section "System"
. /etc/os-release 2>/dev/null && printf 'Distribution: %s\n' "${PRETTY_NAME:-unknown}"
printf 'Kernel: %s\n' "$(uname -r)"
printf 'Architecture: %s\n' "$(uname -m)"
printf 'Session: %s, desktop %s\n' "${XDG_SESSION_TYPE:-unknown}" "${XDG_CURRENT_DESKTOP:-unknown}"
printf 'Wayland display set: %s; X display set: %s\n' "$([ -n "${WAYLAND_DISPLAY:-}" ] && echo yes || echo no)" "$([ -n "${DISPLAY:-}" ] && echo yes || echo no)"
run "Processor" lscpu "lscpu | grep -E '^(Model name|CPU\(s\)|Thread|Core|Socket)'"
printf 'Memory: %s total, %s available; swap %s\n' "$(free -h 2>/dev/null | awk '/^Mem:/{print $2}')" \
  "$(free -h 2>/dev/null | awk '/^Mem:/{print $7}')" "$(free -h 2>/dev/null | awk '/^Swap:/{print $2}')"
# Free space where the package installs and where Reflux keeps its library and downloads (mount points only).
run "Storage (/, /opt, home)" df "df -h --output=target,fstype,size,avail / /opt \"\$HOME\" 2>/dev/null | awk '!seen[\$1]++'"
run "Secure Boot (read only)" mokutil "mokutil --sb-state"

section "Graphics hardware and drivers"
run "GPUs" lspci "lspci -nnk | grep -EA3 'VGA|3D|Display' | grep -v Subsystem"
for d in /sys/class/drm/card*/device/driver; do [ -e "$d" ] && printf '  %s -> %s\n' "${d%/device/driver}" "$(basename "$(readlink "$d")")"; done
ls /dev/dri 2>/dev/null | sed 's/^/  render nodes: /'
run "NVIDIA driver" nvidia-smi "nvidia-smi --query-gpu=name,driver_version --format=csv,noheader"
run "OpenGL (GLX)" glxinfo "glxinfo -B | grep -E 'OpenGL (vendor|renderer|core profile version|version) string|direct rendering'"
run "EGL" eglinfo "eglinfo -B | grep -E 'OpenGL (vendor|renderer|version)' | head -6"
run "Vulkan" vulkaninfo "vulkaninfo --summary | grep -E 'deviceName|driverName|driverInfo|apiVersion' | head -12"

section "Hardware decoding"
run "VA-API (default device)" vainfo "vainfo"
for node in /dev/dri/renderD*; do
  [ -e "$node" ] && have vainfo && { printf 'VA-API on %s:\n' "$node"; vainfo --display drm --device "$node" 2>&1 | grep -E 'Driver version|VAProfile(H264|HEVC|AV1|VP9)' | sed 's/^/  /'; }
done
run "VDPAU" vdpauinfo "vdpauinfo | grep -E 'Information string|H264|HEVC|AV1' | head -10"

section "Display"
run "Outputs (X11 or XWayland; the current mode and refresh rate are marked *)" xrandr "xrandr --query | grep -E ' connected|\*'"
run "Monitors as GNOME sees them (Wayland)" gdbus "gdbus call --session --dest org.gnome.Mutter.DisplayConfig --object-path /org/gnome/Mutter/DisplayConfig --method org.gnome.Mutter.DisplayConfig.GetCurrentState 2>/dev/null | grep -oE \"'[0-9]+x[0-9]+@[0-9.]+'\" | sort -u | head -12"
run "GNOME scale" gsettings "gsettings get org.gnome.desktop.interface scaling-factor"
run "GNOME text scale" gsettings "gsettings get org.gnome.desktop.interface text-scaling-factor"
run "Mutter features" gsettings "gsettings get org.gnome.mutter experimental-features"

section "Sound"
run "Sound server" pactl "pactl info | grep -E 'Server Name|Server Version|Default Sink|Default Sample'"
run "PipeWire" pipewire "pipewire --version"
run "Sinks" pactl "pactl list short sinks | awk '{print \$2, \$4, \$5, \$6}'"
if [ -r /proc/asound/cards ]; then printf 'ALSA cards:\n'; sed 's/^/  /' /proc/asound/cards; else echo "ALSA cards: (none listed)"; fi

section "Playback libraries"
run "libmpv package" dpkg-query "dpkg-query -W -f='\${Package} \${Version}\n' 'libmpv*'"
run "FFmpeg" ffmpeg "ffmpeg -hide_banner -version | head -1"
run "VA and Mesa packages" dpkg-query "dpkg-query -W -f='\${Package} \${Version}\n' mesa-va-drivers 'intel-media-va-driver*' i965-va-driver libva2 mesa-vulkan-drivers libgl1-mesa-dri 2>/dev/null"
run "Java (for the CLI only)" java "java -version 2>&1 | head -1"

section "Reflux"
run "Package" dpkg-query "dpkg-query -W -f='\${Package} \${Version} \${Status}\n' reflux 2>/dev/null || echo 'not installed'"
[ -x /opt/reflux/bin/Reflux ] && echo "  /opt/reflux/bin/Reflux present"
} | sed -E \
  -e 's/([0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}/[mac]/g' \
  -e "s#/home/[^/ ]+#/home/[user]#g" \
  -e 's/(usb-[^ ]*_)[0-9A-Za-z]{8,}(-[0-9]{2})/\1[id]\2/g' \
  -e 's/(Serial|serial|UUID|uuid)[^,]*/\1 [removed]/g'
