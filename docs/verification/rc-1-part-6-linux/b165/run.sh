#!/bin/bash
# usage: run.sh NAME KIND [FILM] -- KIND: idle | tone | mpv | reflux. Everything in the private PipeWire graph.
set -u
S=<scratch>
NAME=$1; KIND=$2; FILM=${3:-$HOME/.cache/reflux-part6/media/tone-hevc10-2160p.mkv}
OUT=$S/b165/$NAME; rm -rf $OUT; mkdir -p $OUT
source $S/pw/env.sh
for a in $XDG_RUNTIME_DIR/.mutter-Xwaylandauth.*; do pgrep -af "Xwayland :2 " | grep -q "$a" && export XAUTHORITY=$a; done
export DISPLAY=:2; unset WAYLAND_DISPLAY
# CORES (e.g. 0-3): the player, and the private PipeWire and WirePlumber, held to those cores for the run (B-165's VM had 4).
PIN=; if [ -n "${CORES:-}" ]; then PIN="taskset -c $CORES"; for p in $(for q in $(pgrep -x pipewire) $(pgrep -x wireplumber); do tr "\\0" "\\n" < /proc/$q/environ 2>/dev/null | grep -qx "PIPEWIRE_RUNTIME_DIR=$S/pw/rt" && echo $q; done); do taskset -a -p -c $CORES $p > /dev/null; done; fi
echo "$NAME $KIND $FILM start $(date -Is) cores=${CORES:-all} hwdec=${MPV_HWDEC:-default}/${REFLUX_RENDER_HWDEC:-default}" > $OUT/run.txt
uptime >> $OUT/run.txt
pw-record --target reflux-qa-sink -P '{ stream.capture.sink=true }' --format f32 --rate 48000 --channels 2 $OUT/rec.raw & REC=$!
( while true; do echo "@ $(date +%s.%N)"; pw-top -b -n 2 2>/dev/null | tail -n +1; sleep 3; done ) > $OUT/pwtop.txt & TOP=$!
( while true; do echo "@ $(date +%s) $(cat /proc/loadavg)"; sleep 3; done ) > $OUT/load.txt & LOAD=$!
sleep 2
case $KIND in
  idle) sleep 60 ;;
  tone) timeout 60 pw-play --target reflux-qa-sink $HOME/.cache/reflux-part6/media/tone.wav ;;
  mpv)  timeout 62 $PIN mpv --no-config --terminal=no --idle=no --hwdec=${MPV_HWDEC:-vaapi-copy} --vo=gpu --gpu-context=x11egl --opengl-pbo=yes --ao=pipewire --length=60 --geometry=1360x823 "$FILM" > $OUT/mpv.log 2>&1 ;;
  reflux)
    cd ~/Development/reflux
    REFLUX_CAPTURE_FILM=$FILM REFLUX_CAPTURE_OUT=$OUT/capture REFLUX_CAPTURE_SESSIONS=3 REFLUX_CAPTURE_HOLD_S=60 REFLUX_CAPTURE_EVERY_S=30 \
    REFLUX_PLAYBACK_TIMING=1 FONTCONFIG_FILE=$PWD/tools/ci/fonts.conf \
      timeout 1200 $PIN tools/ci/desktop-window-tests.sh --offline --no-daemon --rerun --tests '*IntegratedFrameCaptureTest*' -q > $OUT/gradle.log 2>&1 ;;
esac
echo "exit $? $(date -Is)" >> $OUT/run.txt
sleep 2; kill $TOP $LOAD; kill -INT $REC; wait 2>/dev/null
[ -n "${CORES:-}" ] && for p in $(for q in $(pgrep -x pipewire) $(pgrep -x wireplumber); do tr "\\0" "\\n" < /proc/$q/environ 2>/dev/null | grep -qx "PIPEWIRE_RUNTIME_DIR=$S/pw/rt" && echo $q; done); do taskset -a -p -c 0-$(( $(nproc) - 1 )) $p > /dev/null; done
python3 -I ~/Development/reflux/tools/qa/audio-continuity.py $OUT/rec.raw > $OUT/continuity.txt
tail -1 $OUT/continuity.txt
