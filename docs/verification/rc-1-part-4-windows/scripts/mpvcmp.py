"""B-164 comparator: plays a file through Reflux's own libmpv-2.dll in mpv's own window (not embedded in Reflux) and
prints the counters Reflux's timing log reads, every 10 s.

usage: python -I mpvcmp.py <libmpv-2.dll> <file> <seconds> [opt=value ...]
"""
import ctypes, sys, time

dll, path, seconds = sys.argv[1], sys.argv[2], float(sys.argv[3])
opts = dict(a.split("=", 1) for a in sys.argv[4:])
mpv = ctypes.CDLL(dll)
mpv.mpv_create.restype = ctypes.c_void_p
mpv.mpv_initialize.argtypes = [ctypes.c_void_p]
mpv.mpv_set_option_string.argtypes = [ctypes.c_void_p, ctypes.c_char_p, ctypes.c_char_p]
mpv.mpv_command.argtypes = [ctypes.c_void_p, ctypes.POINTER(ctypes.c_char_p)]
mpv.mpv_get_property_string.argtypes = [ctypes.c_void_p, ctypes.c_char_p]
mpv.mpv_get_property_string.restype = ctypes.c_void_p
mpv.mpv_free.argtypes = [ctypes.c_void_p]
mpv.mpv_terminate_destroy.argtypes = [ctypes.c_void_p]

h = mpv.mpv_create()
base = {"config": "no", "terminal": "no", "osc": "no", "input-default-bindings": "no", "keep-open": "yes",
        "hwdec": "d3d11va", "vo": "gpu-next", "video-sync": "audio", "audio-fallback-to-null": "yes"}
base.update(opts)
for k, v in base.items():
    rc = mpv.mpv_set_option_string(h, k.encode(), v.encode())
    if rc < 0:
        print(f"option {k}={v} refused ({rc})")
assert mpv.mpv_initialize(h) >= 0


def prop(name):
    p = mpv.mpv_get_property_string(h, name.encode())
    if not p:
        return "-"
    s = ctypes.cast(p, ctypes.c_char_p).value.decode(errors="replace")
    mpv.mpv_free(p)
    return s


args = (ctypes.c_char_p * 3)(b"loadfile", path.encode(), None)
mpv.mpv_command(h, args)
print("options: " + " ".join(f"{k}={v}" for k, v in base.items() if k in ("vo", "hwdec", "video-sync", "fullscreen", "fs-screen", "screen")))
names = ["time-pos", "frame-drop-count", "decoder-frame-drop-count", "vo-delayed-frame-count", "mistimed-frame-count",
         "avsync", "display-fps", "estimated-display-fps", "vsync-ratio", "vsync-jitter", "display-sync-active",
         "container-fps", "hwdec-current", "current-vo", "video-speed-correction", "audio-speed-correction"]
start = time.monotonic()
while True:
    time.sleep(10)
    t = time.monotonic() - start
    print(f"t={t:.0f}s " + " ".join(f"{n}={prop(n)}" for n in names), flush=True)
    if t >= seconds:
        break
mpv.mpv_terminate_destroy(h)
