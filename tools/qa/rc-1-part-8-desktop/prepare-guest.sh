#!/usr/bin/env bash
# Run as root inside a disposable VM made by create-vm.sh: installs a GNOME desktop that logs `tester` in
# automatically, and the tools the desktop checks use. It installs no Reflux package and no libmpv: those come from the
# package under test, so its dependencies are what brings them in.
#
#   sudo bash prepare-guest.sh <deb|rpm|arch>
set -euo pipefail
family=$1
tools_common="ffmpeg wmctrl xdotool imagemagick"
case "$family" in
    deb)
        export DEBIAN_FRONTEND=noninteractive
        apt-get -qq update
        # Ubuntu's ubuntu-desktop-minimal, Debian's gnome-core: GNOME on Wayland with GDM, PipeWire, gnome-keyring, zenity.
        desktop=ubuntu-desktop-minimal
        if [ "$(. /etc/os-release; echo "$ID")" = debian ]; then desktop="gnome-core zenity"; fi
        apt-get -qq install -y $desktop x11-utils $tools_common >/dev/null
        systemctl set-default graphical.target
        gdm=/etc/gdm3/custom.conf
        [ -d /etc/gdm3 ] && [ -f /etc/gdm3/daemon.conf ] && gdm=/etc/gdm3/daemon.conf ;;
    rpm)
        dnf -q -y install @workstation-product-environment kernel-modules-extra xwininfo xprop wmctrl xdotool \
            ImageMagick ffmpeg-free policycoreutils-python-utils setroubleshoot-server audit >/dev/null
        systemctl set-default graphical.target
        gdm=/etc/gdm/custom.conf ;;
    arch)
        pacman -Syu --noconfirm --needed gnome-shell gdm gnome-control-center gnome-keyring gnome-terminal nautilus \
            pipewire pipewire-pulse wireplumber xorg-xwininfo xorg-xprop $tools_common zenity mesa >/dev/null
        systemctl enable gdm
        gdm=/etc/gdm/custom.conf ;;
    *) echo "unknown family: $family" >&2; exit 2 ;;
esac

mkdir -p "$(dirname "$gdm")"
cat > "$gdm" <<'EOF'
[daemon]
AutomaticLoginEnable=true
AutomaticLogin=tester
EOF
# The screen never locks or blanks during a test.
mkdir -p /etc/dconf/db/local.d /etc/dconf/profile
printf 'user-db:user\nsystem-db:local\n' > /etc/dconf/profile/user
cat > /etc/dconf/db/local.d/00-reflux-qa <<'EOF'
[org/gnome/desktop/session]
idle-delay=uint32 0
[org/gnome/desktop/screensaver]
lock-enabled=false
[org/gnome/desktop/lockdown]
disable-lock-screen=true
EOF
dconf update 2>/dev/null || true
echo "prepared ($family)"
