#!/usr/bin/env bash
# Adds a release's Flatpak bundle to Reflux's signed Flatpak repository, a folder of static files that any HTTPS host can
# serve (docs/release/LINUX-PACKAGES.md, "The Flatpak repository"). Run by the developer, on the machine that has the key:
#
#   tools/packaging/linux/flatpak-repo.sh REPO BUNDLE URL KEY_ID [GPG_HOMEDIR]
#
# REPO    the repository folder, kept from release to release (made on first use); upload its whole contents to URL
# BUNDLE  reflux-<version>-linux-x86_64.flatpak of the release, verified first (SHA256SUMS, gh attestation verify)
# URL     the address REPO's contents are served at, https:
# KEY_ID  the repository's signing key; this script never makes a key
#
# Writes REPO/reflux.flatpakrepo and REPO/dev.rsxdevelops.reflux.flatpakref, which carry the public key, so installing
# from them verifies every later update against it.
set -euo pipefail

repo=$1
bundle=$2
url=${3%/}
key=$4
homedir=${5:-${GNUPGHOME:-$HOME/.gnupg}}
id=dev.rsxdevelops.reflux
case "$url" in
    https://*|http://127.0.0.1*|http://localhost*) ;;
    *) echo "the repository is served over https: $url" >&2; exit 1 ;;
esac
gpg --homedir "$homedir" --list-secret-keys "$key" >/dev/null 2>&1 || { echo "no secret key $key in $homedir" >&2; exit 1; }

[ -d "$repo/objects" ] || ostree init --mode=archive-z2 --repo="$repo"
sign=(--gpg-sign="$key" --gpg-homedir="$homedir")
flatpak build-import-bundle "${sign[@]}" "$repo" "$bundle"
flatpak build-update-repo "${sign[@]}" --title=Reflux --default-branch=stable --generate-static-deltas --prune --prune-depth=3 "$repo"

public=$(gpg --homedir "$homedir" --export "$key" | base64 | tr -d '\n')
cat > "$repo/reflux.flatpakrepo" <<REPOFILE
[Flatpak Repo]
Title=Reflux
Url=$url
Homepage=https://reflux.rsxdevelops.dev
DefaultBranch=stable
GPGKey=$public
REPOFILE
cat > "$repo/$id.flatpakref" <<REFFILE
[Flatpak Ref]
Name=$id
Branch=stable
Title=Reflux
Url=$url
SuggestRemoteName=reflux
Homepage=https://reflux.rsxdevelops.dev
RuntimeRepo=https://dl.flathub.org/repo/flathub.flatpakrepo
IsRuntime=false
GPGKey=$public
REFFILE
du -sh "$repo"
