#!/usr/bin/env bash
# The keyring scenarios of RC 1 Part 8.10 for one disposable VM already made (vm.sh create) and given both package sets
# (vm.sh push). Results go to <work>/<distro>/run.log; a line starting FAIL is a failure.
#
#   scenarios.sh <distro> <family> <work dir> <ssh port> <upgrade|restart|locked|password|refused|whole|relock>...
set -uo pipefail
distro=$1; family=$2; work=$3; port=$4; shift 4
here=$(cd "$(dirname "$0")" && pwd)
v() { bash "$here/vm.sh" "$distro" "$family" "$work" "$port" "$@"; }
old=old/reflux; new=new/reflux; server=http://10.0.2.2:8096
play() { v kc play $new "'Night Drive'" 45 & sleep 12; v sessions; wait; }
for scenario; do
    echo "=== scenario $scenario" | tee -a "$work/$distro/run.log"
    case "$scenario" in
    upgrade)  # a sign-in lost by the version before the fix, then the fixed version over it
        v ssh 'rm -rf ~/.local/share/reflux'
        v kc unencrypted
        v kc item none
        v reinstall old
        v kc signin $old $server reflux
        v kc item plain
        v reinstall new
        v dc launch "'after the upgrade'"
        v kc log "'asks to be signed in to again'"
        v screenshot upgrade-first-launch
        v dc stop
        v kc sources $new "'sign in again'"
        v kc signin $new $server reflux
        v kc item encoded
        v kc sources $new online
        play ;;
    restart)  # application restart, then the whole machine, with the sign-in kept
        for when in "'restart of Reflux'" "'restart of the machine'"; do
            [ "$when" = "'restart of the machine'" ] && v reboot
            v dc launch "$when"
            v kc log "'asks to be signed in to again|keyring could not be read'" absent
            v dc stop
            v kc item encoded
            v kc sources $new online
            play
        done
        v kc signin $new $server reflux   # the same account again: the stored sign-in is replaced
        v kc item encoded
        v kc sources $new online ;;
    locked)  # an encrypted keyring with autologin: locked until its password is given
        v kc encrypted
        v kc signin $new $server reflux
        v kc item encoded
        v kc sources $new online
        v reboot
        v dc launch "'with the keyring locked'"
        v screenshot locked-launch
        v kc log "'keyring could not be read'"
        v kc log "'asks to be signed in to again'" absent
        v dc stop
        v kc unlock
        v kc item encoded
        v kc sources $new online
        v dc launch "'with the keyring opened'"
        v kc log "'asks to be signed in to again|keyring could not be read'" absent
        v dc stop
        play ;;
    password)  # a new account's first password login: PAM makes and opens the Login keyring
        v ssh 'rm -rf ~/.local/share/reflux ~/.local/share/keyrings'
        v password-login
        v login
        v kc env
        v kc signin $new $server reflux
        v kc item encoded
        v login
        v dc launch "'after a password login'"
        v kc log "'asks to be signed in to again|keyring could not be read'" absent
        v dc stop
        v kc item encoded
        v kc sources $new online
        play ;;
    refused)  # automatic login where nothing can make a keyring (Fedora 45's oo7): the sign-in says so and is not half kept
        v kc env
        v kc signin $new $server reflux
        v ssh "cd qa && bash in-session.sh env REFLUX_JELLYFIN_PASSWORD=reflux-test $new/bin/reflux jellyfin $server reflux 2>&1 | tail -n 5"
        v kc item none
        v ssh "cd qa && bash in-session.sh $new/bin/reflux sources 2>/dev/null" ;;
    whole)  # a sign-in the version before the fix kept whole (an encrypted keyring): the fixed version goes on using it
        v ssh 'rm -rf ~/.local/share/reflux'
        v reinstall old
        v kc signin $old $server reflux
        v kc item plain
        v reinstall new
        v dc launch "'after the upgrade'"
        v kc log "'asks to be signed in to again|keyring could not be read'" absent
        v dc stop
        v kc sources $new online
        play
        v kc signin $new $server reflux
        v kc item encoded
        v kc sources $new online ;;
    relock)  # after password: the same keyring under automatic login, locked; then a password login again, which opens it
        v auto-login
        v reboot
        v dc launch "'with the keyring locked'"
        v screenshot relock-launch
        v kc log "'keyring could not be read'"
        v kc log "'asks to be signed in to again'" absent
        v dc stop
        v password-login
        v login
        v dc launch "'with the keyring opened'"
        v kc log "'asks to be signed in to again|keyring could not be read'" absent
        v dc stop
        v kc item encoded
        v kc sources $new online
        play ;;
    esac
done
