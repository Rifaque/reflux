# Copies the tail of Reflux's log, with the user folder masked.
param([string]$Label)
Get-Content "$env:LOCALAPPDATA\Reflux\reflux.log" -Tail 200 | ForEach-Object { $_.Replace($env:USERPROFILE, '%USERPROFILE%') } |
  Out-File "Q:\logs\rc1q\reflux-$Label.log" -Encoding utf8
