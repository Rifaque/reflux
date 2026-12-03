import sys,time,os,json,sqlite3,subprocess,urllib.request,threading
S=os.path.dirname(os.path.abspath(__file__));sys.path.insert(0,S);from hidden import *
import cv2,numpy as np
EXE,HOME,OUT,WHICH=sys.argv[1],os.path.join(S,sys.argv[2]),os.path.join(S,sys.argv[3]),sys.argv[4]
os.makedirs(OUT,exist_ok=True);d=Desk()
T=cv2.imread(os.path.join(S,'t_text.png'));B=cv2.imread(os.path.join(S,'t_badge.png'));H=T  # what the owner sees: words and round marks
def mode(m): urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:18097/'+m,method='POST',data=b'')).read()
def db():
    try:
        c=sqlite3.connect('file:'+os.path.join(HOME,'library.db').replace(chr(92),'/')+'?mode=ro',uri=True,timeout=2);r=c.execute("select availability from source where type='jellyfin'").fetchone()[0];c.close();return r
    except sqlite3.Error as e:return 'busy:'+str(e)
def look(p):
    im=cv2.imread(p)
    a=cv2.matchTemplate(im,T,cv2.TM_CCOEFF_NORMED).max();b=(cv2.matchTemplate(im[780:880,300:1300],B,cv2.TM_CCOEFF_NORMED)>.8).any()
    home=im[600:700,300:700].max()>180 or im[760:1060,320:1240].max()>120
    return bool(a>.8),bool(b),bool(home)
class Run:
    def __init__(s,name): s.name=name;s.t0=time.time();s.pid=d.start(EXE,{'REFLUX_HOME':HOME});s.f=[];s.h=None;s.n=0
    def el(s): return round(time.time()-s.t0,2)
    def step(s):
        t=s.el()
        if s.h is None:
            w=d.wins()
            if w:s.h=w[0][0]
        r={'t':t,'db':db()}
        if s.h:
            p=os.path.join(OUT,s.name+'.tmp.png')
            d.shot(s.h,p);r['text'],r['badge'],r['home']=look(p)
            sig=(r['text'],r['badge'],r['home'])
            if not s.f or s.f[-1].get('sig')!=sig: os.replace(p,os.path.join(OUT,f'{s.name}-{t:05.1f}.png'))  # a picture of every change
            r['sig']=sig
        s.f.append(r);time.sleep(.15);return r
    def until(s,cond,limit):
        e=time.time()+limit
        while time.time()<e:
            r=s.step()
            if cond(r):return r
        return None
    def hold(s,sec): s.until(lambda r:False,sec)
    def end(s,kill):
        if kill: subprocess.run(['taskkill','/F','/T','/PID',str(s.pid)],capture_output=True)
        else: d.close(s.h)
        e=time.time()+20
        while time.time()<e and (d.wins() or subprocess.run(['tasklist','/FI',f'PID eq {s.pid}','/NH'],capture_output=True,text=True).stdout.count('Reflux')): time.sleep(.2)
off=lambda r:r.get('text') or r.get('badge')
conn=lambda r:r.get('home') and not off(r) and r['db']=='AVAILABLE'
def prep(want,kill):
    # A session before, so that what it remembers is what the case says. Not one of the launches.
    mode('refuse' if want=='UNAVAILABLE' else 'ok');r=Run('prep');ok=r.until(lambda x:x['db']==want and x.get('home'),60);r.hold(1);r.end(kill)
    assert ok and db()==want,(want,db())
CASES=['normal']*4+['stale']*2+['coldserver']*4+['itemfail']*2+['slow']*2+['late']*2+['down']*2+['500']+['lost']
def launch(i,kind,case):
    kill=kind=='cold';prior='AVAILABLE' if case in('normal','lost') else 'UNAVAILABLE';prep(prior,kill)
    mode({'normal':'ok','stale':'slow:0.4','slow':'slow:2','coldserver':'items:6','itemfail':'itemfail','late':'refuse','down':'refuse','500':'status:500','hang':'hang','401':'status:401','lost':'ok'}[case])
    was=db();n=f'{kind}-{i:02d}-{case}';r=Run(n);why=[];o={}
    c=lambda k,x:(o.__setitem__(k,x),x)[1]
    w=r.until(lambda x:x.get('home'),30);c('home_s',w and w['t'])
    if case in('normal','stale','slow','coldserver','itemfail'):
        a=r.until(conn,30);c('connected_s',a and a['t']);r.hold(12)
        c('false_offline_frames',sum(1 for x in r.f if off(x)))
        if not a:why.append('not connected')
        if o['false_offline_frames']:why.append('said not connected while the server answered')
    elif case in('late','500'):
        a=r.until(off,25);c('said_away_s',a and a['t']);r.hold(5);mode('ok');t=r.el();a2=r.until(conn,45);c('recovered_after_s',a2 and round(a2['t']-t,1));r.hold(4)
        if not a:why.append('outage never said')
        if not a2 or a2['t']-t>35:why.append('no recovery in 35 s')
    elif case=='down':
        a=r.until(off,25);c('said_away_s',a and a['t']);r.hold(25);c('still_said',bool(off(r.f[-1])));mode('ok');t=r.el();a2=r.until(conn,45);c('recovered_after_s',a2 and round(a2['t']-t,1))
        if not a or not o['still_said']:why.append('outage not said')
        if not a2 or a2['t']-t>35:why.append('no recovery in 35 s')
    elif case=='hang':
        a=r.until(off,75);c('said_away_s',a and a['t']);mode('ok');t=r.el();a2=r.until(conn,75);c('recovered_after_s',a2 and round(a2['t']-t,1))
        if not a:why.append('outage never said')
        if not a2:why.append('no recovery')
    elif case=='401':
        a=r.until(off,30);c('said_away_s',a and a['t']);r.hold(3)
        if not a:why.append('never said')
    else:
        a=r.until(conn,30);c('connected_s',a and a['t']);r.hold(3);mode('refuse');t=r.el();b=r.until(off,60);c('loss_said_after_s',b and round(b['t']-t,1));mode('ok');t=r.el();e=r.until(conn,45);c('recovered_after_s',e and round(e['t']-t,1))
        if not(a and b and e):why.append('lost/back not followed')
    fin=r.step();r.end(kill)
    res={'launch':i,'kind':kind,'case':case,'remembered':was,'frames':sum('text' in x for x in r.f),'final_db':fin['db'],'log':n+'.json',**o,'pass':not why,'why':why}
    json.dump([{k:v for k,v in x.items() if k!='sig'} for x in r.f],open(os.path.join(OUT,n+'.json'),'w'));open(os.path.join(OUT,'results.jsonl'),'a').write(json.dumps(res)+'\n');print(json.dumps(res),flush=True)
if WHICH=='more':
    for i,cs in enumerate(['hang','hang','401'],1): launch(i,'cold',cs)
elif WHICH=='control':
    for i,cs in enumerate(['coldserver','coldserver','itemfail','itemfail'],1): launch(i,'cold',cs)
else:
    for i,cs in enumerate(CASES,1):
        if len(sys.argv)>5 and not(int(sys.argv[5])<=i<=int(sys.argv[6])):continue
        launch(i,WHICH,cs)
mode('ok')
