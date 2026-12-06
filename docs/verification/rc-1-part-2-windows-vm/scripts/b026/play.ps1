# B-026 with something playing: starts the installed Reflux on its own library (the guest's %LOCALAPPDATA%\Reflux), waits
# while a film is started by keys from the host, then on Q:\b026\go closes it one way and watches it end.
param([string]$Case, [int]$Wait = 600)
$global:Log = "Q:\logs\b026\play-$Case.txt"
. "$PSScriptRoot\lib.ps1"
Remove-Item "$PSScriptRoot\go" -ErrorAction SilentlyContinue
Say "=== $Case, with a film playing (the guest's own library)"
$l = Start-Process -FilePath $Exe -PassThru; $null = $l.Handle
$deadline = (Get-Date).AddSeconds(60)
while ((Get-Date) -lt $deadline) { $l.Refresh(); if ($l.MainWindowHandle -ne 0) { break }; Start-Sleep -Milliseconds 500 }
$r = @{ launcher = $l; app = $l }
Say "  started pid $($l.Id); waiting for the go"
$deadline = (Get-Date).AddSeconds($Wait)
while ((Get-Date) -lt $deadline -and -not (Test-Path "$PSScriptRoot\go")) { Start-Sleep 1 }
Remove-Item "$PSScriptRoot\go" -ErrorAction SilentlyContinue
Show-Tree 'before'
$mpv = (Get-Process -Id $l.Id).Modules | Where-Object ModuleName -eq 'libmpv-2.dll'
Say "  libmpv-2.dll loaded in Reflux: $([bool]$mpv)"
$t0 = Get-Date
switch ($Case) {
  'taskkill_pid' { taskkill /pid $l.Id 2>&1 | ForEach-Object { Say "  $_" } }
  'taskkill_im' { taskkill /im Reflux.exe 2>&1 | ForEach-Object { Say "  $_" } }
  'sc_close' { Say "  SC_CLOSE to the window: $([W]::PostMessage($l.MainWindowHandle, 0x112, [IntPtr]0xF060, [IntPtr]::Zero))" }
}
Watch-Exit $r 30 $t0
Get-Content "$env:LOCALAPPDATA\Reflux\reflux.log" -Tail 6 | ForEach-Object { Say "  log: $_" }
Say "  reopening Reflux, to see what it kept"
Start-Process -FilePath $Exe
Say "=== done"
