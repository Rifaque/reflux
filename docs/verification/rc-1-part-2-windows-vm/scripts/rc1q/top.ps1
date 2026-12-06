# What the guest is busy with: CPU over 5 s per process, memory, and Reflux processes.
param([string]$Label = 'now')
$out = "Q:\logs\rc1q\top-$Label.txt"
$a = @{}; Get-Process | ForEach-Object { $a[$_.Id] = $_.TotalProcessorTime.TotalMilliseconds }
Start-Sleep 5
$rows = Get-Process | ForEach-Object { [pscustomobject]@{ Name = $_.Name; Id = $_.Id; CpuPct = [math]::Round((($_.TotalProcessorTime.TotalMilliseconds - $a[$_.Id]) / 5000 / [Environment]::ProcessorCount) * 100, 1); WsMB = [int]($_.WorkingSet64 / 1MB) } }
$os = Get-CimInstance Win32_OperatingSystem
"=== $Label $((Get-Date).ToString('HH:mm:ss')); free memory $([int]($os.FreePhysicalMemory/1024)) MB of $([int]($os.TotalVisibleMemorySize/1024)) MB; uptime $((Get-Date) - $os.LastBootUpTime)" | Out-File $out -Encoding utf8
$rows | Sort-Object CpuPct -Descending | Select-Object -First 15 | Format-Table -AutoSize | Out-String | Out-File $out -Append -Encoding utf8
Get-CimInstance Win32_Process -Filter "Name='Reflux.exe'" | ForEach-Object { "Reflux $($_.ProcessId) parent $($_.ParentProcessId) started $($_.CreationDate)" } | Out-File $out -Append -Encoding utf8
