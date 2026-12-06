@echo off
set R=Q:\logs\p.txt
echo --- %TIME% >> %R%
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='Reflux.exe'\" | Select-Object ProcessId,ParentProcessId,@{n='MB';e={[int]($_.WorkingSetSize/1MB)}},ThreadCount,CreationDate | Format-List" >> %R% 2>&1
powershell -NoProfile -Command "Get-Process -Id (Get-CimInstance Win32_Process -Filter \"Name='Reflux.exe'\").ParentProcessId -ErrorAction SilentlyContinue | Select-Object Id,ProcessName | Format-Table" >> %R% 2>&1
echo done >> %R%
