import json,subprocess,urllib.request,os,time
M=os.path.dirname(os.path.abspath(__file__))+'/media'
def ff(p,src,t):
    os.makedirs(os.path.dirname(p),exist_ok=True)
    if not os.path.exists(p): subprocess.check_call(['ffmpeg','-loglevel','error','-y','-f','lavfi','-i',src+'=size=320x180:rate=5','-f','lavfi','-i','sine=frequency=500','-t',str(t),'-c:v','libx264','-preset','ultrafast','-crf','40','-g','10','-pix_fmt','yuv420p','-c:a','aac','-b:a','32k',p])
ff(M+'/movies/Long Haul (2020)/Long Haul (2020).mkv','testsrc2',7200)
for e in (1,2): ff(M+f'/shows/Harbour (2018)/Season 01/Harbour S01E0{e}.mkv','testsrc',2400)
U='http://127.0.0.1:8096/';A='MediaBrowser Client="seed", Device="seed", DeviceId="seed", Version="1"'
def call(p,b=None,tok=None,m=None):
    r=urllib.request.Request(U+p,None if b is None else json.dumps(b).encode(),{'Authorization':A+(f', Token="{tok}"' if tok else ''),'Content-Type':'application/json'},method=m)
    d=urllib.request.urlopen(r).read(); return json.loads(d) if d else None
t=call('Users/AuthenticateByName',{'Username':'reflux','Pw':'reflux-test'})['AccessToken']
try: call('Library/VirtualFolders?name=Shows&collectionType=tvshows&paths=%2Fmedia%2Fshows&refreshLibrary=true',{'LibraryOptions':{'EnableInternetProviders':False,'PathInfos':[{'Path':'/media/shows'}]}},t)
except Exception as e: print(e)
try: call('Users/New',{'Name':'second','Password':'reflux-test'},t)
except Exception as e: print(e)
for i in range(40):
    if i%10==0: call('Library/Refresh',{},t)
    items=call('Items?Recursive=true&IncludeItemTypes=Movie,Episode',tok=t)['Items']
    if len([x for x in items if x.get('RunTimeTicks')])>=5: break
    time.sleep(2)
for x in items: print(x['Type'],x['Name'],x['Id'],x.get('RunTimeTicks',0)//10**7)
