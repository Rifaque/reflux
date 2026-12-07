# B-154: the older-version warning over 1.0.0-rc.1 (local qualification build). Steps: prep, run, state, silent.
param([string]$step)
$log = "Q:\logs\rc1q\b154.txt"; $app = "$env:LOCALAPPDATA\Programs\Reflux"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
function State { if (Test-Path "$app\Reflux.exe") { "$((Get-Item "$app\Reflux.exe").VersionInfo.ProductVersion) $((Get-FileHash "$app\Reflux.exe").Hash.Substring(0,16))" } else { "not installed" } }
switch ($step) {
  'prep'   { Say "=== prep: rc.1 silent"; $s = Start-Process Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-setup.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART' -PassThru -Wait; Say "  exit $($s.ExitCode); installed: $(State)" }
  'run'    { Say "=== run b154 interactively over: $(State)"; Start-Process Q:\rc1q\b154-beta3-setup.exe }
  'state'  { Say "  state: $(State); setup running: $([bool](Get-Process | Where-Object { $_.ProcessName -like 'b154*' }))" }
  'silent' { Say "=== silent b154 over: $(State)"; $s = Start-Process Q:\rc1q\b154-beta3-setup.exe -ArgumentList '/VERYSILENT','/SUPPRESSMSGBOXES','/NORESTART' -PassThru -Wait; Say "  exit $($s.ExitCode); after: $(State)" }
}
