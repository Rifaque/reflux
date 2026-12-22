#!/usr/bin/env bash
# Installs tools/ci/linux-packages.txt on a hosted Ubuntu runner. The runner's mirror at times lets a connection stand without
# data for a minute and more (runs 51090399045 and 51098574998: ten minutes were not enough). A connection that stands is given
# up after 15 seconds and asked for again, and a whole attempt after four minutes; what was already fetched is kept.
set -euo pipefail
list="$(dirname "$0")/linux-packages.txt"
apt=(sudo timeout --kill-after=10 240 apt-get -o Acquire::Retries=5 -o Acquire::http::Timeout=15 -o Acquire::https::Timeout=15)
mapfile -t packages < <(grep -v '^[[:space:]]*\(#\|$\)' "$list")
for attempt in 1 2 3; do
  if "${apt[@]}" update && "${apt[@]}" install -y --no-install-recommends "${packages[@]}"; then exit 0; fi
  echo "attempt $attempt did not finish" >&2
  sudo dpkg --configure -a || true
done
exit 1
