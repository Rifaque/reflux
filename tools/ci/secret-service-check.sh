#!/usr/bin/env bash
# B-171: source connections through the real secret-tool and a real GNOME Keyring, across a restart of the keyring, for an
# encrypted keyring and for an unencrypted one (what GNOME Keyring makes when its new-keyring prompt is given an empty
# password, and what kept only the first line of a connection). Each keyring is a throwaway one on a private D-Bus
# session, in a directory of its own: the machine's own keyring, if it has one, is never touched.
#
# Needs gnome-keyring, libsecret-tools and dbus-x11 (CI installs them; see .github/workflows/ci.yml). Run from the
# repository's root:  tools/ci/secret-service-check.sh
set -euo pipefail

for kind in encrypted plain; do
    work=$(mktemp -d)
    (
        export XDG_DATA_HOME="$work/data" XDG_RUNTIME_DIR="$work/run" REFLUX_SECRET_SERVICE_KEYRING="$kind"
        export REFLUX_SECRET_SERVICE_DATA="$work/reflux"
        mkdir -p -m 700 "$XDG_RUNTIME_DIR"
        mkdir -p "$XDG_DATA_HOME/keyrings" "$REFLUX_SECRET_SERVICE_DATA"
        eval "$(dbus-launch --sh-syntax)"
        # shellcheck disable=SC2064 # the bus is this subshell's, known now
        trap "kill $DBUS_SESSION_BUS_PID 2>/dev/null || true" EXIT
        if [ "$kind" = plain ]; then
            printf '[keyring]\ndisplay-name=Default keyring\nctime=0\nmtime=0\nlock-on-idle=false\nlock-after=false\n' \
                > "$XDG_DATA_HOME/keyrings/Default_keyring.keyring"
            printf 'Default_keyring' > "$XDG_DATA_HOME/keyrings/default"
        fi
        start() {
            # An encrypted login keyring is made, and then unlocked, with a password that exists only here.
            if [ "$kind" = plain ]; then output=$(gnome-keyring-daemon --daemonize --components=secrets)
            else output=$(printf 'throwaway-ci-keyring' | gnome-keyring-daemon --daemonize --unlock --components=secrets); fi
            eval "$output"
            sleep 1
        }
        run() {
            echo "== $kind keyring: phase $1"
            REFLUX_SECRET_SERVICE_TEST="$1" ./gradlew --no-daemon --console=plain :desktop:engine:test \
                --tests dev.reflux.desktop.engine.SecretServiceLiveTest --rerun -Preflux.android=false
            # It skips itself without the variable: a pass is only a pass if it ran.
            result=desktop/engine/build/test-results/test/TEST-dev.reflux.desktop.engine.SecretServiceLiveTest.xml
            grep -q 'tests="1" skipped="0" failures="0" errors="0"' "$result" || { echo "SecretServiceLiveTest did not run and pass"; exit 1; }
        }
        start
        run store
        # The next login: the daemon reads its keyring file again.
        pkill -u "$(id -u)" -x gnome-keyring-d || true
        sleep 1
        if [ "$kind" = encrypted ]; then
            # An automatic login: the keyring is there, and nothing has unlocked it.
            eval "$(gnome-keyring-daemon --daemonize --components=secrets)"
            sleep 1
            run locked
            pkill -u "$(id -u)" -x gnome-keyring-d || true
            sleep 1
        fi
        start
        run read
    )
    rm -rf "$work"
done
echo "Secret Service round trip: encrypted and unencrypted keyrings PASS"
