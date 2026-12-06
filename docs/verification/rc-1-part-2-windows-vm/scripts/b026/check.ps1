$global:Log = "Q:\logs\b026\check.txt"
. "$PSScriptRoot\lib.ps1"
Say "=== the regression check on the fixed archive (3 rounds)"
powershell -ExecutionPolicy Bypass -File "$PSScriptRoot\check_windows_lifecycle.ps1" -Archive "$PSScriptRoot\archive-fix.zip" -Rounds 3 2>&1 | ForEach-Object { Say "  $_" }
Say "  exit $LASTEXITCODE"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$bad = "C:\b026\archive-jdk21-launcher.zip"
Remove-Item -Recurse -Force C:\b026\bad, $bad -ErrorAction SilentlyContinue
[IO.Compression.ZipFile]::ExtractToDirectory("$PSScriptRoot\archive-fix.zip", "C:\b026\bad")
$top = (Get-ChildItem C:\b026\bad -Directory | Select-Object -First 1).FullName
Copy-Item C:\b026\Reflux-jdk21.exe "$top\Reflux.exe" -Force
(Get-Content "$top\app\Reflux.cfg") | Where-Object { $_ -ne 'win.norestart=true' } | Set-Content "$top\app\Reflux.cfg" -Encoding ascii
[IO.Compression.ZipFile]::CreateFromDirectory($top, $bad, 'Fastest', $true)
Say "=== negative control: that archive with JDK 21's launcher and no win.norestart (must fail); $((Get-Item $bad).Length) bytes"
powershell -ExecutionPolicy Bypass -File "$PSScriptRoot\check_windows_lifecycle.ps1" -Archive $bad -Rounds 1 2>&1 | ForEach-Object { Say "  $_" }
Say "  exit $LASTEXITCODE"
Say "=== done"
