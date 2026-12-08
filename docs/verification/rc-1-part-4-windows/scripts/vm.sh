#!/bin/bash
# Host side: drives Reflux-QA-Windows-11 through VirtualBox only (keystrokes into the VM, the VM's own screen), never the
# host's desktop.
#   vm.sh run "<command for Win+R>" [wait seconds]   types Win+R, the command, Enter
#   vm.sh keys <scancodes...>                         raw scancodes (make and break), e.g. 1c 9c for Enter
#   vm.sh text "<string>"                             types a string
#   vm.sh shot <name>                                 saves the VM's screen as $QA_SHOTS/<name>.png
set -eu
V="/c/Program Files/Oracle/VirtualBox/VBoxManage.exe"; M=Reflux-QA-Windows-11
case "$1" in
  run)  "$V" controlvm $M keyboardputscancode e0 5b 13 93 e0 db; sleep 3
        "$V" controlvm $M keyboardputstring "$2"; sleep 1; "$V" controlvm $M keyboardputscancode 1c 9c; sleep "${3:-5}" ;;
  keys) shift; "$V" controlvm $M keyboardputscancode "$@" ;;
  text) "$V" controlvm $M keyboardputstring "$2" ;;
  shot) "$V" controlvm $M screenshotpng "${QA_SHOTS:?folder for screenshots}/$2.png" ;;
  *) echo "usage: vm.sh run|keys|text|shot ..." >&2; exit 2 ;;
esac
