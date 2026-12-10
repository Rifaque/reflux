#!/bin/bash
# B-159 incident (2026-12-10, owner-authorised visible testing): IntegratedFrameCaptureTest on the REAL session (:0), its window on
# the owner's screen; sound to the private PipeWire graph. Usage: run.sh NAME KEY=VALUE...
set -u
R=~/.cache/reflux-part6/runs; NAME=$1; shift; OUT=$R/b159-vis/$NAME; mkdir -p $OUT
exec 9>$R/heavy.lock; flock 9
echo "start $(date -Is); $*" > $OUT/run.txt; DISPLAY=:0 xrandr --query 2>/dev/null | grep -E " connected" >> $OUT/run.txt
( source $R/pw/env.sh
  export DISPLAY=:0; for a in $XDG_RUNTIME_DIR/.mutter-Xwaylandauth.*; do pgrep -af "Xwayland :0 " | grep -q "$a" && export XAUTHORITY=$a; done
  export REFLUX_CAPTURE_OUT=$OUT REFLUX_PLAYBACK_TIMING=1 FONTCONFIG_FILE=~/Development/reflux/tools/ci/fonts.conf
  for kv in "$@"; do export "$kv"; done
  cd ~/Development/reflux
  exec timeout 1800 tools/ci/desktop-window-tests.sh --offline --no-daemon --rerun --tests '*IntegratedFrameCaptureTest*' -q > $OUT/gradle.log 2>&1 )
echo "exit $? $(date -Is)" >> $OUT/run.txt
D=~/Development/reflux/docs/verification/rc-1-part-3-linux/b159/second-session/dashes.py
for f in $OUT/session-*.ppm; do [ -f "$f" ] && echo "$(basename $f) $(python3 -I $D $f)"; done > $OUT/dashes.txt
echo "$(date +%T) $NAME: $(awk '$2>100' $OUT/dashes.txt | wc -l) of $(wc -l < $OUT/dashes.txt) over 100 | $(tr '\n' ' ' < $OUT/dashes.txt)" >> $R/b159-vis/summary.log
