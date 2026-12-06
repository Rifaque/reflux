# Same version: 1.0.0-rc.1 over 1.0.0-rc.1, silent. Expected: installed again in place (mode 2), data kept.
$log = "Q:\logs\rc1q\6-again.txt"; $app = "$env:LOCALAPPDATA\Programs\Reflux"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
$setup = 'Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-setup.exe'
Say "=== same version, silent: $((Get-FileHash $setup).Hash) over $((Get-Item "$app\Reflux.exe").VersionInfo.FileVersion)"
$db = (Get-FileHash "$env:LOCALAPPDATA\Reflux\library.db").Hash
$s = Start-Process $setup -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\rc1q\6-again-silent.log' -PassThru -Wait
Say "  exit $($s.ExitCode)"
Say "  Reflux.exe after: $((Get-Item "$app\Reflux.exe").VersionInfo.FileVersion); library.db unchanged: $($db -eq (Get-FileHash "$env:LOCALAPPDATA\Reflux\library.db").Hash)"
Say "  set-aside folder present: $(Test-Path "$app\.previous")"
Say "=== done"
