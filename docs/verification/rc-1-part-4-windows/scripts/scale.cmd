@echo off
rem 3.12: the user's display scale (LogPixels: 144 = 150 %, 192 = 200 %), applied at the next sign-in.
powercfg /change monitor-timeout-ac 0 & powercfg /change standby-timeout-ac 0
reg add "HKCU\Control Panel\Desktop" /v Win8DpiScaling /t REG_DWORD /d 1 /f
reg add "HKCU\Control Panel\Desktop" /v LogPixels /t REG_DWORD /d %1 /f
reg query "HKCU\Control Panel\Desktop" /v LogPixels > Q:\logs\p4\scale-%1.txt
shutdown /r /t 2
