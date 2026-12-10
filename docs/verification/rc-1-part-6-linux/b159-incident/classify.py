# B-159: each session-NN.ppm against a clean reference of the same frame: pixels differing by more than 8 in any channel.
# Clean frames of the same build differ from each other by at most 1 (rounding); a corrupted one by thousands of pixels.
import sys, glob, os
def rd(p):
    d=open(p,'rb').read(); i=0; f=[]
    while len(f)<4:
        while d[i:i+1].isspace(): i+=1
        j=i
        while not d[j:j+1].isspace(): j+=1
        f.append(d[i:j]); i=j
    return d[i+1:]
ref=rd(sys.argv[1]); bad=0; n=0; out=[]
for p in sorted(glob.glob(os.path.join(sys.argv[2],'session-[0-9][0-9].ppm'))):
    a=rd(p); px=0
    for k in range(0,len(a),3):
        if abs(a[k]-ref[k])>8 or abs(a[k+1]-ref[k+1])>8 or abs(a[k+2]-ref[k+2])>8: px+=1
    n+=1; bad+= px>500; out.append(f"{os.path.basename(p)} {px}")
print(f"{bad} of {n} corrupted (>500 px off the clean frame) | "+" ".join(o.split()[1] for o in out))
