# Watches the running Reflux while Task Manager's End task is used on it (by keys from the host); logs how it ends.
$global:Log = "Q:\logs\b026\taskmanager-end-task.txt"
. "$PSScriptRoot\lib.ps1"
$p = @(Get-Reflux)
$l = Get-Process -Id $p[0].ProcessId; $null = $l.Handle
Say "=== Task Manager, End task on Reflux ($($p.ProcessId -join ', '))"
Show-Tree 'before'
$deadline = (Get-Date).AddSeconds(180)
while ((Get-Date) -lt $deadline -and -not $l.HasExited) { Start-Sleep -Milliseconds 200 }
if ($l.HasExited) { Say ("  Reflux {0} ended at {1}, exit code {2}" -f $l.Id, $l.ExitTime.ToString('HH:mm:ss.fff'), $l.ExitCode) } else { Say "  Reflux still running after 180 s" }
Start-Sleep 1
$left = @(Get-Reflux); Say "  left: $($left.Count); installer's test: in use $([W]::InUse($Exe))"
Get-Content "$env:LOCALAPPDATA\Reflux\reflux.log" -Tail 2 | ForEach-Object { Say "  log: $_" }
Say "=== done"
