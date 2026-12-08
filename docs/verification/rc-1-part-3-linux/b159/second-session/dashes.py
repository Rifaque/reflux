# B-159: count thin dark horizontal dashes (1-4 rows tall, >= 6 px wide) much darker than the rows 3 px above and below them.
# usage: dashes.py IMAGE [x0 y0 x1 y1]  -> number of such runs in the region
import subprocess, sys
p = sys.argv[1]
w, h = map(int, subprocess.run(["ffprobe","-v","error","-select_streams","v:0","-show_entries","stream=width,height","-of","csv=p=0",p],capture_output=True,text=True).stdout.strip().split(","))
Y = subprocess.run(["ffmpeg","-v","error","-i",p,"-f","rawvideo","-pix_fmt","gray","-"],capture_output=True).stdout
x0, y0, x1, y1 = (map(int, sys.argv[2:6]) if len(sys.argv) > 5 else (0, 0, w, h))
runs = 0
for y in range(max(y0, 4), min(y1, h - 4)):
    row = y * w; run = 0
    for x in range(x0, x1):
        v = Y[row + x]; a = Y[row - 4 * w + x]; b = Y[row + 4 * w + x]
        if a - v > 30 and b - v > 30:
            run += 1
        else:
            if run >= 6: runs += 1
            run = 0
print(runs)
