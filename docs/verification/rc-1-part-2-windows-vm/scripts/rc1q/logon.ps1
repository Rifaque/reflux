# Whether the guest signs in by itself after a restart (values only; the password itself is never read out).
$k = Get-ItemProperty 'HKLM:\SOFTWARE\Microsoft\Windows NT\CurrentVersion\Winlogon'
"AutoAdminLogon=$($k.AutoAdminLogon); AutoLogonCount=$($k.AutoLogonCount); DefaultUserName set: $([bool]$k.DefaultUserName); DefaultPassword set: $($null -ne $k.DefaultPassword); time $((Get-Date).ToString('HH:mm:ss'))" |
  Out-File Q:\logs\rc1q\logon.txt -Encoding utf8
