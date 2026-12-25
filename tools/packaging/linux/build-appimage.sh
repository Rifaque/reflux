#!/usr/bin/env bash
# Builds Reflux's AppImage from the Linux archive (docs/release/LINUX-PACKAGES.md, "Building"):
#
#   tools/packaging/linux/build-appimage.sh OUT/reflux-<version>-linux-x64.tar.gz OUT
#
# With `setup` as a third word it makes Reflux Setup instead, OUT/reflux-<version>-linux-x64-setup.AppImage: the same image,
# started as the installer (docs/release/LINUX-SETUP.md).
#
# Writes OUT/reflux-<version>-linux-x86_64.AppImage and copies the archive's .release-info.json beside it. Needs
# mksquashfs (squashfs-tools), python3 and curl. The archive is the only payload, unchanged in the image's reflux/;
# libmpv and FFmpeg are not in it: Reflux loads the system's, as from the archive.
#
# An AppImage is the type 2 runtime with a squashfs image appended. The runtime is the AppImage project's static one
# (it needs no libfuse2 on the user's system), pinned by release and SHA-256 below; REFLUX_APPIMAGE_RUNTIME names a
# copy already downloaded, which is held to the same digest. appimagetool is not used: it would add only a second
# download for the same concatenation.
set -euo pipefail

RUNTIME_RELEASE=20251108
RUNTIME_SHA256=2fca8b443c92510f1483a883f60061ad09b46b978b2631c807cd873a47ec260d
RUNTIME_URL="https://github.com/AppImage/type2-runtime/releases/download/$RUNTIME_RELEASE/runtime-x86_64"

archive=$1
out=$2
flavour=${3:-portable}
case "$flavour" in
    portable) suffix=linux-x86_64 run=appimage ;;
    setup) suffix=linux-x64-setup run=setup ;;
    *) echo "portable or setup" >&2; exit 2 ;;
esac
src=$(CDPATH='' cd -- "$(dirname -- "$0")/../../.." && pwd -P)
name=$(basename "$archive")
version=$(printf '%s' "$name" | sed -n 's/^reflux-\(.*\)-linux-x64\.tar\.gz$/\1/p')
[ -n "$version" ] || { echo "not a Reflux Linux archive: $name" >&2; exit 1; }
# File times in the image: never later than this, so the same archive gives the same bytes.
export SOURCE_DATE_EPOCH=${SOURCE_DATE_EPOCH:-315532800}
umask 022

work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
runtime=${REFLUX_APPIMAGE_RUNTIME:-}
if [ -z "$runtime" ]; then
    runtime="$work/runtime-x86_64"
    curl -fsSL --retry 3 -o "$runtime" "$RUNTIME_URL"
fi
printf '%s  %s\n' "$RUNTIME_SHA256" "$runtime" | sha256sum -c --quiet || { echo "the AppImage runtime is not the pinned one" >&2; exit 1; }

app="$work/AppDir"
mkdir -p "$app/reflux" "$app/usr"
tar -xzf "$archive" -C "$app/reflux" --strip-components=1
python3 -I "$src/tools/packaging/linux/portable_metadata.py" "$archive" "$app/usr"
tr -d '\r' < "$src/desktop/app/packaging/linux/$run/AppRun" > "$app/AppRun"
chmod 0755 "$app/AppRun"
# What an AppImage carries at its root: its desktop entry, its icon by the entry's name, and .DirIcon.
cp "$app/usr/share/applications/dev.rsxdevelops.reflux.desktop" "$app/"
if [ "$flavour" = setup ]; then
    # What a file manager or an AppImage tool shows of the file: that it is the installer.
    sed -i -e 's/^Name=.*/Name=Reflux Setup/' -e 's/^GenericName=.*/GenericName=Installer/' -e 's/^Comment=.*/Comment=Install Reflux/' "$app/dev.rsxdevelops.reflux.desktop"
fi
icon=$(find "$app/usr/share/icons" -name dev.rsxdevelops.reflux.png)
cp "$icon" "$app/dev.rsxdevelops.reflux.png"
ln -s dev.rsxdevelops.reflux.png "$app/.DirIcon"
# The older file name of the metainfo is the one AppImage's own tools look for.
cp "$app/usr/share/metainfo/dev.rsxdevelops.reflux.metainfo.xml" "$app/usr/share/metainfo/dev.rsxdevelops.reflux.appdata.xml"
mkdir -p "$app/usr/share/licenses/appimage-runtime"
tr -d '\r' < "$src/desktop/app/packaging/linux/appimage/RUNTIME-NOTICE.txt" > "$app/usr/share/licenses/appimage-runtime/NOTICE.txt"
find "$app" -type d -exec chmod 0755 {} +

image="$work/image.squashfs"
mksquashfs "$app" "$image" -noappend -all-root -no-xattrs -no-progress -quiet -comp zstd -Xcompression-level 19 >/dev/null
target="$out/reflux-$version-$suffix.AppImage"
cat "$runtime" "$image" > "$target"
chmod 0755 "$target"
if [ -f "$archive.release-info.json" ]; then cp "$archive.release-info.json" "$target.release-info.json"; fi
echo "packed $target"
