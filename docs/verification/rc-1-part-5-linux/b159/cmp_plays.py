"""Same-frame comparison of B-159 capture plays (RC 1 Part 5, Phase 1).

Every play of a capture run is paused at the same time with an exact seek, so with the same decode path each play's
texture (session-NN.ppm) should be the same picture. Scene detail (rock edges, hair) is the same in every play and cancels
against the cross-play median; a dash that one play has and the others do not does not.

usage: python -I cmp_plays.py DIR [--prefix session] [--threshold 24] [--maps OUTDIR]
Writes a CSV to stdout: play, size, pixels differing at all, pixels differing by >= threshold, components, dash-like.
"""
import sys, os, glob, argparse
import numpy as np


def read_ppm(path):
    with open(path, 'rb') as f:
        data = f.read()
    fields, i = [], 0
    while len(fields) < 4:
        while data[i:i + 1].isspace():
            i += 1
        if data[i:i + 1] == b'#':
            while data[i:i + 1] not in (b'\n', b''):
                i += 1
            continue
        j = i
        while not data[j:j + 1].isspace():
            j += 1
        fields.append(data[i:j]); i = j
    assert fields[0] == b'P6', path
    w, h, maxval = int(fields[1]), int(fields[2]), int(fields[3])
    assert maxval == 255, path
    i += 1
    return np.frombuffer(data, dtype=np.uint8, count=w * h * 3, offset=i).reshape(h, w, 3)


def components(mask):
    """8-connected components of a boolean mask, as (rows, cols) bounding-box sizes. Plain numpy and a stack."""
    h, w = mask.shape
    seen = np.zeros_like(mask)
    out = []
    for y, x in zip(*np.nonzero(mask)):
        if seen[y, x]:
            continue
        stack = [(y, x)]; seen[y, x] = True
        y0 = y1 = y; x0 = x1 = x
        while stack:
            cy, cx = stack.pop()
            y0, y1, x0, x1 = min(y0, cy), max(y1, cy), min(x0, cx), max(x1, cx)
            for dy in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    ny, nx = cy + dy, cx + dx
                    if 0 <= ny < h and 0 <= nx < w and mask[ny, nx] and not seen[ny, nx]:
                        seen[ny, nx] = True; stack.append((ny, nx))
        out.append((y1 - y0 + 1, x1 - x0 + 1))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('dir'); ap.add_argument('--prefix', default='session')
    ap.add_argument('--threshold', type=int, default=24); ap.add_argument('--maps')
    a = ap.parse_args()
    paths = sorted(glob.glob(os.path.join(a.dir, a.prefix + '-*.ppm')))
    if len(paths) < 3:
        sys.exit('need at least 3 plays, found %d' % len(paths))
    frames = [read_ppm(p) for p in paths]
    shapes = {f.shape for f in frames}
    if len(shapes) != 1:
        sys.exit('plays differ in size: %s' % shapes)
    median = np.median(np.stack(frames), axis=0).astype(np.int16)
    print('play,size,differing,at_threshold,components,dash_like,mean_luma')
    for p, f in zip(paths, frames):
        d = np.abs(f.astype(np.int16) - median).max(axis=2)
        strong = d >= a.threshold
        comps = components(strong) if strong.sum() < 200_000 else []
        dash = sum(1 for r, c in comps if r <= 4 and c >= 4)
        luma = float((0.2126 * f[..., 0] + 0.7152 * f[..., 1] + 0.0722 * f[..., 2]).mean())
        print('%s,%dx%d,%d,%d,%d,%d,%.1f' % (os.path.basename(p), f.shape[1], f.shape[0], int((d > 0).sum()),
                                              int(strong.sum()), len(comps), dash, luma))
        if a.maps and strong.any():
            os.makedirs(a.maps, exist_ok=True)
            m = (strong * 255).astype(np.uint8)
            with open(os.path.join(a.maps, os.path.basename(p)[:-4] + '-diff.pgm'), 'wb') as o:
                o.write(b'P5\n%d %d\n255\n' % (m.shape[1], m.shape[0])); o.write(m.tobytes())


if __name__ == '__main__':
    main()
