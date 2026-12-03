# HTTP proxy in front of the throwaway server, with availability that can be changed and a log of every request.
# Control: POST 127.0.0.1:CTRL/<mode>; modes: ok, refuse, slow:<s>, status:<code>, hang
import sys, json, time, threading, socket, http.client
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
LISTEN, CTRL, UP, LOG = int(sys.argv[1]), int(sys.argv[2]), int(sys.argv[3]), sys.argv[4]
once = {}; mode = {'m': 'ok'}; lock = threading.Lock(); live = {'s': None}; conns = set()
def log(**k):
    with lock, open(LOG, 'a') as f: f.write(json.dumps({'t': round(time.time(), 3), **k}) + '\n')
class H(BaseHTTPRequestHandler):
    protocol_version = 'HTTP/1.1'
    def log_message(self, *a): pass
    def handle_one(self):
        t = time.time(); m = mode['m']; path = self.path.split('?')[0]
        n = int(self.headers.get('Content-Length') or 0); body = self.rfile.read(n) if n else None
        try:
            if m.startswith('slow:'): time.sleep(float(m[5:]))
            if m.startswith('items:') or m == 'itemfail': time.sleep(1.5 if m != 'itemfail' else .4)
            if m.startswith('items:') and path.startswith('/Items'): time.sleep(float(m[6:]))
            if m == 'itemfail' and path.startswith('/Items') and time.time() - once.setdefault('x', time.time()) < 2.5:
                self.close_connection = True; log(mode=m, path=path, status='dropped'); return
            if m.startswith('lag:') and self.command == 'GET' and path == '/Items': time.sleep(float(m[4:]))
            if m == 'mute' and self.command == 'POST' and ('Sessions/Playing' in path or 'UserData' in path):
                self.send_response(204); self.send_header('Content-Length', '0'); self.end_headers(); log(mode=m, path=path, status='kept from the server'); return
            if m == 'hang':
                while mode['m'] == 'hang': time.sleep(.2)
                self.close_connection = True; log(mode=m, path=path, status='hung'); return
            if m.startswith('status:'):
                self.send_response(int(m[7:])); self.send_header('Content-Length', '0'); self.end_headers(); log(mode=m, path=path, status=int(m[7:])); return
            c = http.client.HTTPConnection('127.0.0.1', UP, timeout=120)
            h = {k: v for k, v in self.headers.items() if k.lower() not in ('connection', 'host')}
            c.request(self.command, self.path, body, h); r = c.getresponse()
            held = r.read() if m.startswith('stale:') and 'Items' in path else None
            if held is not None: time.sleep(float(m[6:]))
            self.send_response(r.status)
            for k, v in r.getheaders():
                if k.lower() not in ('transfer-encoding', 'connection', 'server', 'date'): self.send_header(k, v)
            cl = r.getheader('Content-Length')
            if held is not None:
                if cl is None: self.send_header('Content-Length', str(len(held)))
                self.end_headers(); self.wfile.write(held)
            elif cl is None: data = r.read(); self.send_header('Content-Length', str(len(data))); self.end_headers(); self.wfile.write(data)
            else:
                self.end_headers()
                while True:
                    b = r.read(65536)
                    if not b: break
                    self.wfile.write(b)
            log(mode=m, method=self.command, path=path, status=r.status, ms=int((time.time() - t) * 1000), body=(body or b'').decode('utf8', 'replace')[:300] if '/Sessions/Playing' in path or 'UserData' in path else None)
        except OSError as e:
            self.close_connection = True; log(mode=m, path=path, status='err', e=type(e).__name__)
    do_GET = do_POST = do_DELETE = do_HEAD = handle_one
class S(ThreadingHTTPServer):
    daemon_threads = True; allow_reuse_address = True
    def process_request(self, r, a): conns.add(r); super().process_request(r, a)
def up():
    if live['s'] is None:
        s = S(('0.0.0.0' if len(sys.argv) > 5 else '127.0.0.1', LISTEN), H); live['s'] = s; threading.Thread(target=s.serve_forever, kwargs={'poll_interval': .05}, daemon=True).start()
def down():
    s = live['s']; live['s'] = None
    if s: s.shutdown(); s.server_close()
    for c in list(conns):
        try: c.shutdown(socket.SHUT_RDWR); c.close()
        except OSError: pass
    conns.clear()
class C(BaseHTTPRequestHandler):
    def log_message(self, *a): pass
    def do_POST(self):
        m = self.path[1:]; once.clear(); mode['m'] = m
        down() if m == 'refuse' else up()
        log(control=m); self.send_response(204); self.end_headers()
up(); ThreadingHTTPServer(('127.0.0.1', CTRL), C).serve_forever()
