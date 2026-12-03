# The packaged application on a Windows desktop of its own: nothing of it is on the desktop the person uses, and nothing is typed or clicked there.
import ctypes as C, ctypes.wintypes as W, threading, queue, os
u0=C.WinDLL("user32");u0.SetProcessDpiAwarenessContext.argtypes=[C.c_void_p];u0.SetProcessDpiAwarenessContext(C.c_void_p(-4))
u=C.WinDLL('user32',use_last_error=True);k=C.WinDLL('kernel32',use_last_error=True);g=C.WinDLL('gdi32')
u.CreateDesktopW.restype=C.c_void_p;u.CreateDesktopW.argtypes=[W.LPCWSTR,C.c_void_p,C.c_void_p,W.DWORD,W.DWORD,C.c_void_p]
u.SetThreadDesktop.argtypes=[C.c_void_p]
DESK='reflux-accept'
class SI(C.Structure): _fields_=[('cb',W.DWORD),('r',W.LPWSTR),('lpDesktop',W.LPWSTR),('title',W.LPWSTR)]+[(n,W.DWORD) for n in 'x y xs ys xc yc fill flags'.split()]+[('show',W.WORD),('cr2',W.WORD),('r2',C.c_void_p),('i',W.HANDLE),('o',W.HANDLE),('e',W.HANDLE)]
class PI(C.Structure): _fields_=[('hp',W.HANDLE),('ht',W.HANDLE),('pid',W.DWORD),('tid',W.DWORD)]
class BIH(C.Structure): _fields_=[('s',W.DWORD),('w',W.LONG),('h',W.LONG),('p',W.WORD),('b',W.WORD),('c',W.DWORD),('i',W.DWORD),('x',W.LONG),('y',W.LONG),('u',W.DWORD),('m',W.DWORD)]
for f,a,r in (('GetDC',[W.HWND],W.HDC),('PrintWindow',[W.HWND,W.HDC,W.UINT],W.BOOL),('ReleaseDC',[W.HWND,W.HDC],C.c_int)): getattr(u,f).argtypes=a;getattr(u,f).restype=r
g.CreateCompatibleDC.restype=W.HDC;g.CreateCompatibleDC.argtypes=[W.HDC];g.CreateCompatibleBitmap.restype=W.HBITMAP;g.CreateCompatibleBitmap.argtypes=[W.HDC,C.c_int,C.c_int]
g.SelectObject.argtypes=[W.HDC,W.HGDIOBJ];g.SelectObject.restype=W.HGDIOBJ;g.GetDIBits.argtypes=[W.HDC,W.HBITMAP,W.UINT,W.UINT,C.c_void_p,C.c_void_p,W.UINT];g.DeleteObject.argtypes=[W.HGDIOBJ];g.DeleteDC.argtypes=[W.HDC]
u.PostMessageW.argtypes=[W.HWND,W.UINT,C.c_size_t,C.c_ssize_t];u.GetWindowRect.argtypes=[W.HWND,C.c_void_p];u.SendMessageTimeoutW.argtypes=[W.HWND,W.UINT,C.c_size_t,C.c_ssize_t,W.UINT,W.UINT,C.c_void_p]
EN=C.WINFUNCTYPE(W.BOOL,W.HWND,W.LPARAM)
class Desk:
    def __init__(s):
        s.h=u.CreateDesktopW(DESK,None,None,0,0x10000000,None); assert s.h,C.get_last_error()
        s.q=queue.Queue();threading.Thread(target=s.run,daemon=True).start()
    def run(s):
        assert u.SetThreadDesktop(s.h),C.get_last_error()
        while True:
            f,o=s.q.get()
            try:o.put((f(),None))
            except Exception as e:o.put((None,e))
    def do(s,f):
        o=queue.Queue();s.q.put((f,o));r,e=o.get()
        if e:raise e
        return r
    def start(s,exe,env):
        si=SI();si.cb=C.sizeof(SI);si.lpDesktop='WinSta0'+chr(92)+DESK;pi=PI()
        e=dict(os.environ);e.update(env);blk=C.create_unicode_buffer(''.join(f'{a}={b}\0' for a,b in sorted(e.items(),key=lambda x:x[0].upper()))+'\0')
        ok=k.CreateProcessW(None,C.create_unicode_buffer(f'"{exe}"'),None,None,False,0x400|0x8000000,blk,os.path.dirname(exe),C.byref(si),C.byref(pi))
        assert ok,C.get_last_error()
        k.CloseHandle(pi.hp);k.CloseHandle(pi.ht);return pi.pid
    def wins(s):
        def f():
            r=[]
            def cb(h,l):
                b=C.create_unicode_buffer(200);u.GetWindowTextW(h,b,200)
                if u.IsWindowVisible(h) and b.value: r.append((h,b.value))
                return True
            u.EnumDesktopWindows(C.c_void_p(s.h),EN(cb),0);return r
        return s.do(f)
    def close(s,h): s.do(lambda:u.PostMessageW(h,0x10,0,0))
    def shot(s,h,path):
        def f():
            from PIL import Image
            r=W.RECT();u.GetWindowRect(h,C.byref(r));w,hh=r.right-r.left,r.bottom-r.top
            d=u.GetDC(None);m=g.CreateCompatibleDC(d);b=g.CreateCompatibleBitmap(d,w,hh);g.SelectObject(m,b)
            ok=u.PrintWindow(h,m,2);bi=BIH();bi.s=C.sizeof(BIH);bi.w=w;bi.h=-hh;bi.p=1;bi.b=32
            buf=C.create_string_buffer(w*hh*4);g.GetDIBits(m,b,0,hh,buf,C.byref(bi),0);g.DeleteObject(b);g.DeleteDC(m);u.ReleaseDC(None,d)
            im=Image.frombuffer('RGB',(w,hh),buf,'raw','BGRX',0,1);im.save(path);return ok,w,hh
        return s.do(f)
u.ChildWindowFromPointEx.argtypes=[W.HWND,W.POINT,W.UINT];u.ChildWindowFromPointEx.restype=W.HWND
u.MapWindowPoints.argtypes=[W.HWND,W.HWND,C.c_void_p,W.UINT];u.ClientToScreen.argtypes=[W.HWND,C.c_void_p];u.SetWindowPos.argtypes=[W.HWND,W.HWND]+[C.c_int]*4+[W.UINT]
def click(d,h,x,y):
    # x, y in the captured window; posted to this window alone, on its own desktop.
    def f():
        r=W.RECT();u.GetWindowRect(h,C.byref(r));t=h;sx,sy=r.left+x,r.top+y
        while True:
            p=W.POINT(sx,sy);u.MapWindowPoints(None,t,C.byref(p),1);n=u.ChildWindowFromPointEx(t,p,0)
            if not n or n==t:break
            t=n
        p=W.POINT(sx,sy);u.MapWindowPoints(None,t,C.byref(p),1);l=(p.y<<16)|(p.x&0xffff)
        import time;b=C.create_unicode_buffer(80);u.GetClassNameW(t,b,80);print('click',b.value,p.x,p.y);u.PostMessageW(t,0x200,0,l);time.sleep(.15);u.PostMessageW(t,0x200,0,l);time.sleep(.15);u.PostMessageW(t,0x201,1,l);time.sleep(.08);u.PostMessageW(t,0x202,0,l)
    d.do(f)
