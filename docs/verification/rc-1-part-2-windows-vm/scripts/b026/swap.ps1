# Puts the prototype launcher in place: mode 'restart' (JDK 25 launcher, cfg unchanged), 'norestart' (plus win.norestart=true), 'original'.
param([string]$Mode)
$App = "$env:LOCALAPPDATA\Programs\Reflux"
if (-not (Test-Path "$App\Reflux.exe.jdk21")) { Copy-Item "$App\Reflux.exe" "$App\Reflux.exe.jdk21"; Copy-Item "$App\app\Reflux.cfg" "$App\app\Reflux.cfg.orig" }
Copy-Item "$App\app\Reflux.cfg.orig" "$App\app\Reflux.cfg" -Force
if ($Mode -eq 'original') { Copy-Item "$App\Reflux.exe.jdk21" "$App\Reflux.exe" -Force }
else {
  Copy-Item "$PSScriptRoot\proto\Reflux.exe" "$App\Reflux.exe" -Force
  if ($Mode -eq 'norestart') { (Get-Content "$App\app\Reflux.cfg") -replace '^\[Application\]$', "[Application]`r`nwin.norestart=true" | Set-Content "$App\app\Reflux.cfg" -Encoding ascii }
}
"launcher now: $((Get-Item "$App\Reflux.exe").Length) bytes; cfg head: $((Get-Content "$App\app\Reflux.cfg" -TotalCount 2) -join ' / ')"
