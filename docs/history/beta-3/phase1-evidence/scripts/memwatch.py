import ctypes,time,subprocess,sys
class M(ctypes.Structure): _fields_=[('l',ctypes.c_ulong),('load',ctypes.c_ulong)]+[(n,ctypes.c_ulonglong) for n in 'tp ap tpf apf tv av e'.split()]
low=99e9
while True:
    m=M();m.l=ctypes.sizeof(M);ctypes.windll.kernel32.GlobalMemoryStatusEx(ctypes.byref(m));f=m.ap/2**30
    open(sys.argv[1],'a').write(time.strftime('%H:%M:%S ')+'free %.1f GB\n'%f)
    if f<5:
        open(sys.argv[1],'a').write('BELOW 5 GB: ending the emulators\n')
        for s in('emulator-5554','emulator-5556'): subprocess.run(['adb','-s',s,'emu','kill'])
        break
    time.sleep(10)
