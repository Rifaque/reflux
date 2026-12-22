#!/usr/bin/env bash
# Builds Reflux's Flatpak from the Linux archive (desktop/app/packaging/linux/flatpak; docs/release/LINUX-PACKAGES.md):
#
#   tools/packaging/linux/build-flatpak.sh OUT/reflux-<version>-linux-x64.tar.gz OUT
#
# Writes OUT/reflux-<version>-linux-x86_64.flatpak (a single-file bundle), OUT/reflux-<version>-flatpak-libmpv-source.tar.xz
# (the sources of what the manifest compiles, with the manifest), and copies the archive's .release-info.json beside the
# bundle. Needs flatpak, flatpak-builder, python3 and the runtime and SDK the manifest names, from Flathub:
#
#   flatpak --user remote-add --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
#   REFLUX_FLATPAK_INSTALL_DEPS=1 tools/packaging/linux/build-flatpak.sh ...   # installs them, for the user
#
# Settings: REFLUX_FLATPAK_WORK (kept between runs: downloads, build cache and the OSTree repository; default a temporary
# folder), REFLUX_FLATPAK_JOBS (default 3), REFLUX_FLATPAK_BUILDER_ARGS (e.g. --disable-rofiles-fuse in a container).
#
# The application is the archive's folder, unchanged. libass, libplacebo and mpv are compiled from the archives the
# manifest pins by SHA-256 (the versions of tools/libmpv/sources.txt); FFmpeg is the runtime's own, with the codec
# extension Flathub installs for it, and is not in the bundle.
set -euo pipefail

archive=$(CDPATH='' cd -- "$(dirname -- "$1")" && pwd -P)/$(basename "$1")
out=$(CDPATH='' cd -- "$2" && pwd -P)
src=$(CDPATH='' cd -- "$(dirname -- "$0")/../../.." && pwd -P)
name=$(basename "$archive")
version=$(printf '%s' "$name" | sed -n 's/^reflux-\(.*\)-linux-x64\.tar\.gz$/\1/p')
[ -n "$version" ] || { echo "not a Reflux Linux archive: $name" >&2; exit 1; }
id=dev.rsxdevelops.reflux
branch=stable
export SOURCE_DATE_EPOCH=${SOURCE_DATE_EPOCH:-315532800}

temporary=
work=${REFLUX_FLATPAK_WORK:-}
if [ -z "$work" ]; then work=$(mktemp -d); temporary=$work; fi
trap '[ -z "$temporary" ] || rm -rf -- "$temporary"' EXIT
mkdir -p "$work/recipe"
work=$(CDPATH='' cd -- "$work" && pwd -P)
recipe="$work/recipe"
rm -rf -- "$recipe/metadata"
for file in "$id.json" reflux-portal-chooser.c; do
    tr -d '\r' < "$src/desktop/app/packaging/linux/flatpak/$file" > "$recipe/$file"
done
cp "$archive" "$recipe/reflux-linux-x64.tar.gz"
python3 -I "$src/tools/packaging/linux/portable_metadata.py" "$archive" "$recipe/metadata"

deps=()
[ -z "${REFLUX_FLATPAK_INSTALL_DEPS:-}" ] || deps=(--user --install-deps-from=flathub)
# shellcheck disable=SC2086 # the extra arguments are words
flatpak-builder "${deps[@]}" --force-clean --jobs="${REFLUX_FLATPAK_JOBS:-3}" --default-branch="$branch" \
    --override-source-date-epoch="$SOURCE_DATE_EPOCH" --state-dir="$work/state" --repo="$work/repo" \
    ${REFLUX_FLATPAK_BUILDER_ARGS:-} "$work/build" "$recipe/$id.json"

target="$out/reflux-$version-linux-x86_64.flatpak"
flatpak build-bundle --runtime-repo=https://dl.flathub.org/repo/flathub.flatpakrepo "$work/repo" "$target" "$id" "$branch"

# The corresponding source of what was compiled: each pinned archive as downloaded, the manifest and the chooser.
bundle="$work/source/reflux-flatpak-libmpv-source"
rm -rf -- "$work/source"
mkdir -p "$bundle/archives"
python3 -I "$src/tools/packaging/linux/flatpak_sources.py" "$recipe/$id.json" "$work/state/downloads" "$bundle/archives"
cp "$recipe/$id.json" "$recipe/reflux-portal-chooser.c" "$bundle/"
find "$bundle" -type d -exec chmod 0755 {} + && find "$bundle" -type f -exec chmod 0644 {} +
tar --sort=name --mtime=@315532800 --owner=0 --group=0 --numeric-owner -C "$work/source" -cJf \
    "$out/reflux-$version-flatpak-libmpv-source.tar.xz" reflux-flatpak-libmpv-source

if [ -f "$archive.release-info.json" ]; then
    cp "$archive.release-info.json" "$target.release-info.json"
    cp "$archive.release-info.json" "$out/reflux-$version-flatpak-libmpv-source.tar.xz.release-info.json"
fi
echo "packed $target"
