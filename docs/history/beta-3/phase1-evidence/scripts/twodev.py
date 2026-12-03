import sys, time, os, json, re, subprocess, threading, urllib.request
S = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(S, sys.argv[1]); os.makedirs(OUT, exist_ok=True)
CONTROL = 'control' in sys.argv
ONLY = [a for a in sys.argv[2:] if a.startswith('S')]
PKG = 'dev.rsxdevelops.reflux.debug'; R = PKG + '.test/androidx.test.runner.AndroidJUnitRunner'
CLS = 'dev.reflux.android.TwoDevicesOnDeviceTest#step'
A, B = 'emulator-5554', 'emulator-5556'
NAME = {A: 'A', B: 'B'}; PROXY = {A: (18196, 18197), B: (18296, 18297)}
LOG = open(os.path.join(OUT, 'ledger.txt'), 'a', encoding='utf8')
def note(x):
    line = time.strftime('%H:%M:%S ') + x; print(line, flush=True); LOG.write(line + '\n'); LOG.flush()
def mode(dev, m): urllib.request.urlopen(urllib.request.Request('http://127.0.0.1:%d/%s' % (PROXY[dev][1], m), method='POST', data=b'')).read(); note('   %s proxy: %s' % (NAME[dev], m))

class Server:
    H = 'MediaBrowser Client="Observer", Device="Observer", DeviceId="observer", Version="1"'
    def __init__(s, user='reflux'):
        s.tok = None; r = s.call('Users/AuthenticateByName', {'Username': user, 'Pw': 'reflux-test'}); s.tok = r['AccessToken']; s.uid = r['User']['Id']
        s.H = s.H.replace('observer"', 'observer-%s"' % user)
        s.ids = {}
        for x in s.call('Items?Recursive=true&IncludeItemTypes=Movie,Episode&userId=' + s.uid)['Items']:
            s.ids[x['Name'].split(' (')[0] if x['Type'] == 'Movie' else 'E%d' % x['IndexNumber']] = x['Id']
    def call(s, p, b=None, m=None):
        q = urllib.request.Request('http://127.0.0.1:8096/' + p, None if b is None else json.dumps(b).encode(), {'Authorization': s.H + (', Token="%s"' % s.tok if s.tok else ''), 'Content-Type': 'application/json'}, method=m)
        d = urllib.request.urlopen(q).read(); return json.loads(d) if d else None
    def key(s, title): return 'E' + title[-1] if title.startswith('Safe') else title
    def get(s, title):
        u = s.call('Items/%s?userId=%s' % (s.ids[s.key(title)], s.uid))['UserData']; return {'pos': u['PlaybackPositionTicks'] / 1e7, 'played': u['Played'], 'at': u.get('LastPlayedDate')}
    def set(s, title, pos, played=False):
        s.call('UserItems/%s/UserData?userId=%s' % (s.ids[s.key(title)], s.uid), {'PlaybackPositionTicks': int(pos * 1e7), 'Played': played, 'LastPlayedDate': time.strftime('%Y-%m-%dT%H:%M:%S.0000000Z', time.gmtime())})
        note('   server told: %s at %s played %s' % (title, pos, played))
srv = Server(); other = Server('second')
def server(title, s=None):
    v = (s or srv).get(title); note('   server%s: %s' % (' (second)' if s is other else '', v)); return v

class Step:
    def __init__(s, dev, **k):
        s.dev = dev; s.lines = []; s.done = False
        a = ['adb', '-s', dev, 'shell', 'am', 'instrument', '-w', '-r', '-e', 'class', CLS]
        for x, v in k.items():
            a += ['-e', {'step': 'refluxTwoDevices'}.get(x, x), "'%s'" % v]
        s.k = k; s.p = subprocess.Popen(a + [R], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, encoding='utf8', errors='replace')
        note('%s %s' % (NAME[dev], k)); threading.Thread(target=s.read, daemon=True).start()
    def read(s):
        for l in s.p.stdout:
            m = re.search(r'devices=(\d+) (.*)', l)
            if m: s.lines.append((int(m.group(1)) / 1000, m.group(2))); (note('   %s: %s' % (NAME[s.dev], m.group(2))) if not m.group(2).startswith('playing') else LOG.write('%s %s\n' % (NAME[s.dev], m.group(2))))
            elif re.search(r'Error|Exception|OK \(|Failures', l) and 'Assumption' not in l: note('   %s! %s' % (NAME[s.dev], l.strip()[:200]))
        s.done = True
    def wait(s, t=300): s.p.wait(t); time.sleep(.3); return s
    def until(s, prefix, t=120):
        e = time.time() + t
        while time.time() < e:
            for x in s.lines:
                if x[1].startswith(prefix): return x
            time.sleep(.1)
        raise RuntimeError('no %s from %s' % (prefix, NAME[s.dev]))
    def val(s, prefix, key='position'):
        return [float(re.search(key + r'=(\d+)', l).group(1)) / 1000 for _, l in s.lines if l.startswith(prefix)]
def play(dev, title, wait=True, **k):
    s = Step(dev, step='play', title=title, **k); return s.wait() if wait else s
def watch(dev, title, seconds, wait=True):
    s = Step(dev, step='watch', title=title, seconds=seconds); return s.wait() if wait else s
results = []
def expect(what, ok, detail=''):
    results.append((what, bool(ok))); note('%s %s %s' % ('ok  ' if ok else 'FAIL', what, detail))
near = lambda a, b, t=13: a is not None and abs(a - b) <= t
def reset(title):
    for s in (srv, other):
        s.set(title, 0, False)
def running(a, b, title, at):
    '''a plays, b has been open since before; b must have a's place while a still plays, and then continue from it.'''
    w = watch(b, title, 95, wait=False); w.until('has')
    time.sleep(8)
    p = play(a, title, wait=False, start='beginning', seek=at, seconds=62, end='stop')
    stop = p.until('stopping', 150); p.wait(); w.wait(); end = float(re.search(r'position=(\d+)', stop[1]).group(1)) / 1000
    seen = [(t, float(re.search(r'position=(\d+)', l).group(1)) / 1000, l) for t, l in w.lines if l.startswith('has')]
    live = [x for x in seen if x[0] < stop[0] and x[1] >= at]
    expect('%s %s running has %s place while %s plays' % (title, NAME[b], NAME[a], NAME[a]), live, live and '%.0f s, %.0f s before the stop' % (live[0][1], stop[0] - live[0][0]) or seen[-1][2])
    expect('%s server has the stop' % title, near(server(title)['pos'], end, 3), end)
    expect('%s %s running has the last place' % (title, NAME[b]), near(seen[-1][1], end), seen[-1][1])
    expect('%s %s Home continues it' % (title, NAME[b]), 'homeContinues=true' in seen[-1][2])
    q = play(b, title, start='resume', seconds=8, end='stop'); st = q.val('started')[0]
    expect('%s %s resumes there' % (title, NAME[b]), near(st, end), '%.1f of %.1f' % (st, end))
    back = q.val('after')[0]; expect('%s server has %s place' % (title, NAME[b]), near(server(title)['pos'], back, 3), back)
    r = watch(a, title, 14); expect('%s %s, started again, has it' % (title, NAME[a]), near(r.val('has')[-1], back, 3), r.val('has'))
    return back
F, L, E, K = 'Night Drive', 'Long Haulers', 'Safe Harbour 1x01', 'Little Engine'

def S1(): running(A, B, F, 600)
def S2(): running(B, A, F, 1300)
def S3(): running(A, B, E, 700); running(B, A, E, 1500)
def S4():
    p = play(A, F, wait=False, start='beginning', seek=1700, seconds=26, end='hold'); p.until('holding', 120)
    subprocess.run(['adb', '-s', A, 'shell', 'run-as', PKG, 'sh', '-c', "'kill -9 $(pidof %s)'" % PKG]); p.wait(); note('   A killed')
    sv = server(F)['pos']; expect('killed: server has what was sent', near(sv, 1726, 15), sv)
    q = play(B, F, start='resume', seconds=6, end='stop'); expect('killed: B continues there', near(q.val('started')[0], sv), q.val('started'))
    r = watch(A, F, 14); expect('killed: A, started again, has the last place', near(r.val('has')[-1], q.val('after')[0], 3), r.val('has'))
def S5():
    reset(L); p = play(A, L, start='beginning', seek=300, seconds=12, end='stop'); at = p.val('after')[0]
    expect('early: A keeps its place', near(at, 312), at); sv = server(L)['pos']; expect('early: server has it', near(sv, at, 3), sv)
    r = watch(A, L, 45); expect('early: A, started again and checked again, keeps it', near(r.val('has')[-1], at, 3), r.val('has'))
    q = play(B, L, start='resume', seconds=6, end='stop'); expect('early: B resumes there', near(q.val('started')[0], at), q.val('started'))
    r = watch(A, L, 14); expect('early: and back', near(r.val('has')[-1], q.val('after')[0], 3), r.val('has'))
def S6():
    srv.set(F, 1500); r = watch(B, F, 12); expect('zero: B has 1500 first', near(r.val('has')[-1], 1500, 3), r.val('has'))
    w = watch(B, F, 75, wait=False); w.until('has'); time.sleep(6); srv.set(F, 0); w.wait()
    expect('zero: gone back to the beginning on the server, B follows', w.val('has')[-1] == 0, w.lines[-1][1])
    r = watch(A, F, 14); expect('zero: so does A', r.val('has')[-1] == 0, r.val('has'))
def S7():
    srv.set(F, 900); watch(A, F, 12); watch(B, F, 12)
    mode(B, 'refuse'); r = watch(B, F, 25); expect('away: B keeps its place', near(r.val('has')[-1], 900, 3), r.val('has'))
    p = play(A, F, start='resume', seek=1200, seconds=14, end='stop'); end = p.val('after')[0]
    r = watch(B, F, 20, wait=False); time.sleep(9); mode(B, 'ok'); r.wait(); r = watch(B, F, 14); expect('away: B has it when the server is back', near(r.val('has')[-1], end, 3), r.val('has'))
    # Late: the answer about where the work stands comes after the viewer has begun.
    srv.set(F, 2000); mode(B, 'items:6'); q = play(B, F, start='resume', seconds=24, end='stop'); mode(B, 'ok')
    expect('late: B starts at what it knows and does not lose it', q.val('started')[0] > end - 13, q.val('started')); sv = server(F)['pos']; expect('late: nothing was set to zero', sv > 800 and q.val('after')[0] > 800, (sv, q.val('after')))
    # The stop is lost: the server is away as it is made.
    p = play(A, F, wait=False, start='beginning', seek=600, seconds=16, end='stop'); p.until('started'); time.sleep(13); mode(A, 'refuse'); p.wait(); held = p.val('after')[0]; server(F)
    mode(A, 'ok'); r = watch(A, F, 20); expect('lost stop: A keeps its place', near(r.val('has')[-1], held, 3), (held, r.val('has'))); sv = server(F)['pos']; expect('lost stop: server is told when it is back', near(sv, held, 3), (sv, held))
    r = watch(B, F, 14); expect('lost stop: B has it', near(r.val('has')[-1], held, 3), r.val('has'))
def S10():
    # Stale: the answer is what the server said before this device went on; it arrives after.
    srv.set(F, 1000); watch(B, F, 10); watch(A, F, 10)
    mode(B, 'stale:6'); q = play(B, F, start='resume', seek=1500, seconds=45, end='stop'); mode(B, 'ok'); end = q.val('after')[0]
    expect('stale: B keeps the place it went on to', near(end, 1545, 15), q.val('after')); low = [x for x in q.val('playing', ' position')] if False else [float(re.findall(r'position=(\d+)', l)[1]) / 1000 for _, l in q.lines if l.startswith('playing')]
    expect('stale: never back to 1000 once past it', all(b >= a - 2 for a, b in zip(low, low[1:])), (low[:3], low[-1])); sv = server(F)['pos']; expect('stale: server has the last place', near(sv, end, 3), (sv, end))
    r = watch(B, F, 45); expect('stale: B, started again and checked, still has it', near(r.val('has')[-1], end, 3), r.val('has')); r = watch(A, F, 14); expect('stale: A agrees', near(r.val('has')[-1], end, 3), r.val('has'))
def S11():
    # Late, told apart: the server has a newer place since B's last answer. In time it is where B starts; too late it is not, and B is not held up.
    for lag, expected in (('lag:0.4', 2000), ('lag:8', 900)):
        mode(B, 'ok'); srv.set(F, 900); watch(A, F, 10); watch(B, F, 10)
        q = play(B, F, wait=False, start='resume', hold=6, seconds=5, end='stop'); q.until('before', 60); srv.set(F, 2000); mode(B, lag); q.wait(); mode(B, 'ok')
        took = q.until('started')[0] - q.until('asked')[0]
        expect('late %s: B starts at %d' % (lag, expected), near(q.val('started')[0], expected), q.val('started')); expect('late %s: not held up' % lag, took < 6.5, '%.1f s from Play to playing' % took); server(F)
def S12():
    # The control of reporting: A's reports do not reach the server.
    srv.set(F, 500); watch(A, F, 10); watch(B, F, 10); mode(A, 'mute'); p = play(A, F, start='beginning', seek=1400, seconds=14, end='stop'); end = p.val('after')[0]
    expect('muted: server does not have it', near(server(F)['pos'], 500, 1)); r = watch(B, F, 40); expect('muted: B does not', near(r.val('has')[-1], 500, 1), r.val('has'))
    mode(A, 'ok'); watch(A, F, 20); expect('muted no more: server is told', near(server(F)['pos'], end, 3)); r = watch(B, F, 14); expect('muted no more: B has it', near(r.val('has')[-1], end, 3), r.val('has'))
def S13():
    for skew in [int(x) for x in os.environ.get("SKEW", "3 -3").split()]:
        ms = int((time.time() + skew * 3600) * 1000); subprocess.run(['adb', '-s', A, 'shell', 'settings put global auto_time 0; cmd alarm set-time %d' % ms], capture_output=True)
        got = subprocess.run(['adb', '-s', A, 'shell', 'date +%s'], capture_output=True, text=True).stdout.strip(); off = (int(got) - time.time()) / 3600; note('   A clock is %.2f h from the server' % off); expect('skew %+d: the clock was set' % skew, abs(off - skew) < .1)
        srv.set(F, 300 + skew); watch(B, F, 10); watch(A, F, 10)
        p = play(A, F, start='beginning', seek=800, seconds=14, end='stop'); end = p.val('after')[0]; expect('skew %+d: server has A place' % skew, near(server(F)['pos'], end, 3)); r = watch(A, F, 45); expect('skew %+d: A keeps it through a check' % skew, near(r.val('has')[-1], end, 3), r.val('has'))
        q = play(B, F, start='resume', seek=1600, seconds=8, end='stop'); expect('skew %+d: B starts there' % skew, near(q.val('started')[0], end), q.val('started')); end = q.val('after')[0]
        r = watch(A, F, 45); expect('skew %+d: A has B place' % skew, near(r.val('has')[-1], end, 3), (r.val('has'), end))
    subprocess.run(['adb', '-s', A, 'shell', 'cmd alarm set-time %d; settings put global auto_time 1' % int(time.time() * 1000)], capture_output=True)
def S8():
    reset(F); watch(A, F, 10); p = play(A, F, start='beginning', seek=2388, seconds=20, end='stop'); sv = server(F); expect('finished: server counts it watched', sv['played'], sv)
    r = watch(B, F, 14); expect('finished: so does B', 'completed=true' in r.lines[-1][1] and 'continues=false' in r.lines[-1][1], r.lines[-1][1])
def S9():
    reset(K); watch(A, K, 10); Step(B, step='profile', name='Second').wait(); Step(B, step='connect', url='http://10.0.2.2:%d' % PROXY[B][0], user='second').wait()
    q = play(B, K, start='beginning', seek=500, seconds=14, end='stop'); end = q.val('after')[0]
    sv = server(K, other)['pos']; expect('profiles: the second account has it', near(sv, end, 3), (sv, end)); sv = server(K); expect('profiles: the first does not', sv['pos'] == 0, sv)
    r = watch(A, K, 14); expect('profiles: nor A', r.val('has')[-1] == 0, r.val('has'))
    Step(B, step='profile', name='Main').wait(); r = watch(B, K, 14); expect('profiles: nor B in the first profile', r.val('has')[-1] == 0, r.val('has'))
    p = play(A, K, start='beginning', seek=800, seconds=14, end='stop'); r = watch(B, K, 14); expect('profiles: the first profile has its own', near(r.val('has')[-1], p.val('after')[0], 3), r.val('has'))
    Step(B, step='profile', name='Second').wait(); r = watch(B, K, 14); expect('profiles: the second keeps its own', near(r.val('has')[-1], end, 3), r.val('has')); Step(B, step='profile', name='Main').wait()
def S0():
    for d in (A, B):
        mode(d, 'ok'); Step(d, step='connect', url='http://10.0.2.2:%d' % PROXY[d][0]).wait()
for t in (F, L, E, K) if not ONLY or 'S0' in ONLY else (): reset(t)
for f in (S0, S1, S2, S3, S4, S5, S6, S7, S10, S8, S9, S11, S12, S13):
    if ONLY and f.__name__ not in ONLY: continue
    note('--- ' + f.__name__)
    try: f()
    except Exception as e: expect('%s ran' % f.__name__, False, repr(e))
    for d in (A, B): subprocess.run(['adb', '-s', d, 'shell', 'am', 'force-stop', PKG])
note('%d of %d' % (sum(o for _, o in results), len(results))); note('failed: %s' % [w for w, o in results if not o])
