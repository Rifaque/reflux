import json,urllib.request,urllib.parse,time
import os
PASSWORD=os.environ['FIXTURE_PASSWORD'] # any: the server is thrown away afterwards
U='http://127.0.0.1:8096'; A='MediaBrowser Client="fixture", Device="fixture", DeviceId="fixture", Version="1"'; T=None
def r(m,p,b=None):
    h={'Authorization':A+(f', Token="{T}"' if T else ''),'Content-Type':'application/json'}
    q=urllib.request.Request(U+p,method=m,headers=h,data=json.dumps(b).encode() if b is not None else None)
    d=urllib.request.urlopen(q,timeout=60).read()
    return json.loads(d) if d else None
T=r('POST','/Users/AuthenticateByName',{'Username':'reflux','Pw':PASSWORD})['AccessToken']
for n in [f['Name'] for f in r('GET','/Library/VirtualFolders')]: r('DELETE','/Library/VirtualFolders?refreshLibrary=false&name='+urllib.parse.quote(n))
def lib(n,t,paths):
    r('POST','/Library/VirtualFolders?refreshLibrary=false&name=%s&collectionType=%s'%(urllib.parse.quote(n),t),{'LibraryOptions':{'EnableInternetProviders':False,'PathInfos':[{'Path':p} for p in paths]}})
lib('Films','movies',['/media/films','/media/family']); lib('Family','movies',['/media/family']); lib('Series','tvshows',['/media/shows'])
users={u['Name'] for u in r('GET','/Users')}
if 'sam' not in users: r('POST','/Users/New',{'Name':'sam','Password':PASSWORD})
r('POST','/Library/Refresh',{})
for _ in range(60):
    time.sleep(2)
    it=r('GET','/Items?Recursive=true&IncludeItemTypes=Movie,Episode&Fields=DateCreated,Path')['Items']
    if len([i for i in it if i.get('RunTimeTicks')])>=8: break
time.sleep(5)
it=r('GET','/Items?Recursive=true&IncludeItemTypes=Movie,Episode&Fields=DateCreated,Path')['Items']
for i in it: print(i['Id'],i['Type'],i['Name'],i['DateCreated'],i['Path'])
me=r('GET','/Users/Me')['Id']
for v in r('GET',f'/UserViews?userId={me}')['Items']:
    print('VIEW',v['Name'],v['Id'],[ (i['Name'],i['Id'][:6]) for i in r('GET',f"/Items?userId={me}&parentId={v['Id']}&Recursive=true&IncludeItemTypes=Movie,Series")['Items']])
dates={'Paper Lanterns':'2023-03-01','Quiet Orbit':'2025-11-20','The Glass Orchard':'2026-06-30','Little Lighthouse':'2024-08-08'}
for i in it:
    if i['Type']!='Movie': continue
    full=r('GET',f"/Items/{i['Id']}?userId={me}")
    d=next(v for k,v in dates.items() if i['Name'].startswith(k)); full['DateCreated']=d+'T12:00:00.0000000Z'; full['Name']=i['Name'].rsplit(' (',1)[0]
    r('POST',f"/Items/{i['Id']}",full)
for i in r('GET','/Items?Recursive=true&IncludeItemTypes=Movie&Fields=DateCreated')['Items']: print(i['Name'],i['DateCreated'])
