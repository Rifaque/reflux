$o = "Q:\logs\d2\diag.txt"
"--- $(Get-Date -Format HH:mm:ss.fff)" | Out-File $o -Encoding utf8
Get-CimInstance Win32_Process -Filter "Name='Reflux.exe'" | Select-Object ProcessId,ParentProcessId,ThreadCount,WorkingSetSize,CommandLine | Format-List | Out-File $o -Append -Encoding utf8
Get-ChildItem "$env:LOCALAPPDATA\Reflux" -ErrorAction SilentlyContinue | Out-File $o -Append -Encoding utf8
Get-Content "$env:LOCALAPPDATA\Reflux\reflux.log" -ErrorAction SilentlyContinue | Out-File $o -Append -Encoding utf8
Get-WinEvent -FilterHashtable @{LogName='Application'; StartTime=(Get-Date).AddMinutes(-10)} -ErrorAction SilentlyContinue | Where-Object { $_.Message -match 'Reflux|java|jvm' } | Select-Object TimeCreated,Id,ProviderName,Message | Format-List | Out-File $o -Append -Encoding utf8
$lnk = (New-Object -ComObject WScript.Shell).CreateShortcut("$env:APPDATA\Microsoft\Windows\Start Menu\Programs\Reflux.lnk"); "lnk: $($lnk.TargetPath) | $($lnk.WorkingDirectory) | $($lnk.Arguments)" | Out-File $o -Append -Encoding utf8
"done" | Out-File $o -Append -Encoding utf8
