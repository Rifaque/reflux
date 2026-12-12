#!/usr/bin/env bash
# Creates a disposable VirtualBox desktop VM for RC 1 Part 8's desktop qualification, from a distribution's official
# cloud image, with cloud-init: a user `tester` with passwordless sudo and an SSH key made for this run only. It never
# touches another VM. No password is set anywhere: the desktop logs `tester` in automatically, and SSH is by key.
#
#   tools/qa/rc-1-part-8-desktop/create-vm.sh <ubuntu-26.04|ubuntu-24.04|debian-13|fedora-45|arch> <work dir> <ssh port>
#
# Needs VirtualBox (VBoxManage) and Docker (for qemu-img and xorriso), and Git Bash or Linux. The work dir receives the
# image, the disk, the seed ISO, the key and the serial console log; delete the VM with destroy-vm.sh.
set -euo pipefail
distro=$1; work=$2; port=$3
vbox=${VBOXMANAGE:-"/c/Program Files/Oracle/VirtualBox/VBoxManage.exe"}
name="Reflux-P8-${distro}-disposable"
mkdir -p "$work"; cd "$work"
win() { if command -v cygpath >/dev/null; then cygpath -w "$1"; else printf '%s' "$1"; fi; }

sum=sha256sum
case "$distro" in
    ubuntu-26.04)
        base=https://cloud-images.ubuntu.com/releases/26.04/release
        image=ubuntu-26.04-server-cloudimg-amd64.img; sums=SHA256SUMS; ostype=Ubuntu_64 ;;
    ubuntu-24.04)
        base=https://cloud-images.ubuntu.com/releases/24.04/release
        image=ubuntu-24.04-server-cloudimg-amd64.img; sums=SHA256SUMS; ostype=Ubuntu_64 ;;
    debian-13)
        # Debian publishes SHA-512 sums only.
        base=https://cloud.debian.org/images/cloud/trixie/latest
        image=debian-13-generic-amd64.qcow2; sums=SHA512SUMS; sum=sha512sum; ostype=Debian_64 ;;
    fedora-45)
        base=https://download.fedoraproject.org/pub/fedora/linux/releases/45/Cloud/x86_64/images
        image=Fedora-Cloud-Base-Generic-45-1.4.x86_64.qcow2; sums=Fedora-Cloud-45-1.4-x86_64-CHECKSUM; ostype=Fedora_64 ;;
    arch)
        base=https://geo.mirror.pkgbuild.com/images/latest
        image=Arch-Linux-x86_64-cloudimg.qcow2; sums=Arch-Linux-x86_64-cloudimg.qcow2.SHA256; ostype=ArchLinux_64 ;;
    *) echo "unknown distribution: $distro" >&2; exit 2 ;;
esac

# The image, checked against the distribution's published SHA-256.
[ -f "$image" ] || curl -fsSL --retry 3 -o "$image" "$base/$image"
curl -fsSL --retry 3 -o "$sums" "$base/$sums"
want=$(grep -E "$image" "$sums" | grep -oE '[0-9a-f]{64,128}' | head -n 1)
have=$($sum "$image" | cut -d' ' -f1)
[ -n "$want" ] && [ "$want" = "$have" ] || { echo "checksum mismatch for $image: want $want, have $have" >&2; exit 1; }
echo "image $image ${sum%sum} $have (matches $sums)"

# The disk: qcow2 to VDI, grown to 25 GB (dynamically allocated; cloud-init grows the root file system).
rm -f disk.vdi
MSYS_NO_PATHCONV=1 docker run --rm -v "$(win "$work"):/w" alpine:3 sh -c \
    "apk add -q qemu-img >/dev/null && qemu-img convert -O vdi /w/$image /w/disk.vdi"
"$vbox" modifymedium disk "$(win "$work/disk.vdi")" --resize 25600 >/dev/null

# cloud-init: the user, the key, passwordless sudo. Nothing else; the desktop is installed over SSH (prepare-guest.sh).
rm -f id_ed25519 id_ed25519.pub; ssh-keygen -q -t ed25519 -N '' -C "reflux-p8-$distro" -f id_ed25519
mkdir -p seed
cat > seed/meta-data <<EOF
instance-id: $name
local-hostname: reflux-p8
EOF
cat > seed/user-data <<EOF
#cloud-config
users:
  - name: tester
    gecos: Reflux test user
    shell: /bin/bash
    sudo: ALL=(ALL) NOPASSWD:ALL
    lock_passwd: true
    ssh_authorized_keys:
      - $(cat id_ed25519.pub)
ssh_pwauth: false
growpart: {mode: auto, devices: ['/']}
EOF
rm -f seed.iso
MSYS_NO_PATHCONV=1 docker run --rm -v "$(win "$work"):/w" alpine:3 sh -c \
    "apk add -q xorriso >/dev/null && xorriso -as mkisofs -quiet -V cidata -J -r -o /w/seed.iso /w/seed"

# The VM: 4 vCPU, 6 GB, VMSVGA with 3D, NAT with SSH on 127.0.0.1:<port>, the serial console to a file.
"$vbox" createvm --name "$name" --ostype "$ostype" --register >/dev/null
# No sound card: on VirtualBox's null audio driver a playback never advances (the HDA pointer stays at 0), and with no card
# PipeWire offers its Dummy Output, which paces playback. The NAT reaches the host's loopback so the guest can use a
# throwaway Jellyfin published on 127.0.0.1 (VirtualBox 7 turns that off by default).
"$vbox" modifyvm "$name" --memory "${VM_MEMORY:-6144}" --cpus 4 --firmware bios --graphicscontroller vmsvga --vram 128 \
    --accelerate-3d on --audio-enabled off \
    --nic1 nat --nat-localhostreachable1 on --natpf1 "ssh,tcp,127.0.0.1,$port,,22" --uart1 0x3F8 4 --uart-mode1 file "$(win "$work/serial.log")" \
    --mouse usbtablet >/dev/null
"$vbox" storagectl "$name" --name SATA --add sata --portcount 2 >/dev/null
"$vbox" storageattach "$name" --storagectl SATA --port 0 --type hdd --medium "$(win "$work/disk.vdi")"
"$vbox" storageattach "$name" --storagectl SATA --port 1 --type dvddrive --medium "$(win "$work/seed.iso")"
"$vbox" startvm "$name" --type headless >/dev/null
echo "started $name; waiting for SSH on 127.0.0.1:$port"
for _ in $(seq 1 90); do
    if ssh -q -i id_ed25519 -o BatchMode=yes -o StrictHostKeyChecking=no -o UserKnownHostsFile=/dev/null \
        -o ConnectTimeout=5 -p "$port" tester@127.0.0.1 true 2>/dev/null; then echo "SSH ready"; exit 0; fi
    sleep 10
done
echo "SSH did not come up; see $work/serial.log" >&2; exit 1
