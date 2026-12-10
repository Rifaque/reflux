import sys, subprocess
def gray(path):
    w, h = map(int, subprocess.check_output(['ffprobe','-v','error','-show_entries','stream=width,height','-of','csv=p=0',path]).decode().split(','))
    raw = subprocess.check_output(['ffmpeg','-v','error','-i',path,'-f','rawvideo','-pix_fmt','gray','-'])
    return w, h, raw
def mask(path):
    w, h, g = gray(path)
    rows = [y for y in range(h) if sum(1 for x in range(0, w, 8) if g[y*w+x] > 25) > (w//8)*0.6]
    y0 = rows[0]; y1 = y0 + round(w*544/1280)
    ph = y1 - y0; m = set()
    for y in range(y0+3, y1-3):
        r = y*w
        for x in range(w):
            if g[r+x] < 22 and g[r-3*w+x] > 70 and g[r+3*w+x] > 70:
                m.add(((y-y0)*544//ph, x*1280//w))
    return m, (y0, y1, w)
a, ia = mask(sys.argv[1]); b, ib = mask(sys.argv[2])
print('picture rows/width', ia, ib, '| dash px in video coords', len(a), len(b))
print('jaccard %.3f' % (len(a & b) / max(1, len(a | b))))
s = {(y, (x+37) % 1280) for y, x in b}; print('control (shifted 37 px) %.3f' % (len(a & s) / max(1, len(a | s))))
s = {((y+11) % 544, x) for y, x in b}; print('control (shifted 11 rows) %.3f' % (len(a & s) / max(1, len(a | s))))
