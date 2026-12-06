# vmrun.sh "<command for Win+R>" [wait seconds] [screenshot name]
V="/c/Program Files/Oracle/VirtualBox/VBoxManage.exe"; M=Reflux-QA-Windows-11; S="${QA_SCRATCH:?the folder screenshots are written to}"
"$V" controlvm $M keyboardputscancode e0 5b 13 93 e0 db; sleep 3; "$V" controlvm $M keyboardputstring "$1"; sleep 1; "$V" controlvm $M keyboardputscancode 1c 9c
sleep ${2:-5}; [ -n "$3" ] && "$V" controlvm $M screenshotpng "$S/$3.png"
