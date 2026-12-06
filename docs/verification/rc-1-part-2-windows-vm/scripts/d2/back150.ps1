$log = "Q:\logs\d2\b152-build.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
$p = Get-Process Reflux -ErrorAction SilentlyContinue
if ($p) { taskkill /pid $p.Id | Out-Null; $p.WaitForExit(15000) | Out-Null; Say "  Reflux closed (taskkill /pid): ended $($p.HasExited)" }
$s = Start-Process Q:\b150\setup-b150.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\d2\b150-reinstall.log' -PassThru -Wait
Say "=== the B-150 build put back (setup $((Get-FileHash Q:\b150\setup-b150.exe).Hash.Substring(0,16))...): exit $($s.ExitCode)"
