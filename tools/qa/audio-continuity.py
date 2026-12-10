"""Finds where a recorded test tone was interrupted (RC 1 Part 6, B-165).

The film or file played carries a steady sine (997 Hz by default) as its sound. The recording, taken from the sink the
player writes to (`pw-record --target <sink> --format f32 --rate 48000 --channels 2 out.raw`), should then be that sine
without a break. A sample of a pure sine is fixed by the two before it, x[n] = 2 cos(w) x[n-1] - x[n-2], so a gap, a
skipped or repeated block, or a click shows as a large residual; and a stretch of silence inside the tone is a gap the
sound server filled because the player's stream gave it nothing in time. Neither needs the recording aligned to the source.

usage: python3 -I audio-continuity.py RECORDING.raw [--rate 48000] [--freq 997] [--channels 2]
Prints one line per event (time, kind, length) and a summary line:
  tone S s, gaps N (total T ms, longest L ms), discontinuities D, worst residual R (relative to the tone's amplitude)
Exit 0 always: it reports, it does not judge.
"""
import argparse
import array
import math
import sys


def main():
    p = argparse.ArgumentParser()
    p.add_argument("recording")
    p.add_argument("--rate", type=int, default=48000)
    p.add_argument("--freq", type=float, default=997.0)
    p.add_argument("--channels", type=int, default=2)
    p.add_argument("--gap-ms", type=float, default=1.0, help="silence at least this long inside the tone is a gap")
    p.add_argument("--residual", type=float, default=0.2, help="a residual above this fraction of the amplitude is a break")
    p.add_argument(
        "--play-gap-ms",
        type=float,
        default=0.0,
        help="when several plays are recorded one after another: silence at least this long is the pause between two plays, "
        "not a gap, and the 20 ms at each side of it are not counted as breaks (0: one play)",
    )
    a = p.parse_args()

    raw = array.array("f")
    with open(a.recording, "rb") as f:
        raw.frombytes(f.read())
    x = raw[0::a.channels]  # the left channel; the tone is the same in both
    n = len(x)
    if n < a.rate:
        print(f"recording too short: {n} samples")
        return

    # The tone's span: from the first to the last sample louder than a tenth of the peak.
    peak = max(abs(v) for v in x)
    if peak < 1e-4:
        print("tone 0 s: the recording is silent")
        return
    loud = peak / 10
    start = next(i for i in range(n) if abs(x[i]) > loud)
    end = next(i for i in range(n - 1, -1, -1) if abs(x[i]) > loud)
    amp = peak

    quiet = amp * 1e-3
    gap_len = int(a.rate * a.gap_ms / 1000)
    gaps = []
    run = 0
    for i in range(start, end + 1):
        if abs(x[i]) < quiet:
            run += 1
        else:
            if run >= gap_len:
                gaps.append((i - run, run))
            run = 0

    # Pauses between plays (with --play-gap-ms): kept apart from the gaps inside a play.
    pauses = [(s, l) for s, l in gaps if a.play_gap_ms > 0 and l * 1000 / a.rate >= a.play_gap_ms]
    gaps = [g for g in gaps if g not in pauses]
    edge = a.rate // 50
    near_pause = lambda i: any(s - edge <= i <= s + l + edge for s, l in pauses)

    c = 2 * math.cos(2 * math.pi * a.freq / a.rate)
    breaks = []
    worst = 0.0
    last = -a.rate
    for i in range(start + 2, end + 1):
        if near_pause(i):
            continue
        r = abs(x[i] - c * x[i - 1] + x[i - 2]) / amp
        if r > worst:
            worst = r
        if r > a.residual and i - last > a.rate // 100:  # one event per 10 ms
            breaks.append((i, r))
            last = i

    for s, length in pauses:
        print(f"{(s - start) / a.rate:9.3f} s  pause between plays  {length * 1000 / a.rate:.1f} ms")
    for s, length in gaps:
        print(f"{(s - start) / a.rate:9.3f} s  gap  {length * 1000 / a.rate:.1f} ms")
    for i, r in breaks:
        print(f"{(i - start) / a.rate:9.3f} s  break  residual {r:.2f}")
    total = sum(l for _, l in gaps) * 1000 / a.rate
    longest = max((l for _, l in gaps), default=0) * 1000 / a.rate
    played = (end - start - sum(l for _, l in pauses)) / a.rate
    print(
        f"plays {len(pauses) + 1}, tone {played:.1f} s, gaps {len(gaps)} (total {total:.1f} ms, longest {longest:.1f} ms), "
        f"discontinuities {len(breaks)}, worst residual {worst:.3f}"
    )


if __name__ == "__main__":
    sys.exit(main())
