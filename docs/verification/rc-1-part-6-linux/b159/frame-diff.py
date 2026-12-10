import sys
def rd(p):
    d=open(p,'rb').read(); i=0; f=[]
    while len(f)<4:
        while d[i:i+1].isspace(): i+=1
        j=i
        while not d[j:j+1].isspace(): j+=1
        f.append(d[i:j]); i=j
    return int(f[1]),int(f[2]),d[i+1:]
w,h,a=rd(sys.argv[1]); _,_,b=rd(sys.argv[2])
n=0; mx=0; rows=set()
for k in range(0,len(a)):
    if a[k]!=b[k]:
        n+=1; dd=abs(a[k]-b[k]); mx=max(mx,dd); rows.add(k//(w*3))
print(f"{n} bytes differ of {len(a)}, max {mx}, rows {len(rows)} (first {min(rows) if rows else '-'}, last {max(rows) if rows else '-'})")
