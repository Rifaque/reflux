# B-231: the Reflux and Java processes, every 200 ms, to <dir>\processes.txt, until Windows ends this script. Each line is
# written and closed at once, so the last one survives the restart. A line is written when the set changes, and once a
# second regardless, so that the log shows how long it was itself alive.
param([Parameter(Mandatory)][string]$Dir)
$file = Join-Path $Dir 'processes.txt'
$last = ''; $beat = [Diagnostics.Stopwatch]::StartNew()
while ($true) {
  $now = @(Get-CimInstance Win32_Process -Filter "Name='Reflux.exe' OR Name='java.exe' OR Name='javaw.exe'" |
    Sort-Object ProcessId | ForEach-Object { "$($_.Name):$($_.ProcessId)<$($_.ParentProcessId)" }) -join ' '
  if ($now -ne $last -or $beat.Elapsed.TotalSeconds -ge 1) {
    [IO.File]::AppendAllText($file, "$([DateTime]::UtcNow.ToString('HH:mm:ss.fff'))Z  $(if ($now) { $now } else { '(none)' })`r`n")
    $last = $now; $beat.Restart()
  }
  Start-Sleep -Milliseconds 200
}
