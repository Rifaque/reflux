import subprocess,re,time,html
class Dev:
    def __init__(s,serial): s.s=serial
    def sh(s,*a,**k): return subprocess.run(['adb','-s',s.s,'shell',*a],capture_output=True,text=True,encoding='utf8',errors='replace',timeout=k.get('timeout',60)).stdout
    def dump(s):
        x=subprocess.run(['adb','-s',s.s,'exec-out','uiautomator','dump','/dev/tty'],capture_output=True,timeout=60).stdout.decode('utf8','replace')
        r=[]
        for n in re.findall(r'<node [^>]*>',x):
            g=lambda k:html.unescape(re.search(k+'="([^"]*)"',n).group(1))
            b=list(map(int,re.findall(r'\d+',g('bounds'))));r.append((g('text') or g('content-desc'),g('class'),b,g('text'),g('content-desc'),g('package')))
        return r
    def tap(s,x,y): s.sh('input','tap',str(x),str(y))
    def tapon(s,text,exact=True,wait=15):
        e=time.time()+wait
        while time.time()<e:
            for n in s.dump():
                if (n[0]==text if exact else text.lower() in n[0].lower()): s.tap((n[2][0]+n[2][2])//2,(n[2][1]+n[2][3])//2);return True
            time.sleep(.4)
        return False
