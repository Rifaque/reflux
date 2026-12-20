# B-231, Windows restart with Reflux, in Reflux-QA-Windows-11 (a VM; never the everyday Windows). Started from the host by
# typed keystrokes (Win+R, "Q:\go.cmd <step> [args]"). Everything it sees goes to Q:\out\<label>\. Nothing here forces
# anything: Reflux is closed as a person closes it (WM_CLOSE, the title bar's X), and Windows is restarted as a person
# restarts it (shutdown /r /t 0, without /f), so that whatever Windows does with an application that holds it up is seen.
#
#   install beta3        Beta 3's published installer, silently (Q:\beta3-setup.exe)
#   install new          the comparison build's archive, unpacked to C:\RefluxNew (Q:\new.zip)
#   trial <build> <mode> <label>
#                        build: beta3 | new; mode: none (no Reflux) | running (Reflux open) | closed (opened, then closed by its window) |
#                        probed (as running, and first asked whether the session may end: Probe-EndSession.ps1, unchanged;
#                        apart from the others, so that the question cannot colour their result) |
#                        asked (taskkill /im Reflux.exe without /f: every process asked to close, B-026's condition)
#                        Starts the process log, starts Reflux, does what the mode says, and restarts Windows.
#   collect <label>      after the restart: the System and Application events since the trial began, and what is left.
param([Parameter(Mandatory)][string]$Step, [string]$A = '', [string]$B = '', [string]$C = '')
$ErrorActionPreference = 'Continue'
$home_ = 'C:\b231home'
$apps = @{ beta3 = "$env:LOCALAPPDATA\Programs\Reflux\Reflux.exe"; new = 'C:\RefluxNew\Reflux\Reflux.exe' }

function Out-Dir($label) { $d = "Q:\out\$label"; New-Item -ItemType Directory $d -Force | Out-Null; $d }
function Say($dir, $text) {
  $line = "$([DateTime]::UtcNow.ToString('HH:mm:ss.fff'))Z  $($text.Replace($env:USERPROFILE, '%USERPROFILE%'))"
  [IO.File]::AppendAllText("$dir\trial.txt", "$line`r`n"); $line
}
function Tree {
  Get-CimInstance Win32_Process | Where-Object { $_.Name -match '^(Reflux|java|javaw)\.exe$' } | ForEach-Object {
    "pid $($_.ProcessId) parent $($_.ParentProcessId) $($_.Name) started $($_.CreationDate.ToUniversalTime().ToString('HH:mm:ss.fff'))Z path $("$($_.ExecutablePath)".Replace($env:USERPROFILE, '%USERPROFILE%'))"
  }
}

Add-Type @'
using System; using System.Runtime.InteropServices;
public static class W32 { [DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetClassName(IntPtr h, System.Text.StringBuilder s, int n); [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l); }
'@

switch ($Step) {
  'install' {
    $d = Out-Dir "install-$A"
    if ($A -eq 'beta3') {
      $hash = (Get-FileHash Q:\beta3-setup.exe -Algorithm SHA256).Hash
      Say $d "Beta 3 installer sha256 $hash"
      $p = Start-Process Q:\beta3-setup.exe -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART', "/LOG=$d\setup.log" -PassThru -Wait
      Say $d "setup exit $($p.ExitCode); Reflux.exe $(Test-Path $apps.beta3)"
      # Setup may start Reflux at its end; it is closed as a person would, so the trials start from nothing running.
      Start-Sleep 5; Get-Process Reflux -ErrorAction SilentlyContinue | ForEach-Object { if ($_.MainWindowHandle -ne 0) { [void][W32]::PostMessage($_.MainWindowHandle, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero) } }
    } else {
      $hash = (Get-FileHash Q:\new.zip -Algorithm SHA256).Hash
      Say $d "comparison archive sha256 $hash"
      Remove-Item C:\RefluxNew -Recurse -Force -ErrorAction SilentlyContinue
      Expand-Archive Q:\new.zip C:\RefluxNew -Force
      $exe = Get-ChildItem C:\RefluxNew -Recurse -Filter Reflux.exe | Select-Object -First 1
      if ($exe.DirectoryName -ne 'C:\RefluxNew\Reflux') { Move-Item $exe.Directory.FullName C:\RefluxNew\Reflux }
      Say $d "unpacked: Reflux.exe $(Test-Path $apps.new)"
    }
    Get-Content ((Split-Path $apps[$A]) + '\app\Reflux.cfg') -TotalCount 3 | ForEach-Object { Say $d "cfg: $_" }
    Say $d "launcher file version $((Get-Item $apps[$A]).VersionInfo.FileVersion)"
  }
  'trial' {
    $build = $A; $mode = $B; $d = Out-Dir $C
    $os = Get-CimInstance Win32_OperatingSystem
    Say $d "=== trial ${C}: build $build, mode $mode on $($os.Caption) $($os.Version) build $($os.BuildNumber)"
    [IO.File]::WriteAllText("$d\start.txt", [DateTime]::UtcNow.ToString('o'))
    # The process log: every 200 ms, until Windows ends it. Its last line is when it was ended.
    Start-Process powershell -WindowStyle Hidden -ArgumentList '-NoProfile', '-ExecutionPolicy', 'Bypass', '-File', 'Q:\watch.ps1', $d
    Start-Sleep 2
    if ($mode -ne 'none') {
      $home_ = "C:\b231home-$build"; $env:REFLUX_HOME = $home_  # one folder per build: Beta 3 refuses a library Beta 4 has opened
      [IO.File]::WriteAllText("$d\home.txt", $home_)
      $t = [Diagnostics.Stopwatch]::StartNew()
      $p = Start-Process $apps[$build] -PassThru; $null = $p.Handle
      $window = [IntPtr]::Zero
      while ($t.Elapsed.TotalSeconds -lt 120 -and $window -eq [IntPtr]::Zero) {
        $window = (Get-Process Reflux -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1).MainWindowHandle
        if (-not $window) { $window = [IntPtr]::Zero }
        Start-Sleep -Milliseconds 250
      }
      Say $d "started pid $($p.Id); a window after $([math]::Round($t.Elapsed.TotalSeconds, 1)) s: $($window -ne [IntPtr]::Zero)"
      Start-Sleep 15  # past start-up: the library opened, the first page drawn
      Tree | ForEach-Object { Say $d "tree: $_" }
      $class = New-Object Text.StringBuilder 256; [void][W32]::GetClassName($window, $class, 256)
      Say $d "main window: class $class; log: $(Get-Content "$home_\reflux.log" -ErrorAction SilentlyContinue | Where-Object { $_ -match ' started$' } | Select-Object -Last 1)"
      if ($mode -eq 'probed') { foreach ($r in @(Get-Process Reflux -ErrorAction SilentlyContinue)) {
        & Q:\Probe-EndSession.ps1 -ProcessId $r.Id -TimeoutMs 5000 | ForEach-Object { Say $d "probe: $_" }
      } }
      if ($mode -eq 'asked') {
        taskkill.exe /im Reflux.exe | ForEach-Object { Say $d "taskkill: $_" }
        Start-Sleep 20
        $left = @(Tree)
        Say $d "20 s after being asked, $($left.Count) Reflux or Java process(es) left"
        $left | ForEach-Object { Say $d "left: $_" }
      }
      if ($mode -eq 'closed') {
        foreach ($r in @(Get-Process Reflux -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 })) {
          $null = $r.Handle; $t = [Diagnostics.Stopwatch]::StartNew()
          [void][W32]::PostMessage($r.MainWindowHandle, 0x0010, [IntPtr]::Zero, [IntPtr]::Zero)
          $ended = $r.WaitForExit(30000)
          Say $d "WM_CLOSE to $($r.Id): ended $ended in $([math]::Round($t.Elapsed.TotalSeconds, 2)) s, exit code $(if ($ended) { $r.ExitCode } else { '-' })"
        }
        Start-Sleep 5
        $left = @(Tree)
        Say $d "after the close, $($left.Count) Reflux or Java process(es) left"
        $left | ForEach-Object { Say $d "left: $_" }
      }
    }
    Say $d "restarting: shutdown /r /t 0"
    shutdown.exe /r /t 0
    Say $d "shutdown.exe returned $LASTEXITCODE"
  }
  'collect' {
    $d = Out-Dir $A
    $start = [DateTime]::Parse((Get-Content "$d\start.txt"), $null, 'RoundtripKind').ToLocalTime()
    $boot = (Get-CimInstance Win32_OperatingSystem).LastBootUpTime
    Say $d "=== collect: trial began $($start.ToUniversalTime().ToString('HH:mm:ss'))Z, this boot $($boot.ToUniversalTime().ToString('HH:mm:ss'))Z"
    $ids = 41, 109, 1074, 6005, 6006, 6008, 7002, 12, 13
    Get-WinEvent -FilterHashtable @{ LogName = 'System'; StartTime = $start } -ErrorAction SilentlyContinue | Where-Object { $_.Id -in $ids } |
      Sort-Object TimeCreated | ForEach-Object { Say $d "system $($_.Id) $($_.ProviderName) $($_.TimeCreated.ToUniversalTime().ToString('HH:mm:ss.fff'))Z: $(($_.Message -split "`n")[0].Trim())" }
    Get-WinEvent -FilterHashtable @{ LogName = 'Application'; StartTime = $start } -ErrorAction SilentlyContinue |
      Where-Object { $_.ProviderName -in 'Application Error', 'Application Hang', 'Windows Error Reporting' -or $_.Message -match 'Reflux|java' } |
      Sort-Object TimeCreated | ForEach-Object { Say $d "application $($_.Id) $($_.ProviderName) $($_.TimeCreated.ToUniversalTime().ToString('HH:mm:ss.fff'))Z: $((($_.Message -split "`n") | Select-Object -First 3) -join ' | ')" }
    try {
      Get-WinEvent -FilterHashtable @{ LogName = 'Microsoft-Windows-Diagnostics-Performance/Operational'; StartTime = $start } -ErrorAction Stop |
        ForEach-Object { Say $d "performance $($_.Id) $($_.TimeCreated.ToUniversalTime().ToString('HH:mm:ss'))Z: $((($_.Message -split "`n") | Select-Object -First 4) -join ' | ')" }
    } catch { Say $d "performance log: $($_.Exception.Message)" }
    Tree | ForEach-Object { Say $d "now: $_" }
    if (Test-Path "$d\home.txt") { $home_ = Get-Content "$d\home.txt" }
    if (Test-Path "$home_\reflux.log") {
      Get-Content "$home_\reflux.log" -Tail 60 | ForEach-Object { $_.Replace($env:USERPROFILE, '%USERPROFILE%') } | Out-File "$d\reflux-tail.log" -Encoding utf8
    }
    Say $d "collected"
  }
  default { "usage: go.cmd install beta3|new | trial <beta3|new> <none|running|closed|probed|asked> <label> | collect <label>" }
}
