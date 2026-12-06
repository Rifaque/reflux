Get-ChildItem -Recurse "$env:LOCALAPPDATA\Reflux" -File -ErrorAction SilentlyContinue | Where-Object { $_.Length -gt 500000 -and $_.Name -notmatch '\.db' } |
  ForEach-Object { "$($_.FullName.Replace($env:USERPROFILE, '%USERPROFILE%')) $($_.Length) bytes, written $($_.LastWriteTime.ToString('HH:mm:ss'))" } | Out-File Q:\logs\d2\download-on-disk.txt -Encoding utf8
"server reachable from the guest: $([bool](Test-NetConnection 10.0.2.2 -Port 8096 -InformationLevel Quiet -WarningAction SilentlyContinue))" | Out-File Q:\logs\d2\download-on-disk.txt -Append -Encoding utf8
