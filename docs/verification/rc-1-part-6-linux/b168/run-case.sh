#!/bin/bash
# usage: run-case.sh frame|swing tag [extra env: NONREPARENT=1] ; runs against nested KWin on :4
S=<scratch>
kind=$1; tag=$2; title=B168-$([ $kind = frame ] && echo awt || echo swing)
export DISPLAY=:4; unset WAYLAND_DISPLAY
[ -n "$NONREPARENT" ] && export _JAVA_AWT_WM_NONREPARENTING=1
cat > $S/logging.properties <<L
handlers=java.util.logging.ConsoleHandler
java.util.logging.ConsoleHandler.level=ALL
sun.awt.X11.level=FINE
sun.awt.X11.XWM.level=FINE
sun.awt.X11.insets.XWindowPeer.level=FINEST
sun.awt.X11.XDecoratedPeer.level=FINEST
sun.awt.X11.XWindowPeer.level=FINEST
sun.awt.X11.XToolkit.level=FINE
L
java -Djava.util.logging.config.file=$S/logging.properties -cp $S/cls B168 $kind > $S/$tag.out 2> $S/$tag.err &
J=$!
sleep 6
WID=$(DISPLAY=:4 xwininfo -root -tree | grep "\"$title\"" | head -1 | awk '{print $1}')
echo "wid=$WID" > $S/$tag.x
snap(){ echo "=== $1 ===" >> $S/$tag.x; xprop -id $WID _NET_FRAME_EXTENTS _NET_WM_STATE _NET_WM_NAME >> $S/$tag.x 2>&1; xprop -root _NET_SUPPORTING_WM_CHECK >>$S/$tag.x; xwininfo -tree -id $WID >> $S/$tag.x 2>&1; xwininfo -root -tree | grep -B1 -A8 "$title" >> $S/$tag.x; wmctrl -m >> $S/$tag.x; wmctrl -lG >> $S/$tag.x; }
snap before
echo "MAXIMISE-REQUEST" >> $S/$tag.out
wmctrl -i -r $WID -b add,maximized_vert,maximized_horz
sleep 4
snap after-maximize
echo "UNMAX-REQUEST" >> $S/$tag.out
wmctrl -i -r $WID -b remove,maximized_vert,maximized_horz
sleep 4
snap after-unmax
kill $J 2>/dev/null; wait $J 2>/dev/null
