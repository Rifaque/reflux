# B-026 fix, in the VM: install the fixed build over the installed one; the regression check (and a negative control with
# JDK 21's launcher); the close matrix; Setup and the uninstaller while Reflux runs and after it ends.
$global:Log = "Q:\logs\b026\fix.txt"
. "$PSScriptRoot\lib.ps1"
$Setup = "$PSScriptRoot\setup-fix.exe"
Say "=== B-026 fix: $((Get-FileHash $Setup -Algorithm SHA256).Hash) setup-fix.exe"

# The installed Reflux as Setup left it (the prototype's launcher put back), then the fixed build over it.
& "$PSScriptRoot\swap.ps1" -Mode original | ForEach-Object { Say "  $_" }
New-Item -ItemType Directory -Force C:\b026 | Out-Null
Copy-Item $Exe C:\b026\Reflux-jdk21.exe -Force   # JDK 21's launcher, for the negative control
$s = Start-Process $Setup -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', '/LOG=Q:\logs\b026\fix-install.log' -PassThru -Wait
Say "  the fixed build installed over the installed one: exit $($s.ExitCode)"
$v = (Get-Item $Exe).VersionInfo
Say "  installed Reflux.exe: $((Get-Item $Exe).Length) bytes, FileVersion $($v.FileVersion), FileDescription $($v.FileDescription); cfg: $((Get-Content "$App\app\Reflux.cfg" -TotalCount 2) -join ' / ')"
Say "  left from the prototype: $(@(Get-ChildItem $App -Filter '*.jdk21'; Get-ChildItem "$App\app" -Filter '*.orig').Name -join ', ')"

# The regression check on the archive, and on the same archive with JDK 21's launcher (it must fail).
Say "=== the regression check on the fixed archive"
powershell -ExecutionPolicy Bypass -File "$PSScriptRoot\check_windows_lifecycle.ps1" -Archive "$PSScriptRoot\archive-fix.zip" -Rounds 3 2>&1 | ForEach-Object { Say "  $_" }
Say "  exit $LASTEXITCODE"
$bad = "C:\b026\archive-jdk21-launcher.zip"
if (Test-Path C:\b026\Reflux-jdk21.exe) {
  Remove-Item -Recurse -Force C:\b026\bad -ErrorAction SilentlyContinue
  Expand-Archive "$PSScriptRoot\archive-fix.zip" C:\b026\bad
  $top = (Get-ChildItem C:\b026\bad -Directory | Select-Object -First 1).FullName
  Copy-Item C:\b026\Reflux-jdk21.exe "$top\Reflux.exe" -Force
  (Get-Content "$top\app\Reflux.cfg") | Where-Object { $_ -ne 'win.norestart=true' } | Set-Content "$top\app\Reflux.cfg" -Encoding ascii
  Remove-Item $bad -ErrorAction SilentlyContinue
  Compress-Archive -Path $top -DestinationPath $bad
  Say "=== negative control: the same archive with JDK 21's launcher and no win.norestart (the check must fail)"
  powershell -ExecutionPolicy Bypass -File "$PSScriptRoot\check_windows_lifecycle.ps1" -Archive $bad -Rounds 1 2>&1 | ForEach-Object { Say "  $_" }
  Say "  exit $LASTEXITCODE"
  Remove-Item "$App\Reflux.exe.jdk21", "$App\app\Reflux.cfg.orig" -ErrorAction SilentlyContinue
}

# Setup and the uninstaller while the installed Reflux runs, then after it has ended.
Say "=== Setup and the uninstaller while Reflux runs"
$r = Start-Reflux "C:\b026\home-setup"
Start-Sleep 15
Show-Tree 'running'
$s = Start-Process $Setup -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', '/LOG=Q:\logs\b026\fix-setup-running.log' -PassThru -Wait
Say "  Setup while Reflux runs: exit $($s.ExitCode) (7: refused); Reflux still running: $(-not $r.app.HasExited)"
$u = Start-Process "$App\unins000.exe" -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', '/LOG=Q:\logs\b026\fix-uninstall-running.log' -PassThru -Wait
Start-Sleep 3
Say "  the uninstaller while Reflux runs: exit $($u.ExitCode); Reflux still running: $(-not $r.app.HasExited); Reflux.exe present: $(Test-Path $Exe)"
$t0 = Get-Date
taskkill /pid $r.app.Id 2>&1 | ForEach-Object { Say "  $_" }
Watch-Exit $r 30 $t0
$s = Start-Process $Setup -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', '/LOG=Q:\logs\b026\fix-setup-after.log' -PassThru -Wait
Say "  Setup after Reflux ended: exit $($s.ExitCode)"
Say "=== done"

