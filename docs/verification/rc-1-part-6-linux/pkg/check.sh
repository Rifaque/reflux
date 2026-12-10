#!/bin/bash
# The qualification .deb (built at 1.0.0-rc.1 for this check only): static checks, then Beta 3's payload and this one
# launched on the real session (:0, authorised) on one throwaway home, as an upgrade would leave the data. No root here.
R=$HOME/.cache/reflux-part6/runs; O=$R/pkg2; mkdir -p $O; cd ~/Development/reflux
NEW=$(ls -t $(find desktop/app/build -name 'reflux-1.0.0-rc.1-linux-amd64.deb') | head -1)
OLD=$HOME/reflux-part3/94b14f4/reflux-0.9.0-beta.3-linux-amd64.deb
{ echo "new: $NEW"; echo "old: $OLD (RC 1 Part 3's 0.9.0~beta.3 build at 94b14f4)"; sha256sum $NEW $OLD | sed "s#$HOME#~#"; } > $O/result.txt
dpkg-deb -I $NEW > $O/info.txt; dpkg-deb -c $NEW | awk '{print $1, $3, $6}' > $O/contents.txt
dpkg --compare-versions 0.9.0~beta.3 lt 1.0.0~rc.1 && echo "version order: 0.9.0~beta.3 < 1.0.0~rc.1" >> $O/result.txt
grep -E "^ (Package|Version|Depends|Architecture|Installed-Size):" $O/info.txt >> $O/result.txt
lintian --no-tag-display-limit $NEW > $O/lintian.txt 2>&1; echo "lintian exit $?, $(grep -c '^E:' $O/lintian.txt) errors, $(grep -c '^W:' $O/lintian.txt) warnings" >> $O/result.txt
rm -rf $O/x-new $O/x-old; mkdir -p $O/x-new $O/x-old; dpkg-deb -x $NEW $O/x-new; dpkg-deb -x $OLD $O/x-old
desktop-file-validate $O/x-new/opt/reflux/lib/share/applications/reflux.desktop > $O/desktop-validate.txt 2>&1; echo "desktop-file-validate exit $? ($(wc -l < $O/desktop-validate.txt) lines)" >> $O/result.txt
cp $O/x-new/opt/reflux/lib/share/applications/reflux.desktop $O/reflux.desktop.txt
for s in preinst postinst prerm postrm; do dpkg-deb --ctrl-tarfile $NEW | tar -xO ./$s > $O/$s.txt 2>/dev/null; done
H=$O/home; rm -rf $H; mkdir -p $H
xauth() { for a in $XDG_RUNTIME_DIR/.mutter-Xwaylandauth.*; do pgrep -af "Xwayland :0 " | grep -q "$a" && echo $a; done; }
launch() { # $1 tag, $2 payload root
  ( source $R/pw/env.sh; export DISPLAY=:0 XAUTHORITY=$(xauth); unset WAYLAND_DISPLAY
    export HOME=$H XDG_DATA_HOME=$H/.local/share XDG_CONFIG_HOME=$H/.config XDG_CACHE_HOME=$H/.cache XDG_STATE_HOME=$H/.local/state
    exec setsid $2/opt/reflux/bin/Reflux > $O/$1.out 2>&1 ) &
  local pid=$! wid=""; for i in $(seq 1 60); do wid=$(DISPLAY=:0 XAUTHORITY=$(xauth) wmctrl -lp 2>/dev/null | awk -v p=$pid '$3==p{print $1; exit}'); [ -n "$wid" ] && break; sleep 1; done
  echo "$1: window ${wid:-NONE} after ${i} s" >> $O/result.txt
  [ -n "$wid" ] && DISPLAY=:0 XAUTHORITY=$(xauth) xprop -id $wid WM_CLASS _NET_WM_NAME | sed "s/^/  /" >> $O/result.txt
  sleep 8
  [ -n "$wid" ] && DISPLAY=:0 XAUTHORITY=$(xauth) wmctrl -i -c $wid
  for i in $(seq 1 30); do kill -0 $pid 2>/dev/null || break; sleep 1; done
  if kill -0 $pid 2>/dev/null; then echo "$1: STILL RUNNING 30 s after its window was closed" >> $O/result.txt; kill -TERM -- -$pid; else echo "$1: process ended ${i} s after its window was closed" >> $O/result.txt; fi
  pgrep -f "$2/opt/reflux" > /dev/null && echo "$1: a process of it remains" >> $O/result.txt
  grep -E "Reflux [0-9]|version|KWin|window class|desktop entry|Video renderer" $H/.local/share/reflux/*.log 2>/dev/null | tail -6 | sed "s#$H#<home>#g;s/^/  log: /" >> $O/result.txt
  ls $H/.local/share/reflux/ | tr '\n' ' ' | sed "s/^/  data: /" >> $O/result.txt; echo >> $O/result.txt
}
launch beta3-first $O/x-old
launch rc1-over-beta3-data $O/x-new
launch rc1-again $O/x-new
echo "menu entry written for the user: $(ls $H/.local/share/applications/ 2>/dev/null | tr '\n' ' ')" >> $O/result.txt
grep -h "^Exec=\|^Icon=" $H/.local/share/applications/*.desktop 2>/dev/null | sed "s#$H#<home>#g;s#$O#<payload>#g;s/^/  /" >> $O/result.txt
echo PKG DONE >> $O/result.txt
