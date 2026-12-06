$log = "Q:\logs\d2\b152-build.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
Say "=== B-152 build: setup $((Get-FileHash Q:\b150\setup-b152.exe).Hash); Reflux running before: $([bool](Get-Process Reflux -ErrorAction SilentlyContinue))"
$s = Start-Process Q:\b150\setup-b152.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\d2\b152-install.log' -PassThru -Wait
Say "  installed over the B-150 build: exit $($s.ExitCode)"
