#!/usr/bin/env bash
# Powers off and deletes a disposable VM made by create-vm.sh, with its disk. Refuses any VM whose name does not end
# in "-disposable", so it can never remove a QA VM.
#
#   tools/qa/rc-1-part-8-desktop/destroy-vm.sh <ubuntu-26.04|ubuntu-24.04|debian-13|fedora-45|arch>
set -euo pipefail
vbox=${VBOXMANAGE:-"/c/Program Files/Oracle/VirtualBox/VBoxManage.exe"}
name="Reflux-P8-$1-disposable"
case "$name" in *-disposable) ;; *) echo "refusing: $name" >&2; exit 2 ;; esac
"$vbox" controlvm "$name" poweroff >/dev/null 2>&1 || true
sleep 3
"$vbox" unregistervm "$name" --delete
echo "deleted $name"
