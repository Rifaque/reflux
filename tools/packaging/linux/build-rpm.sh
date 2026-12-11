#!/usr/bin/env bash
# Builds Reflux's RPM from the Linux archive (desktop/app/packaging/linux/rpm/reflux.spec), inside a Fedora container:
#
#   docker run --rm -v "$PWD:/src:ro" -v "$OUT:/out" fedora:45 \
#       bash /src/tools/packaging/linux/build-rpm.sh /out/reflux-<version>-linux-x64.tar.gz /out
#
# Writes /out/reflux-<version>-linux-x86_64.rpm, and copies the archive's .release-info.json beside it, so release.py
# knows which commit it is from. The archive is the only payload: nothing is rebuilt.
set -euo pipefail

archive=$1
out=$2
src=$(CDPATH='' cd -- "$(dirname -- "$0")/../../.." && pwd -P)
name=$(basename "$archive")
version=$(printf '%s' "$name" | sed -n 's/^reflux-\(.*\)-linux-x64\.tar\.gz$/\1/p')
[ -n "$version" ] || { echo "not a Reflux Linux archive: $name" >&2; exit 1; }
# RPM sorts a pre-release with ~ (docs/release/VERSIONING.md, "Desktop package versions"): 1.0.0-rc.1 is 1.0.0~rc.1.
rpm_version=${version/-/\~}

if ! command -v rpmbuild >/dev/null || ! command -v desktop-file-validate >/dev/null; then
    dnf -q -y install rpm-build desktop-file-utils >/dev/null
fi

top=$(mktemp -d)
mkdir -p "$top"/{SOURCES,SPECS,BUILD,RPMS,SRPMS}
cp "$archive" "$top/SOURCES/"
cp "$src/desktop/app/packaging/linux/deb/reflux.desktop" "$top/SOURCES/"
cp "$src/desktop/app/packaging/linux/rpm/reflux.spec" "$top/SPECS/"

# The bundled runtime's own libraries, by basename: neither required from nor provided to the system.
private=$(tar -tzf "$archive" | sed -n 's|.*/\(lib[^/]*\)\.so$|\1|p' | sort -u | paste -sd'|' -)
[ -n "$private" ] || { echo "no bundled libraries found in $name" >&2; exit 1; }

# A fixed build time, from the archive's own entries (1980-01-01), so the same archive gives the same package metadata.
export SOURCE_DATE_EPOCH=315532800
rpmbuild -bb --quiet \
    --define "_topdir $top" \
    --define "reflux_version $rpm_version" \
    --define "reflux_upstream $version" \
    --define "reflux_archive $name" \
    --define "reflux_private $private" \
    --define "use_source_date_epoch_as_buildtime 1" \
    --define "clamp_mtime_to_source_date_epoch 1" \
    "$top/SPECS/reflux.spec"

built=$(find "$top/RPMS" -name '*.rpm' | head -n 1)
target="$out/reflux-$version-linux-x86_64.rpm"
cp "$built" "$target"
if [ -f "$archive.release-info.json" ]; then cp "$archive.release-info.json" "$target.release-info.json"; fi
rm -rf "$top"
echo "packed $target"
