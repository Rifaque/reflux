# Closes Reflux as its window's X does: a close to the application (the Reflux.exe whose parent is a Reflux.exe), never to the launcher.
$r = @(Get-CimInstance Win32_Process -Filter "Name='Reflux.exe'")
$ids = $r.ProcessId
foreach ($p in $r | Where-Object { $ids -contains $_.ParentProcessId }) { "closing application $($p.ProcessId)"; taskkill /pid $p.ProcessId 2>&1 }
