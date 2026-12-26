#!/bin/sh
# Installs Reflux, updates it, repairs it, or removes it, in a terminal:
#
#   curl -fsSL https://reflux.rsxdevelops.dev/install.sh | sh
#   wget -qO- https://reflux.rsxdevelops.dev/install.sh | sh      where there is no curl, as on Ubuntu
#   curl -fsSL https://reflux.rsxdevelops.dev/install.sh | sh -s -- --help
#
# This script only fetches Reflux Setup from Reflux's own release, checks that it is the file that was published, and
# starts it here in the terminal. What is installed already, and what is done about it, is Reflux Setup's own work: the
# same program that opens as a window. Nothing runs as root; only installing for everyone asks for a password.
# Source: https://github.com/Rifaque/reflux/blob/main/tools/install/install.sh
# The website's build writes the values below from the published release (docs/release/WEBSITE.md, "The install commands").

# All of it is in one function, called on the last line: a script that was cut off on its way does nothing.
reflux_install() {
    version='@VERSION@'
    name='@LINUX_NAME@'
    url='@LINUX_URL@'
    size='@LINUX_SIZE@'
    sha256='@LINUX_SHA256@'

    set -u
    umask 022
    stop() { printf 'Reflux: %s\n' "$1" >&2; exit 1; }

    [ "$(uname -s)" = Linux ] || stop "this is the command for Linux. For other systems see https://reflux.rsxdevelops.dev/download"
    machine=$(uname -m)
    [ "$machine" = x86_64 ] || stop "Reflux for Linux is for 64-bit Intel and AMD computers (x86_64); this one is $machine."
    [ "$(id -u)" != 0 ] || stop "Reflux Setup installs for one person and must not run as root. Run this as yourself, without sudo."
    [ -e /lib64/ld-linux-x86-64.so.2 ] || stop "Reflux needs a Linux with glibc at its usual place. Alpine and other musl systems, and NixOS as it comes, have none."
    [ -n "${HOME:-}" ] || stop "HOME is not set, so there is no place to install to."

    # The questions are answered at the terminal, not from the pipe this script came through.
    input=/dev/null
    if [ -t 1 ] && (: </dev/tty) 2>/dev/null; then input=/dev/tty; fi

    # The Reflux that is installed can remove itself, without a download or a network.
    installed="$HOME/.local/opt/reflux/bin/Reflux"
    case " $* " in
        *" --uninstall "*) if [ -x "$installed" ] && "$installed" --setup --status </dev/null >/dev/null 2>&1; then "$installed" --setup --terminal "$@" <"$input"; return $?; fi ;;
    esac

    for tool in sha256sum mktemp; do command -v "$tool" >/dev/null 2>&1 || stop "$tool is needed and is not installed."; done
    command -v curl >/dev/null 2>&1 || command -v wget >/dev/null 2>&1 || stop "curl or wget is needed, and neither is installed."

    cache=${XDG_CACHE_HOME:-$HOME/.cache}
    mkdir -p -- "$cache" || stop "$cache can't be written to."
    # What an earlier run left, had the computer stopped in the middle of it.
    find "$cache" -maxdepth 1 -type d -name 'reflux-install.*' -mmin +720 -exec rm -rf -- {} + 2>/dev/null
    work=$(mktemp -d "$cache/reflux-install.XXXXXX") || stop "$cache can't be written to."
    trap 'rm -rf -- "$work"' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM HUP

    printf 'Reflux %s, from %s\n' "$version" "$url"
    printf 'Downloading Reflux Setup (%s MB)\n' "$((size / 1048576))"
    case $url in https:*) ;; *) stop "the download has to come over HTTPS. Nothing was changed." ;; esac
    if command -v curl >/dev/null 2>&1; then
        if [ -t 2 ]; then show=--progress-bar; else show=--silent; fi
        # HTTPS only, wherever the download is sent on to.
        curl --fail --location --show-error "$show" --retry 3 --connect-timeout 20 --proto '=https' --proto-redir '=https' --output "$work/$name" -- "$url"
    else
        # wget cannot be held to HTTPS where it is sent on to; what arrives is held to its SHA-256 below, either way.
        wget -q --tries=3 --timeout=20 -O "$work/$name" -- "$url"
    fi || stop "the download did not finish. Check your connection and run the command again. Nothing was changed."
    printf '%s  %s\n' "$sha256" "$work/$name" | sha256sum -c - >/dev/null 2>&1 \
        || stop "the file that arrived is not the one Reflux published, so it was not opened (its SHA-256 differs). Nothing was changed. Run the command again; if this stays, tell us: https://reflux.rsxdevelops.dev/support"
    printf 'Checked: it is the published file (SHA-256).\n'
    chmod +x "$work/$name"

    # Unpacked in the folder above, so that it needs neither FUSE nor a /tmp that programs may be started from.
    TMPDIR=$work APPIMAGE_EXTRACT_AND_RUN=1 "$work/$name" --terminal "$@" <"$input"
}

reflux_install "$@"
