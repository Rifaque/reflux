#!/usr/bin/env bash
# Host side of RC 1 Part 8.10's keyring qualification: drives one disposable VM made by
# tools/qa/rc-1-part-8-desktop/create-vm.sh. Every step's output is appended to <work>/<distro>/run.log.
#
#   vm.sh <distro> <family> <work dir> <ssh port> create      (create-vm.sh, prepare-guest.sh, a JRE for the CLI, reboot)
#   vm.sh ... push <old packages dir> <new packages dir>      (both package sets, both CLIs, the guest scripts)
#   vm.sh ... kc <keyring-check.sh step...>                   (in the guest)
#   vm.sh ... dc <desktop-check.sh step...>                   (in the guest)
#   vm.sh ... reinstall <old|new>                             (the package of that set, over what is installed)
#   vm.sh ... password-login | auto-login | login                       (the greeter asks for a password; reboot and answer it)
#   vm.sh ... type <text> | enter                             (the VM's own keyboard, for the desktop's prompts)
#   vm.sh ... reboot | sessions | screenshot <name> | ssh <command>
#
# Needs VirtualBox, Docker and Git Bash. The Jellyfin server is tools/ci/jellyfin-test-server.sh on the host, reached from
# the guest at 10.0.2.2:8096 with its documented throwaway account.
set -uo pipefail
distro=$1; family=$2; base=$3; work=$base/$1; port=$4; step=$5; shift 5
here=$(cd "$(dirname "$0")" && pwd)
p8="$here/../rc-1-part-8-desktop"
vbox=${VBOXMANAGE:-"/c/Program Files/Oracle/VirtualBox/VBoxManage.exe"}
name="Reflux-P8-${distro}-disposable"
mkdir -p "$work"; runlog="$work/run.log"
g() { ssh -q -i "$work/id_ed25519" -o BatchMode=yes -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -o ConnectTimeout=10 -p "$port" tester@127.0.0.1 "$@"; }
put() { scp -q -i "$work/id_ed25519" -o BatchMode=yes -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null -P "$port" "$@"; }
say() { echo "== $(date -u +%H:%M:%S) $distro: $*" | tee -a "$runlog"; }
restart() {  # returns once the guest answers from a new boot, not from the one still shutting down
    local before; before=$(g 'cat /proc/sys/kernel/random/boot_id')
    g 'sudo systemctl reboot' 2>/dev/null
    for _ in $(seq 1 120); do sleep 5; now=$(g 'cat /proc/sys/kernel/random/boot_id' 2>/dev/null); [ -n "$now" ] && [ "$now" != "$before" ] && return 0; done
    echo "no new boot" | tee -a "$runlog"; return 1
}
wait_ssh() { for _ in $(seq 1 60); do g true 2>/dev/null && return 0; sleep 10; done; echo "no SSH" | tee -a "$runlog"; return 1; }
wait_session() { for _ in $(seq 1 60); do g 'pgrep -u tester -x gnome-shell >/dev/null' && { sleep 20; return 0; }; sleep 10; done; echo "no GNOME session" | tee -a "$runlog"; return 1; }

case "$step" in
create)
    say "create"
    bash "$p8/create-vm.sh" "$distro" "$work" "$port" 2>&1 | tee -a "$runlog"
    put "$p8/prepare-guest.sh" tester@127.0.0.1:
    say "prepare-guest $family"
    g "sudo bash prepare-guest.sh $family" 2>&1 | tail -n 3 | tee -a "$runlog"
    # A Java runtime for the CLI (the package's own runtime is linked for the application only).
    g 'sudo sh -c "if command -v apt-get >/dev/null; then DEBIAN_FRONTEND=noninteractive apt-get -qq install -y openjdk-21-jre-headless >/dev/null 2>&1 || DEBIAN_FRONTEND=noninteractive apt-get -qq install -y default-jre-headless >/dev/null 2>&1;
        elif command -v dnf >/dev/null; then dnf -q -y install java-21-openjdk-headless >/dev/null 2>&1 || dnf -q -y install java-latest-openjdk-headless >/dev/null 2>&1;
        else pacman -S --noconfirm --needed jre21-openjdk-headless >/dev/null 2>&1; fi"; java -version 2>&1 | head -n 1' | sed 's/^/INFO java: /' | tee -a "$runlog"
    "$0" "$distro" "$family" "$base" "$port" reboot
    ;;
reboot)
    say "reboot"
    restart && wait_session && say "session up: $(g 'pgrep -u tester -a gnome-shell | head -n 1')"
    ;;
push)
    old=$1; new=$2
    g 'mkdir -p qa/old qa/new'
    put "$p8/in-session.sh" "$p8/desktop-check.sh" "$here/keyring-check.sh" tester@127.0.0.1:qa/
    for set in old new; do
        dir=$old; [ $set = new ] && dir=$new
        case "$family" in deb) f=$dir/reflux-1.0.0-rc.1-linux-amd64.deb ;; rpm) f=$dir/reflux-1.0.0-rc.1-linux-x86_64.rpm ;; arch) f=$dir/reflux-1.0.0-rc.1-linux-x86_64.pkg.tar.zst ;; esac
        put "$f" "$dir/reflux-cli-$set.tar.gz" tester@127.0.0.1:qa/$set/
        g "cd qa/$set && tar -xzf reflux-cli-$set.tar.gz && rm reflux-cli-$set.tar.gz && ls"
    done
    say "pushed: $(g 'sha256sum qa/old/reflux-1* qa/new/reflux-1* | cut -c1-16,65-' | tr '\n' ' ')"
    ;;
kc) say "keyring-check $*"; g "cd qa && REFLUX_JELLYFIN_PASSWORD=reflux-test bash keyring-check.sh $*" 2>&1 | tee -a "$runlog" ;;
dc) say "desktop-check $*"; g "cd qa && bash desktop-check.sh $family $*" 2>&1 | tee -a "$runlog" ;;
reinstall)
    set=$1; say "reinstall the $set package over what is installed"
    case "$family" in
        deb) g "sudo dpkg -i qa/$set/*.deb >/dev/null 2>&1 && dpkg-query -W -f='INFO installed \${Version}\n' reflux" ;;
        rpm) g "sudo rpm -Uvh --nosignature --replacepkgs qa/$set/*.rpm >/dev/null 2>&1 && rpm -q reflux | sed 's/^/INFO installed /'" ;;
        arch) g "sudo pacman -U --noconfirm qa/$set/*.pkg.tar.zst >/dev/null 2>&1 && pacman -Q reflux | sed 's/^/INFO installed /'" ;;
    esac 2>&1 | grep . | tee -a "$runlog"; [ "${PIPESTATUS[1]}" = 0 ] || echo "FAIL the $set package was not installed" | tee -a "$runlog"
    ;;
sessions)
    # Jellyfin's own record of what Reflux is playing: proof the stored token was accepted, from the server's side.
    auth='MediaBrowser Client="Reflux QA host", Device="host", DeviceId="reflux-qa-host", Version="1"'
    token=$(curl -sf -X POST http://127.0.0.1:8096/Users/AuthenticateByName -H "Authorization: $auth" -H 'Content-Type: application/json' \
        -d '{"Username":"reflux","Pw":"reflux-test"}' | sed -n 's/.*"AccessToken":"\([^"]*\)".*/\1/p')
    # A player that was killed stays listed for minutes, and Jellyfin moves its position on by itself: only a new check-in
    # (LastPlaybackCheckIn, set by the player's own reports) is a playback.
    playing() { curl -sf "http://127.0.0.1:8096/Sessions?activeWithinSeconds=120" -H "Authorization: $auth, Token=\"$token\""; }
    first=$(playing); sleep 15
    { printf '%s\n' "$first" | tr -d '\n'; echo; playing; } | python -c 'import json,sys
a,b=[{x["Id"]:x for x in json.loads(l) if x.get("NowPlayingItem") and x.get("Client","").startswith("Reflux")} for l in sys.stdin.read().strip().split("\n")]
pos=lambda x:(x.get("PlayState") or {}).get("PositionTicks") or 0
ok=[(x,(pos(x)-pos(a[i]))/1e7) for i,x in b.items() if i in a and x.get("LastPlaybackCheckIn","")>a[i].get("LastPlaybackCheckIn","") and pos(x)>pos(a[i])]
for x,s in ok: print("INFO server: %s on %s playing %s, %s, %.0f s further and a new check-in in 15 s" % (x.get("Client"),x.get("DeviceName"),x["NowPlayingItem"].get("Name"),(x.get("PlayState") or {}).get("PlayMethod"),s))
print(("PASS" if ok else "FAIL")+" the server has an authenticated Reflux session playing, reporting its progress")' 2>&1 | tr -d '\r' | tee -a "$runlog"
    ;;
screenshot) "$vbox" controlvm "$name" screenshotpng "$(cygpath -w "$work/$1.png")" && say "screenshot $1.png" ;;
password-login)  # the greeter asks for a password from the next start on; a throwaway one, in this VM only
    g "echo tester:reflux-test | sudo chpasswd; sudo sed -i 's/^AutomaticLoginEnable=true/AutomaticLoginEnable=false/' \$(ls /etc/gdm3/custom.conf /etc/gdm3/daemon.conf /etc/gdm/custom.conf 2>/dev/null | head -n 1)"
    say "password login from the next start" ;;
auto-login) g "sudo sed -i 's/^AutomaticLoginEnable=false/AutomaticLoginEnable=true/' \$(ls /etc/gdm3/custom.conf /etc/gdm3/daemon.conf /etc/gdm/custom.conf 2>/dev/null | head -n 1)"; say "automatic login from the next start" ;;
login)  # reboot, then sign in at GDM with the VM's keyboard
    say "reboot to the greeter"; restart; sleep 40
    "$0" "$distro" "$family" "$base" "$port" enter; sleep 4
    "$0" "$distro" "$family" "$base" "$port" screenshot greeter
    "$0" "$distro" "$family" "$base" "$port" type reflux-test; "$0" "$distro" "$family" "$base" "$port" enter
    wait_session && say "session up after a password login" ;;
type) "$vbox" controlvm "$name" keyboardputstring "$1" && say "typed ${#1} characters on the VM's keyboard" ;;
enter) "$vbox" controlvm "$name" keyboardputscancode 1c 9c && say "pressed Enter" ;;
ssh) g "$@" 2>&1 | tee -a "$runlog" ;;
*) echo "unknown step $step" >&2; exit 2 ;;
esac
