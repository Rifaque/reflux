# B-150 build: install (Reflux was uninstalled, data kept: a reinstall), then the lifecycle check on its archive.
$log = "Q:\logs\d2\b150-build.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
Say "=== B-150 build: setup $((Get-FileHash Q:\b150\setup-b150.exe).Hash)"
$s = Start-Process Q:\b150\setup-b150.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\d2\b150-install.log' -PassThru -Wait
Say "  installed: exit $($s.ExitCode)"
Say "=== the lifecycle check on its archive"
powershell -ExecutionPolicy Bypass -File Q:\b150\check_windows_lifecycle.ps1 -Archive Q:\b150\archive-b150.zip 2>&1 | ForEach-Object { Say "  $_" }
Say "  exit $LASTEXITCODE"
Say "=== done"
