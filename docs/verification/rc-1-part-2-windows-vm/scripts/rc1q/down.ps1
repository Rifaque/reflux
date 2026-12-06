# Downgrade: Beta 3's published installer, silent, over 1.0.0-rc.1. Expected: refused (exit 7), nothing changed.
$log = "Q:\logs\rc1q\4-downgrade.txt"; $app = "$env:LOCALAPPDATA\Programs\Reflux"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
Say "=== downgrade, silent: $((Get-FileHash Q:\beta3-release-setup.exe).Hash) over $((Get-Item "$app\Reflux.exe").VersionInfo.FileVersion)"
$before = (Get-FileHash "$app\Reflux.exe").Hash
$s = Start-Process Q:\beta3-release-setup.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART','/LOG=Q:\logs\rc1q\4-downgrade-silent.log' -PassThru -Wait
Say "  exit $($s.ExitCode)"
Say "  Reflux.exe after: $((Get-Item "$app\Reflux.exe").VersionInfo.FileVersion), unchanged: $($before -eq (Get-FileHash "$app\Reflux.exe").Hash)"
Say "  set-aside folder present: $(Test-Path "$app\.previous")"
Say "=== done"
