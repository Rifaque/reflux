# RC 1 Part 4, the installer lifecycle in Reflux-QA-Windows-11 (a VM). Started from the host by typed keystrokes
# (Win+R, "Q:\p4\go.cmd <step> [arg]"); everything it sees goes to Q:\logs\p4\<step>.txt. The installers are on the shared
# folder: Q:\p4\cur-setup.exe and cur.zip (the commit under test, 0.9.0-beta.3, Windows 0.9.33),
# Q:\p4\QUALIFICATION-ONLY-1.0.0-rc.1-setup.exe (the same commit built with -Preflux.version=1.0.0-rc.1, Windows 1.0.61,
# never published) and Q:\p4\beta3-setup.exe (Beta 3's published installer). Reflux is closed as a person closes it: a close
# to its window (WM_CLOSE, what the title bar's X sends), never taskkill /im (B-026).
param([Parameter(Mandatory)][string]$Step, [string]$Arg = '')
$ErrorActionPreference = 'Continue'
$L = 'Q:\logs\p4'; New-Item -ItemType Directory $L -Force | Out-Null
$log = Join-Path $L "$Step$(if ($Arg) { '-' + $Arg }).txt"
$app = "$env:LOCALAPPDATA\Programs\Reflux"; $data = "$env:LOCALAPPDATA\Reflux"
$key = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\{4f0d1d0e-5d2b-4c7e-9a52-7f3b6c1e8a21}_is1'
$setups = @{ cur = 'Q:\p4\cur-setup.exe'; rc = 'Q:\p4\QUALIFICATION-ONLY-1.0.0-rc.1-setup.exe'; beta3 = 'Q:\p4\beta3-setup.exe' }
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
Add-Type @'
using System; using System.Runtime.InteropServices;
public static class W32 { [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l); }
'@

function State {
  if (Test-Path "$app\Reflux.exe") { $v = (Get-Item "$app\Reflux.exe").VersionInfo; Say "Reflux.exe: FileVersion $($v.FileVersion), ProductVersion $($v.ProductVersion), sha256 $((Get-FileHash "$app\Reflux.exe").Hash.Substring(0,16))" } else { Say "Reflux.exe: absent" }
  if (Test-Path "$app\app\Reflux.cfg") { Say "cfg: $((Get-Content "$app\app\Reflux.cfg" -TotalCount 2) -join ' / ')" }
  if (Test-Path $key) { $k = Get-ItemProperty $key; Say "Installed apps: DisplayName '$($k.DisplayName)', DisplayVersion '$($k.DisplayVersion)', Publisher '$($k.Publisher)', DisplayIcon set: $([bool]$k.DisplayIcon), location '$($k.InstallLocation.Replace($env:USERPROFILE,'%USERPROFILE%'))'" } else { Say "Installed apps: no entry" }
  $sm = @(Get-ChildItem "$env:APPDATA\Microsoft\Windows\Start Menu\Programs" -Recurse -Filter '*Reflux*' -ErrorAction SilentlyContinue)
  foreach ($s in $sm) { $l = (New-Object -ComObject WScript.Shell).CreateShortcut($s.FullName); Say "Start menu: $($s.Name) -> $($l.TargetPath.Replace($env:USERPROFILE,'%USERPROFILE%'))" }
  if (-not $sm) { Say "Start menu: none" }
  Say "desktop shortcuts: $(@(Get-ChildItem "$env:USERPROFILE\Desktop","$env:PUBLIC\Desktop" -Filter '*Reflux*' -ErrorAction SilentlyContinue).Count)"
  Say "Reflux processes: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count)"
  if (Test-Path $data) {
    $files = @(Get-ChildItem $data -Recurse -File -Force)
    Say "data folder: $($files.Count) files"
    foreach ($f in $files | Where-Object { $_.Name -like 'library.db*' -or $_.Name -like '*.properties' }) {
      $h = try { (Get-FileHash -LiteralPath $f.FullName -ErrorAction Stop).Hash.Substring(0,16) } catch { 'locked' }
      Say ("  {0} {1} bytes {2}" -f $f.FullName.Substring($data.Length), $f.Length, $h)
    }
  } else { Say "data folder: absent" }
}

function Install($which, $tag) {
  $s = $setups[$which]; Say "=== $which silently: $((Get-FileHash $s).Hash)"
  $p = Start-Process $s -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', "/LOG=$L\setup-$tag.log" -PassThru -Wait
  Say "  exit $($p.ExitCode)"; return $p.ExitCode
}

function Launch {
  $t = [Diagnostics.Stopwatch]::StartNew()
  $p = Start-Process "$app\Reflux.exe" -PassThru; $null = $p.Handle
  while ($t.Elapsed.TotalSeconds -lt 90) { $p.Refresh(); if ($p.MainWindowHandle -ne 0) { break }; Start-Sleep -Milliseconds 250 }
  Say "launched: window $($p.MainWindowHandle -ne 0) after $([math]::Round($t.Elapsed.TotalSeconds,1)) s, title '$($p.MainWindowTitle)'"
  return $p
}

function Close {
  $ps = @(Get-Process Reflux -ErrorAction SilentlyContinue)
  Say "closing: $($ps.Count) Reflux process(es)"
  foreach ($p in $ps) {
    if ($p.MainWindowHandle -eq 0) { Say "  $($p.Id) has no window"; continue }
    $null = $p.Handle; $t = [Diagnostics.Stopwatch]::StartNew()
    [void][W32]::PostMessage($p.MainWindowHandle, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
    $ended = $p.WaitForExit(30000)
    Say "  WM_CLOSE to $($p.Id): ended $ended in $([math]::Round($t.Elapsed.TotalSeconds,2)) s, exit code $(if ($ended) { $p.ExitCode } else { '-' })"
  }
  Start-Sleep 2; Say "  Reflux processes left: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count)"
}

function LogLines($n = 400) {
  if (Test-Path "$data\reflux.log") {
    Get-Content "$data\reflux.log" -Tail $n | ForEach-Object { $_.Replace($env:USERPROFILE, '%USERPROFILE%') } | Out-File (Join-Path $L "reflux-$Step$(if ($Arg) { '-' + $Arg }).log") -Encoding utf8
    Select-String -Path "$data\reflux.log" -Pattern 'started$|Reflux \d.*started|Video renderer|hwdec|decoder|audio|Profile|library' | Select-Object -Last 12 | ForEach-Object { Say "  log: $($_.Line.Replace($env:USERPROFILE,'%USERPROFILE%'))" }
  }
}

Say "=== $Step $Arg on $([Environment]::OSVersion.VersionString), $((Get-CimInstance Win32_OperatingSystem).Caption)"
switch ($Step) {
  'state'   { State }
  'install' { State; Install $Arg $Arg | Out-Null; State }
  'launch'  { $null = Launch; Start-Sleep 25; State; LogLines }
  'close'   { Close; State }
  'log'     { LogLines }
  'running' {
    # 3.9: Setup while Reflux runs says so and waits; silent: exit 7, nothing changed. Then after a normal close it proceeds.
    if (-not (Get-Process Reflux -ErrorAction SilentlyContinue)) { $null = Launch; Start-Sleep 15 }
    $before = (Get-FileHash "$app\Reflux.exe").Hash
    $e = Install 'cur' 'while-running'; Say "  Reflux.exe unchanged: $($before -eq (Get-FileHash "$app\Reflux.exe").Hash); still running: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count)"
    Close
    $e = Install 'cur' 'after-close'; State
  }
  'upgrade' {
    # 3.7: the newer version over the installed one, silent: same folder, data kept, no questions.
    Close; $db = if (Test-Path "$data\library.db") { (Get-FileHash "$data\library.db").Hash } else { 'none' }
    State; $e = Install $Arg "upgrade-$Arg"
    Say "  library.db unchanged by Setup: $($db -eq $(if (Test-Path "$data\library.db") { (Get-FileHash "$data\library.db").Hash } else { 'none' }))"; State
  }
  'downgrade' {
    # 3.8: an older version over a newer one, silent: refused with exit 7, nothing changed.
    Close; $before = (Get-FileHash "$app\Reflux.exe").Hash
    $e = Install $Arg "downgrade-$Arg"; Say "  Reflux.exe unchanged: $($before -eq (Get-FileHash "$app\Reflux.exe").Hash)"; State
  }
  'uninstall' {
    # 3.10: files and shortcuts gone; the data folder kept.
    Close; State
    $p = Start-Process "$app\unins000.exe" -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', "/LOG=$L\uninstall.log" -PassThru -Wait
    Say "uninstall exit $($p.ExitCode)"; Start-Sleep 5; Say "install folder present: $(Test-Path $app)"; State
  }
  'lifecycle' {
    # B-026's check on the archive (tools/release/check_windows_lifecycle.ps1, copied to Q:\p4).
    Say "archive $((Get-FileHash Q:\p4\cur.zip).Hash)"
    powershell -NoProfile -ExecutionPolicy Bypass -File Q:\p4\check_windows_lifecycle.ps1 -Archive Q:\p4\cur.zip 2>&1 | ForEach-Object { Say "  $_" }
    Say "  exit $LASTEXITCODE"
  }
  default { Say "unknown step" }
}
Say "=== done"
