#!/bin/sh
# Makes the A/V synchronisation test media of PLAYBACK-SYNC-INVESTIGATION.md, section 5 (B-139), and RC 1 Part 3's playback
# matrix: a white square flashes for the first 42 ms of every second and a 1 kHz tone sounds for the first 50 ms of every
# second, so the offset can be checked by eye and ear as well as from Reflux's timing log.
#
#   tools/qa/make-sync-media.sh OUTPUT_DIR [--short]
#
# --short makes every file 20 seconds long (to check the commands and the decoders quickly). Needs ffmpeg with libx264,
# libx265, libsvtav1 (or libaom-av1), libopus and the E-AC-3 encoder. A file whose encoder is missing is reported and skipped.
# The files' hashes depend on the ffmpeg build: record them (SHA256SUMS is written) beside the results.
set -eu
case "${1:-}" in -h|--help) sed -n '2,10p' "$0" | sed 's/^# \{0,1\}//'; exit 0;; esac

out=${1:?usage: make-sync-media.sh OUTPUT_DIR [--short]}
short=${2:-}
mkdir -p "$out"

len() { if [ "$short" = "--short" ]; then echo 20; else echo "$1"; fi; }

# The picture: a test pattern with the frame counter, and the white square in the first 42 ms of each second.
video() { # size rate
  echo "testsrc2=size=$1:rate=$2,drawbox=x=iw/2-100:y=ih/2-100:w=200:h=200:color=white:t=fill:enable='lt(mod(t\,1)\,0.042)'"
}
# The sound: the 1 kHz tone in the first 50 ms of each second, silence otherwise.
audio() { # rate
  echo "sine=frequency=1000:sample_rate=$1,volume=enable='gte(mod(t\,1)\,0.05)':volume=0"
}

make() { # name seconds size rate arate vcodec-args acodec-args [extra video filter]
  name=$1 seconds=$(len "$2") size=$3 rate=$4 arate=$5 vargs=$6 aargs=$7 extra=${8:-}
  vf=$(video "$size" "$rate")
  [ -n "$extra" ] && vf="$vf,$extra"
  if ffmpeg -hide_banner -loglevel error -y -f lavfi -i "$vf" -f lavfi -i "$(audio "$arate")" -t "$seconds" \
      $vargs -ac 2 $aargs -shortest "$out/$name"; then
    echo "made $name"
  else
    echo "SKIPPED $name (an encoder is missing in this ffmpeg)"
    rm -f "$out/$name"
  fi
}

av1=libsvtav1
ffmpeg -hide_banner -encoders 2>/dev/null | grep -q libsvtav1 || av1=libaom-av1

make h264-1080p23976-aac48k-30min.mp4   1800 1920x1080 24000/1001 48000 "-c:v libx264 -preset veryfast -pix_fmt yuv420p" "-c:a aac -b:a 160k"
make h264-1080p60-aac48k-10min.mp4       600 1920x1080 60         48000 "-c:v libx264 -preset veryfast -pix_fmt yuv420p" "-c:a aac -b:a 160k"
make hevc-1080p24-eac3-44k-10min.mkv     600 1920x1080 24         44100 "-c:v libx265 -preset fast -pix_fmt yuv420p -x265-params log-level=error" "-c:a eac3 -b:a 384k"
# Variable frame rate: 30 fps with every 7th frame dropped, timestamps kept.
make h264-1080p30vfr-opus48k-10min.mkv   600 1920x1080 30         48000 "-c:v libx264 -preset veryfast -pix_fmt yuv420p -fps_mode vfr" "-c:a libopus -b:a 128k" "select='not(eq(mod(n\,7)\,6))'"
make hevc10-2160p23976-aac48k-5min.mp4   300 3840x2160 24000/1001 48000 "-c:v libx265 -preset fast -pix_fmt yuv420p10le -tag:v hvc1 -x265-params log-level=error" "-c:a aac -b:a 160k"
make av1-1080p23976-opus48k-5min.mkv     300 1920x1080 24000/1001 48000 "-c:v $av1 -pix_fmt yuv420p" "-c:a libopus -b:a 128k"
# Added for RC 1 Part 3: H.264 4K at 60 fps, and 5.1 sound at 48 kHz.
make h264-2160p60-aac48k-5min.mp4        300 3840x2160 60         48000 "-c:v libx264 -preset veryfast -pix_fmt yuv420p" "-c:a aac -b:a 160k"
make h264-1080p25-ac3-51-48k-5min.mkv    300 1920x1080 25         48000 "-c:v libx264 -preset veryfast -pix_fmt yuv420p" "-c:a ac3 -ac 6 -b:a 448k"

(cd "$out" && sha256sum ./*.mp4 ./*.mkv 2>/dev/null > SHA256SUMS) || true
echo "hashes in $out/SHA256SUMS; ffmpeg: $(ffmpeg -hide_banner -version | head -1)"
