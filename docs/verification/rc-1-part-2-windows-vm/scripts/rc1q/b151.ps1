# B-151: starts the uninstaller while Reflux is open, then, after a wait, asks Reflux to close (no /f), so that the
# uninstaller's box can be answered with Try again once Reflux has gone.
$log = "Q:\logs\rc1q\8-b151.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
$app = "$env:LOCALAPPDATA\Programs\Reflux"
Say "=== B-151: Reflux processes $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count); starting the uninstaller"
$u = Start-Process "$app\unins000.exe" -ArgumentList '/LOG=Q:\logs\rc1q\8-uninstall.log' -PassThru
Start-Sleep 25
foreach ($p in @(Get-Process Reflux -ErrorAction SilentlyContinue)) { Say "  asking Reflux $($p.Id) to close: $(taskkill /pid $p.Id 2>&1)" }
Start-Sleep 5
Say "  Reflux processes now: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count); uninstaller still waiting: $(-not $u.HasExited)"
$u.WaitForExit(600000) | Out-Null
Say "  uninstaller ended (its own process; the real one runs from a temporary copy)"
Start-Sleep 20
Say "  Reflux.exe present: $(Test-Path "$app\Reflux.exe"); data folder present: $(Test-Path "$env:LOCALAPPDATA\Reflux"); library.db present: $(Test-Path "$env:LOCALAPPDATA\Reflux\library.db")"
Say "  start menu shortcut present: $(Test-Path "$env:APPDATA\Microsoft\Windows\Start Menu\Programs\Reflux.lnk")"
Say "  registry entry present: $(Test-Path 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\{4f0d1d0e-5d2b-4c7e-9a52-7f3b6c1e8a21}_is1')"
Say "=== done"
