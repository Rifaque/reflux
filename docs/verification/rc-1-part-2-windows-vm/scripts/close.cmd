@rem See close.ps1.
powershell -NoProfile -ExecutionPolicy Bypass -File Q:\close.ps1 >> %1 2>&1
timeout /t 15 /nobreak > nul
tasklist /fi "imagename eq Reflux.exe" >> %1 2>&1
