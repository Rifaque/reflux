#!/usr/bin/env bash
# The package Reflux Setup makes for everyone on a computer, with the package manager it is for (docs/release/LINUX-SETUP.md, "Qualification").
# Then Setup's whole life for one person, on the same system. In a disposable container only: it installs packages as root.
#
#   docker run --rm -v "$PWD:/src:ro" -v "$DIR:/p:ro" ubuntu:26.04 bash /src/tools/packaging/linux/setup-packages.sh /p/reflux-<version>-linux-x64-setup.AppImage
#
# The question for a password (pkexec) needs a desktop, so here root runs the manager itself; a virtual machine shows the question.
set -uo pipefail
file=$1
[ -e /.dockerenv ] || [ -e /run/.containerenv ] || { echo "in a container only" >&2; exit 2; }
failures=0
pass() { echo "PASS $1"; }
fail() { echo "FAIL $1"; failures=$((failures + 1)); }
check() { local what=$1; shift; if "$@" >/tmp/said 2>&1; then pass "$what"; else fail "$what"; tail -n 15 /tmp/said | cut -c1-240 | sed 's/^/     /'; fi; }
. /etc/os-release; echo "== $PRETTY_NAME"
if command -v apt-get >/dev/null; then
    manager=APT; export DEBIAN_FRONTEND=noninteractive; apt-get -qq update; apt-get -qq install -y xvfb xauth procps desktop-file-utils binutils sudo curl wget python3 bsdutils >/dev/null 2>&1
    install() { apt-get install -y "$@"; }; again() { apt-get install -y --reinstall "$@"; }; owner() { dpkg -S "$1"; }; verify() { dpkg --verify reflux && [ -z "$(dpkg --verify reflux)" ]; }; remove() { apt-get remove -y reflux; }; listed() { dpkg -L reflux; }
elif command -v dnf >/dev/null; then
    # What a removal takes along is wanted again by the next installation.
    manager=DNF; echo keepcache=True >> /etc/dnf/dnf.conf; dnf -q install -y xorg-x11-server-Xvfb xorg-x11-xauth procps-ng desktop-file-utils findutils which sudo curl wget python3 util-linux-script >/dev/null 2>&1
    install() { dnf install -y "$@"; }; again() { dnf reinstall -y "$@"; }; owner() { rpm -qf "$1"; }; verify() { rpm -V reflux; }; remove() { dnf remove -y reflux; }; listed() { rpm -ql reflux; }
else
    manager=Pacman; pacman -Syu --noconfirm --needed xorg-server-xvfb xorg-xauth procps-ng desktop-file-utils which sudo curl wget python util-linux >/dev/null 2>&1
    install() { pacman -U --noconfirm "$@"; }; again() { install "$@"; }; owner() { pacman -Qo "$1"; }; verify() { pacman -Qkk reflux; }; remove() { pacman -R --noconfirm reflux; }; listed() { pacman -Qlq reflux; }
fi
useradd -m tester; as() { runuser -u tester -- env HOME=/home/tester APPIMAGE_EXTRACT_AND_RUN=1 "$@"; }
cp "$file" /home/tester/setup.AppImage; chmod 0755 /home/tester/setup.AppImage; mkdir -p /home/tester/p; chown -R tester: /home/tester
setup=/home/tester/setup.AppImage
version=$(basename "$file" | sed -n 's/^reflux-\(.*\)-linux-x64-setup\.AppImage$/\1/p')

check "Setup runs without FUSE and says what is here" as "$setup" --status; sed 's/^/     /' /tmp/said
if env APPIMAGE_EXTRACT_AND_RUN=1 "$setup" --install >/tmp/said 2>&1; then fail "root is refused"; else grep -q "must not run as root" /tmp/said && pass "root is refused" || fail "root is refused"; fi
check "makes the package" as "$setup" --make-package=/home/tester/p
made=$(ls /home/tester/p/reflux-* | head -1); ls -la "$made" | sed 's/^/     /'
check "$manager installs it, with what it needs" install "$made"
check "the files are the package's" owner /opt/reflux/bin/Reflux; owner /opt/reflux/bin/Reflux | sed 's/^/     /'
check "$manager finds every file as it was made" verify
check "root owns it, and nobody else can change it" sh -c '[ -z "$(find /opt/reflux \( ! -user root -o -perm -o+w \) ! -type l | head -1)" ]'
check "the menu entry is valid" desktop-file-validate /usr/share/applications/reflux.desktop
opens() { rm -f /home/tester/.local/share/reflux/reflux.log; as timeout 45 xvfb-run -a -s "-screen 0 1280x800x24" /opt/reflux/bin/Reflux >/tmp/out 2>&1 & for _ in $(seq 40); do sleep 1; grep -q "Hardware decoding (" /home/tester/.local/share/reflux/reflux.log 2>/dev/null && break; done; pkill -u tester -f /opt/reflux/bin/Reflux; sleep 1; grep -qF " Reflux $version (" /home/tester/.local/share/reflux/reflux.log && grep -q "Hardware decoding (" /home/tester/.local/share/reflux/reflux.log; }
check "it opens, and libmpv answers" opens
check "Setup knows whose it is" sh -c "runuser -u tester -- env HOME=/home/tester APPIMAGE_EXTRACT_AND_RUN=1 $setup --status | grep -q 'Installed by $manager'"
if as "$setup" --install >/tmp/said 2>&1; then fail "Setup leaves it alone"; else grep -q "does not change another installer" /tmp/said && pass "Setup leaves it alone" || fail "Setup leaves it alone"; fi
check "$manager puts the same version back" again "$made"
echo kept > /home/tester/.local/share/reflux/keep
check "$manager removes it" remove
check "nothing of it is left, and the library stays" sh -c '[ ! -e /opt/reflux ] && [ ! -e /usr/share/applications/reflux.desktop ] && [ ! -e /usr/share/icons/hicolor/512x512/apps/reflux.png ] && [ -e /home/tester/.local/share/reflux/keep ]'

# The same through Setup itself, which asks sudo; here it needs no password, so that nobody has to be at the terminal.
echo "== for everyone, by Setup"
echo 'tester ALL=(ALL) NOPASSWD: ALL' > /etc/sudoers.d/tester; chmod 0440 /etc/sudoers.d/tester
says() { local what=$1 words=$2; shift 2; as "$setup" "$@" >/tmp/said 2>&1; if grep -qF -- "$words" /tmp/said; then pass "$what"; else fail "$what"; tail -n 15 /tmp/said | cut -c1-240 | sed 's/^/     /'; fi; }
says "it installs for everyone" "is installed for everyone" --install --everyone
check "and $manager finds every file as it was made" verify
says "the same version is nothing to update" "nothing to update" --update
says "without a word of what to do, nothing is replaced" "Say what to do with it" --terminal
rm -f /opt/reflux/lib/Reflux.png; echo x >> /usr/share/applications/reflux.desktop
says "a repair is $manager's own reinstallation" "is installed for everyone" --repair
check "and every file is as it was made" verify
says "and so is a reinstall" "is installed for everyone" --reinstall
says "nothing is uninstalled without a yes" "Add --yes" --uninstall
check "it is still there" owner /opt/reflux/bin/Reflux
says "it uninstalls for everyone" "Reflux is uninstalled" --uninstall --yes
check "nothing of it is left, and the library stays after that" sh -c '[ ! -e /opt/reflux ] && [ ! -e /usr/share/applications/reflux.desktop ] && [ -e /home/tester/.local/share/reflux/keep ]'
rm /etc/sudoers.d/tester
# DNF takes away with the package what only it had needed, the X libraries of this bare container among them. A desktop has them.
[ "$manager" != DNF ] || dnf install -y mpv-libs libX11 libXext libXi libXrender libXtst alsa-lib fontconfig freetype libglvnd-glx dejavu-sans-fonts >/dev/null 2>&1
echo "== for one person"
as env -u APPIMAGE_EXTRACT_AND_RUN bash "$(dirname "$0")/setup.sh" "$file" || failures=$((failures + 1))
echo "== the website's command"
as env -u APPIMAGE_EXTRACT_AND_RUN bash "$(dirname "$0")/install-command.sh" "$file" || failures=$((failures + 1))
echo "== $PRETTY_NAME: $failures failure(s)"
[ "$failures" = 0 ]
