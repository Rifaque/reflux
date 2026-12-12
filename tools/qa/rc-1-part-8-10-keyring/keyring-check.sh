#!/usr/bin/env bash
# RC 1 Part 8.10: the keyring checks for B-171 and B-172, run as `tester` over SSH inside a disposable VM made by
# tools/qa/rc-1-part-8-desktop/create-vm.sh and prepare-guest.sh, with a desktop session logged in on the VM's screen.
# One step per call, so that the packaged Reflux (desktop-check.sh) and the screen can come between them. Every line it
# prints is PASS, FAIL, INFO or SKIP. No secret is printed: an item is described by its length, its form and its lines.
#
#   bash keyring-check.sh env
#   bash keyring-check.sh unencrypted          (the keyring GNOME Keyring makes when its prompt is given an empty password)
#   bash keyring-check.sh item <encoded|plain|any|none>
#   bash keyring-check.sh signin <cli dir> <server> <user>     (password in REFLUX_JELLYFIN_PASSWORD)
#   bash keyring-check.sh sources <cli dir> <expected state>    (online | sign in again | offline)
#   bash keyring-check.sh play <cli dir> <title> <seconds>
#   bash keyring-check.sh log <pattern> [absent]
#   bash keyring-check.sh lock | unlock-empty
#   bash keyring-check.sh fresh                (no keyring at all, as in a new account: GNOME asks for a password)
#   bash keyring-check.sh encrypted | unlock   (a Login keyring with the throwaway password "reflux-test", and opening it)
set -uo pipefail
step=$1; shift
here=$(cd "$(dirname "$0")" && pwd)
ses() { bash "$here/in-session.sh" "$@"; }
log=$HOME/.local/share/reflux/reflux.log
pass() { echo "PASS $*"; }
fail() { echo "FAIL $*"; }
info() { echo "INFO $*"; }
keyrings=$HOME/.local/share/keyrings

# Each Reflux item: its length, whether it is the one-line encoded form, and how many lines it has. Never the value.
describe() {  # secret-tool prints an item's attributes on stderr and its secret on stdout: only the former is kept
    ses secret-tool search --all --unlock application reflux 2>&1 >/dev/null | awk '/^attribute.entry = /{print $3}' | while read -r entry; do
        value=$(ses secret-tool lookup application reflux entry "$entry" 2>/dev/null; printf x); value=${value%x}
        case "$value" in reflux-b64:v1:*) form=encoded ;; '') form=empty ;; *) form=plain ;; esac
        echo "$form ${#value} $(printf '%s' "$value" | awk 'END{print NR}')"
    done
}

case "$step" in
env)
    info "distribution: $(. /etc/os-release; echo "$PRETTY_NAME")"
    owner=$(ses busctl --user status org.freedesktop.secrets 2>/dev/null | grep -E '^(Comm|Exe)=' | tr '\n' ' ')
    info "Secret Service: ${owner:-none}"
    for p in gnome-keyring oo7-daemon oo7 libsecret libsecret-1-0 libsecret-tools kwalletmanager; do
        v=$( (dpkg-query -W -f='${Version}' "$p" || rpm -q --qf '%{VERSION}-%{RELEASE}' "$p" || pacman -Q "$p" | cut -d' ' -f2) 2>/dev/null | grep -v 'not installed' | head -n 1)
        [ -n "$v" ] && info "package $p $v"
    done
    info "keyring files: $(ls "$keyrings" 2>/dev/null | tr '\n' ' ')"
    info "default collection: $(ses busctl --user call org.freedesktop.secrets /org/freedesktop/secrets org.freedesktop.Secret.Service ReadAlias s default 2>&1 | head -c 200)"
    ;;
unencrypted)
    # GNOME Keyring writes this file when its new-keyring prompt is answered with an empty password; written here so that
    # every distribution starts from the same keyring. The daemon is restarted so that it reads it, as at the next login.
    rm -rf "$keyrings"; mkdir -p "$keyrings"
    printf '[keyring]\ndisplay-name=Default keyring\nctime=0\nmtime=0\nlock-on-idle=false\nlock-after=false\n' > "$keyrings/Default_keyring.keyring"
    printf 'Default_keyring' > "$keyrings/default"
    pkill -u "$(id -u)" -x gnome-keyring-d; sleep 2
    ses gnome-keyring-daemon --start --components=secrets >/dev/null 2>&1 || true
    sleep 2
    if ses secret-tool search --all application reflux-probe >/dev/null 2>&1 || [ $? = 1 ]; then pass "an unencrypted default keyring, and a Secret Service answering"; else fail "Secret Service not answering"; fi
    ;;
item)
    want=$1; items=$(describe)
    n=$(printf '%s' "$items" | grep -c . || true)
    printf '%s\n' "$items" | grep . | while read -r form len lines; do info "Reflux item: $form, $len bytes, $lines line(s)"; done
    case "$want" in
        none) if [ "$n" = 0 ]; then pass "no Reflux item in the keyring"; else fail "$n Reflux item(s) in the keyring"; fi ;;
        any) if [ "$n" -ge 1 ]; then pass "$n Reflux item(s) in the keyring"; else fail "no Reflux item"; fi ;;
        *) if [ "$n" -ge 1 ] && ! printf '%s\n' "$items" | grep -v -q "^$want "; then pass "every Reflux item is $want ($n)"; else fail "not every Reflux item is $want"; fi ;;
    esac
    ;;
signin)
    cli=$1; server=$2; user=$3
    out=$(ses env REFLUX_JELLYFIN_PASSWORD="${REFLUX_JELLYFIN_PASSWORD:?}" "$cli/bin/reflux" jellyfin "$server" "$user" 2>&1); rc=$?
    printf '%s\n' "$out" | grep -E '^(Connected|Could not|That account|.*: (complete|partial|unavailable))' | sed 's/^/INFO cli: /'
    if [ $rc = 0 ]; then pass "signed in through $(basename "$cli")"; else fail "sign-in through $(basename "$cli") (exit $rc)"; fi
    ;;
sources)
    cli=$1; want=$2
    out=$(ses "$cli/bin/reflux" sources 2>/dev/null)
    printf '%s\n' "$out" | sed 's/^/INFO cli: /'
    if printf '%s\n' "$out" | grep -q "jellyfin, $want\]"; then pass "the Jellyfin source is listed as $want"; else fail "the Jellyfin source is not listed as $want"; fi
    ;;
play)
    cli=$1; title=$2; seconds=$3
    out=$(ses timeout "$seconds" "$cli/bin/reflux" play "$title" 2>&1); rc=$?
    printf '%s\n' "$out" | grep -E '^(Playing|Playback error|No playable|Nothing)' | sed 's/^/INFO cli: /'
    if [ $rc = 124 ] && printf '%s\n' "$out" | grep -q '^Playing' && ! printf '%s\n' "$out" | grep -q 'Playback error'; then
        pass "played \"$title\" for $seconds s without an error (the server's session list is checked from the host)"
    else fail "play \"$title\" (exit $rc)"; fi
    ;;
log)
    pattern=$1; absent=${2:-}
    if grep -q -E "$pattern" "$log" 2>/dev/null; then
        grep -E "$pattern" "$log" | sed -E 's/^[0-9TZ:.-]+ +/INFO log: /' | cut -c1-300 | head -n 5
        if [ -n "$absent" ]; then fail "the log has: $pattern"; else pass "the log has: $pattern"; fi
    else
        if [ -n "$absent" ]; then pass "the log does not have: $pattern"; else fail "the log does not have: $pattern"; fi
    fi
    ;;
lock)
    if ses secret-tool lock --collection=/org/freedesktop/secrets/aliases/default >/dev/null 2>&1; then pass "default collection locked"; else fail "could not lock the default collection"; fi
    ;;
unlock-empty)
    # An unencrypted keyring unlocks without a password: restarting the daemon reads it again, unlocked.
    pkill -u "$(id -u)" -x gnome-keyring-d; sleep 2
    ses gnome-keyring-daemon --start --components=secrets >/dev/null 2>&1 || true; sleep 2
    pass "keyring daemon restarted"
    ;;
fresh)
    rm -rf "$keyrings"; mkdir -p "$keyrings"
    pkill -u "$(id -u)" -x gnome-keyring-d; sleep 2
    ses gnome-keyring-daemon --start --components=secrets >/dev/null 2>&1 || true; sleep 2
    pass "no keyring files: $(ls "$keyrings" | wc -l)"
    ;;
encrypted)
    rm -rf "$keyrings"; mkdir -p "$keyrings"
    pkill -u "$(id -u)" -x gnome-keyring-d; sleep 2
    printf reflux-test | ses gnome-keyring-daemon --daemonize --unlock --components=secrets >/dev/null 2>&1; sleep 2
    printf login > "$keyrings/default"
    if [ -s "$keyrings/login.keyring" ]; then pass "an encrypted Login keyring, unlocked"; else fail "no encrypted Login keyring"; fi
    ;;
unlock)
    pkill -u "$(id -u)" -x gnome-keyring-d; sleep 2
    printf reflux-test | ses gnome-keyring-daemon --daemonize --unlock --components=secrets >/dev/null 2>&1; sleep 2
    if ses busctl --user get-property org.freedesktop.secrets /org/freedesktop/secrets/collection/login org.freedesktop.Secret.Collection Locked 2>&1 | grep -q false; then pass "the Login keyring is open"; else fail "the Login keyring is still locked"; fi
    ;;
*) echo "unknown step $step" >&2; exit 2 ;;
esac
