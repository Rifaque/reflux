# Reinstall 1.0.0-rc.1 over the kept data, then B-026's lifecycle check on the same build's archive.
$log = "Q:\logs\rc1q\9-final.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
$setup = 'Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-setup.exe'
Say "=== reinstall: $((Get-FileHash $setup).Hash)"
$s = Start-Process $setup -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\rc1q\9-reinstall.log' -PassThru -Wait
Say "  exit $($s.ExitCode); Reflux.exe $((Get-Item "$env:LOCALAPPDATA\Programs\Reflux\Reflux.exe").VersionInfo.FileVersion)"
Say "=== the lifecycle check (B-026) on $((Get-FileHash Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-windows-x64.zip).Hash)"
powershell -ExecutionPolicy Bypass -File Q:\rc1q\check_windows_lifecycle.ps1 -Archive Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-windows-x64.zip 2>&1 | ForEach-Object { Say "  $_" }
Say "  exit $LASTEXITCODE"
Say "=== done"
