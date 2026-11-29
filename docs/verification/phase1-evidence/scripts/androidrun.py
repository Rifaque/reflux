import sys,time,os,json,subprocess,urllib.request,threading,glob
from adbui import *
import cv2
S=os.path.dirname(os.path.abspath(__file__));OUT=os.path.join(S,sys.argv[1]);WHICH=sys.argv[2];os.makedirs(OUT,exist_ok=True)
d=Dev('emulator-5554');P='dev.rsxdevelops.reflux';A=P+'/dev.reflux.android.MainActivity'
def mode(m): urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:18197/'+m,method='POST',data=b'')).read()
im=cv2.imread(os.path.join(S,'a_off.png'));T=im[1145:1190,42:282];cv2.imwrite(os.path.join(S,'a_text.png'),T)
def pid(): return d.sh('pidof',P).strip()
class Run:
    def __init__(s,n): s.n=n;s.o=[];s.rec=None
    def record(s,sec):
        s.p='/sdcard/%s.mp4'%s.n;s.rec=subprocess.Popen(['adb','-s',d.s,'shell','screenrecord','--bit-rate','3000000','--time-limit',str(sec),s.p]);time.sleep(1.2)
    def go(s): s.t0=time.time();s.w=d.sh('am','start','-W','-n',A);return re.search(r'LaunchState: (\w+)',s.w).group(1)
    def el(s): return round(time.time()-s.t0,1)
    def look(s):
        x=[n[0] for n in d.dump() if n[5]==P and n[0]];t=s.el()
        r={'t':t,'home':any(v in('Recently Added','Continue Watching') for v in x),'off':any('not connected' in v.lower() or "can't be reached" in v.lower() for v in x)};s.o.append(r);return r
    def until(s,c,l):
        e=time.time()+l
        while time.time()<e:
            r=s.look()
            if c(r):return r
    def frames(s):
        # The recording, five pictures a second: what showed between two readings of the screen's words.
        if not s.rec:return None
        s.rec.wait();f=os.path.join(OUT,s.n+'.mp4');subprocess.run(['adb','-s',d.s,'pull',s.p,f],capture_output=True);d.sh('rm',s.p)
        v=cv2.VideoCapture(f);n=k=off=0;last=-1
        while True:
            ok,fr=v.read()
            if not ok:break
            t=v.get(cv2.CAP_PROP_POS_MSEC)
            if t-last<180 and k:continue
            last=t;k+=1
            if fr.shape[:2]!=(2400,1080): fr=cv2.resize(fr,(1080,2400))
            off+=cv2.matchTemplate(fr[1050:1400],T,cv2.TM_CCOEFF_NORMED).max()>.8
        return k,int(off)
on=lambda r:r['home'] and not r['off']
off=lambda r:r['home'] and r['off']
def state(want):
    # A session before the launch, seen on the screen to be in the state the case remembers.
    mode('refuse' if want=='away' else 'ok');d.sh('am','force-stop',P);r=Run('prep');r.go();assert r.until(off if want=='away' else on,60),want
CASES=['normal']*4+['stale']*2+['coldserver']*4+['itemfail']*2+['slow']*2+['late']*2+['down']+['manual']+['500']+['lost']
def launch(i,kind,case):
    prior='here' if case in('normal','lost') else 'away';state(prior);was=pid()
    if kind=='cold': d.sh('am','force-stop',P)
    else: d.sh('input','keyevent','4')
    time.sleep(1.5)
    mode({'normal':'ok','stale':'slow:0.4','slow':'slow:2','coldserver':'items:6','itemfail':'itemfail','late':'refuse','down':'refuse','manual':'refuse','500':'status:500','lost':'ok'}[case])
    r=Run(f'{kind}-{i:02d}-{case}');simple=case in('normal','stale','slow','coldserver','itemfail');why=[];o={}
    if simple:r.record(18)
    ls=r.go();now=pid()
    if ls!=kind.upper() or (kind=='warm')!=(was==now):why.append(f'launch was {ls}, process {was}->{now}')
    if simple:
        a=r.until(on,40);o['connected_s']=a and a['t']
        while r.el()<15:r.look()
        o['words_read']=len(r.o);o['false_offline_words']=sum(x['off'] for x in r.o);k,f=r.frames();o['pictures']=k;o['false_offline_pictures']=f
        if not a:why.append('not connected')
        if o['false_offline_words'] or f:why.append('said not connected while the server answered')
        if k<3:why.append('no recording')
    elif case in('late','500','down','manual'):
        a=r.until(off,30);o['said_away_s']=a and a['t']
        if not a:why.append('outage never said')
        if case=='down':
            time.sleep(20);o['still_said']=r.look()['off'];d.tapon('Movies');time.sleep(2);o['usable']=any('Night Drive' in n[0] for n in d.dump());d.tapon('Home');time.sleep(1.5)
            if not(o['still_said'] and o['usable']):why.append('not said, or not usable while away')
        if case=='manual':
            d.tapon('Profile and settings');d.tapon('Sources');time.sleep(1.5);o['sources_says']=next((n[0] for n in d.dump() if 'reach' in n[0].lower() or 'connected' in n[0].lower()),None)
            d.tapon('Jellyfin');time.sleep(1.5);b=[n[2] for n in d.dump() if n[0]=='Try again']
            mode('ok');o['pressed']=bool(b);t=r.el()
            if b:d.tap((b[0][0]+b[0][2])//2,(b[0][1]+b[0][3])//2)
            e=time.time()+15
            while time.time()<e and any('reach' in n[0] for n in d.dump()):pass
            o['sources_connected_after_s']=round(r.el()-t,1);d.tapon('Home')
            if not b:why.append('not pressed')
        else: time.sleep(4);mode('ok');t=r.el()
        a2=r.until(on,45);o['recovered_after_s']=a2 and round(a2['t']-t,1)
        if not a2 or a2['t']-t>36:why.append('no recovery in 36 s')
    else:
        a=r.until(on,30);mode('refuse');t=r.el();b=r.until(off,60);o['loss_said_after_s']=b and round(b['t']-t,1);mode('ok');t=r.el();e=r.until(on,45);o['recovered_after_s']=e and round(e['t']-t,1)
        if not(a and b and e):why.append('lost/back not followed')
    res={'launch':i,'kind':kind,'case':case,'remembered':prior,'launch_state':ls,'process':[was,now],'log':r.n+'.json',**o,'pass':not why,'why':why}
    json.dump(r.o,open(os.path.join(OUT,r.n+'.json'),'w'));open(os.path.join(OUT,'results.jsonl'),'a').write(json.dumps(res)+'\n');print(json.dumps(res),flush=True)
if WHICH=='control':
    for i,c in enumerate(['normal','coldserver','itemfail'],1):
        for k in('cold','warm'):launch(i,k,c)
else:
    for i,c in enumerate(CASES,1):
        if len(sys.argv)>3 and not(int(sys.argv[3])<=i<=int(sys.argv[4])):continue
        launch(i,WHICH,c)
mode('ok')
