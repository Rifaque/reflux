#!/usr/bin/env bash
# Builds Reflux's Arch Linux package from the Linux archive (desktop/app/packaging/linux/arch/PKGBUILD), inside an Arch
# container. makepkg refuses to run as root, so the build runs as an unprivileged user made in the container:
#
#   docker run --rm -v "$PWD:/src:ro" -v "$OUT:/out" archlinux:latest \
#       bash /src/tools/packaging/linux/build-arch.sh /out/reflux-<version>-linux-x64.tar.gz /out
#
# Writes /out/reflux-<version>-linux-x86_64.pkg.tar.zst (and the PKGBUILD it was built from, as
# reflux-<version>-PKGBUILD, for review), and copies the archive's .release-info.json beside the package.
set -euo pipefail

archive=$1
out=$2
src=$(CDPATH='' cd -- "$(dirname -- "$0")/../../.." && pwd -P)
name=$(basename "$archive")
version=$(printf '%s' "$name" | sed -n 's/^reflux-\(.*\)-linux-x64\.tar\.gz$/\1/p')
[ -n "$version" ] || { echo "not a Reflux Linux archive: $name" >&2; exit 1; }
# pkgver allows no hyphen (PKGBUILD(5)); without it vercmp still sorts 1.0.0rc.1 before 1.0.0 (Phase 8.1 evidence).
pkgver=${version/-/}

if [ "$(id -u)" = "0" ]; then
    pacman -Sy --noconfirm --needed base-devel >/dev/null
    id builder >/dev/null 2>&1 || useradd -m builder
fi

work=$(mktemp -d)
cp "$archive" "$work/"
cp "$src/desktop/app/packaging/linux/deb/reflux.desktop" "$work/"
sed -e "s/@UPSTREAM_VERSION@/$version/" -e "s/@PACKAGE_VERSION@/$pkgver/" \
    -e "s/@ARCHIVE_SHA256@/$(sha256sum "$archive" | cut -d' ' -f1)/" \
    -e "s/@DESKTOP_SHA256@/$(sha256sum "$work/reflux.desktop" | cut -d' ' -f1)/" \
    "$src/desktop/app/packaging/linux/arch/PKGBUILD" > "$work/PKGBUILD"

export SOURCE_DATE_EPOCH=315532800
export PKGEXT=.pkg.tar.zst
if [ "$(id -u)" = "0" ]; then
    chown -R builder "$work"
    runuser -u builder -- env SOURCE_DATE_EPOCH="$SOURCE_DATE_EPOCH" PKGEXT="$PKGEXT" sh -c "cd '$work' && makepkg --nodeps --noconfirm --cleanbuild"
else
    (cd "$work" && makepkg --nodeps --noconfirm --cleanbuild)
fi

built=$(find "$work" -maxdepth 1 -name "reflux-$pkgver-*.pkg.tar.zst" | head -n 1)
target="$out/reflux-$version-linux-x86_64.pkg.tar.zst"
cp "$built" "$target"
cp "$work/PKGBUILD" "$out/reflux-$version-PKGBUILD"
if [ -f "$archive.release-info.json" ]; then cp "$archive.release-info.json" "$target.release-info.json"; fi
rm -rf "$work"
echo "packed $target"
