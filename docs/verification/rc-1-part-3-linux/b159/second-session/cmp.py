# B-159: compare two images of the same frame (window = GPU path, video = CPU path); report pixels that differ by more than T in
# any channel, and how they cluster (dots and short lines, against a broad shift). usage: cmp.py A.png B.png [T]
import subprocess, sys
def rgb(p):
    w, h = map(int, subprocess.run(["ffprobe","-v","error","-select_streams","v:0","-show_entries","stream=width,height","-of","csv=p=0",p],capture_output=True,text=True).stdout.strip().split(","))
    return w, h, subprocess.run(["ffmpeg","-v","error","-i",p,"-f","rawvideo","-pix_fmt","rgb24","-"],capture_output=True).stdout
a, b = sys.argv[1], sys.argv[2]; T = int(sys.argv[3]) if len(sys.argv) > 3 else 40
wa, ha, A = rgb(a); wb, hb, B = rgb(b)
if (wa, ha) != (wb, hb): print(f"size differs {wa}x{ha} vs {wb}x{hb}"); sys.exit(2)
bad = []; total = 0
for i in range(0, len(A), 3):
    d = max(abs(A[i]-B[i]), abs(A[i+1]-B[i+1]), abs(A[i+2]-B[i+2]))
    total += d
    if d > T: bad.append(i // 3)
mean = total / (wa*ha)
cells = {}
for p in bad: cells[(p % wa // 16, p // wa // 16)] = cells.get((p % wa // 16, p // wa // 16), 0) + 1
print(f"{wa}x{ha} mean|d|={mean:.2f} pixels>{T}: {len(bad)} in {len(cells)} 16px cells; first: {[(p % wa, p // wa) for p in bad[:8]]}")
