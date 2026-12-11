#!/usr/bin/env bash
# From the archive to the .deb, in a disposable Ubuntu container (RC 1 Part 8, Phase 8.7): a user who ran Reflux from
# the archive installs the package. The archive's Reflux has written a per-user menu entry; the packaged Reflux must
# remove it when it starts (it carries lib/installed-by-package), keep the user's data, and leave the package's entry
# the only one. Root inside the container only; nothing is installed on the host.
#
#   docker run --rm -v "$PWD:/src:ro" -v "$DIR:/p:ro" ubuntu:24.04 \
#       bash /src/tools/packaging/linux/archive-to-package.sh /p/reflux-<v>-linux-x64.tar.gz /p/reflux-<v>-linux-amd64.deb
set -u
archive=$1
deb=$2
apt-get -qq update && apt-get -qq install -y xvfb xauth libmpv2 >/dev/null 2>&1
useradd -m tester
run() { rm -f /home/tester/.local/share/reflux/reflux.log; runuser -u tester -- sh -c "cd ~ && timeout 60 xvfb-run -a -s '-screen 0 1280x800x24' $1 >/dev/null 2>&1 &"; for _ in $(seq 1 55); do grep -q "Hardware decoding (" /home/tester/.local/share/reflux/reflux.log 2>/dev/null && break; sleep 1; done; pkill -u tester -f Reflux; sleep 3; }
runuser -u tester -- tar -xzf "$archive" -C /home/tester
run "/home/tester/$(basename "$archive" .tar.gz)/bin/Reflux"
e=/home/tester/.local/share/applications/reflux.desktop
[ -f $e ] && echo "PASS archive Reflux wrote its per-user entry: $(grep ^Exec $e)" || echo "FAIL no per-user entry after the archive"
echo state > /home/tester/.local/share/reflux/marker
apt-get -qq install -y "$deb" >/dev/null 2>&1 && echo "PASS .deb installed beside the archive" || echo "FAIL .deb install"
run /opt/reflux/bin/Reflux
grep -q " started" /home/tester/.local/share/reflux/reflux.log && echo "PASS packaged Reflux started with the archive's data folder" || echo "FAIL packaged start"
[ -f $e ] && echo "FAIL per-user entry still there after the packaged Reflux started: $(grep ^Exec $e)" || echo "PASS the packaged Reflux removed the archive's per-user entry"
[ -f /home/tester/.local/share/reflux/marker ] && echo "PASS the user's data is kept"
ls /usr/share/applications/reflux.desktop >/dev/null && echo "PASS the package's entry is the only one"
