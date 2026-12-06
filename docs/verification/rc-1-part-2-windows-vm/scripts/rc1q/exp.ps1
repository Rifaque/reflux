# Does Reflux close when asked while the display is off? Part A: the lifecycle check with the display kept on (the
# guest's display timeout set to never for the run, then put back). Part B: one Reflux, display turned off by
# SC_MONITORPOWER, then asked to close (taskkill /pid, no /f); and one started while the display is off.
param([string]$Part = 'AB')
$log = "Q:\logs\rc1q\10-display.txt"
function Say($m) { "$((Get-Date).ToString('HH:mm:ss.fff'))  $m" | Out-File $log -Append -Encoding utf8 }
Add-Type @'
using System; using System.Runtime.InteropServices;
public static class Mon {
  [DllImport("user32.dll")] public static extern IntPtr SendMessageTimeout(IntPtr h, uint m, IntPtr w, IntPtr l, uint f, uint t, out IntPtr r);
  public static void Off() { IntPtr r; SendMessageTimeout((IntPtr)0xFFFF, 0x0112, (IntPtr)0xF170, (IntPtr)2, 2, 2000, out r); }
}
'@
$zip = 'Q:\rc1q\QUALIFICATION-ONLY-reflux-1.0.0-rc.1-windows-x64.zip'
$q = powercfg /q SCHEME_CURRENT SUB_VIDEO VIDEOIDLE
$ac = [Convert]::ToInt32((($q | Select-String 'Current AC Power Setting Index').ToString() -split '0x')[1].Trim(), 16)
$dc = [Convert]::ToInt32((($q | Select-String 'Current DC Power Setting Index').ToString() -split '0x')[1].Trim(), 16)
$before = "AC $ac s, DC $dc s"
Say "=== display timeout before: $before"
if ($Part -match 'A') {
  powercfg /change monitor-timeout-ac 0; powercfg /change monitor-timeout-dc 0
  Say "=== A: the lifecycle check, display kept on"
  powershell -ExecutionPolicy Bypass -File Q:\rc1q\check_windows_lifecycle.ps1 -Archive $zip 2>&1 | ForEach-Object { Say "  $_" }
  Say "  exit $LASTEXITCODE"
}
if ($Part -match 'B') {
  $work = Join-Path $env:TEMP 'reflux-display'; Remove-Item -Recurse -Force $work -ErrorAction SilentlyContinue
  Expand-Archive $zip $work; $exe = (Get-ChildItem $work -Recurse -Filter Reflux.exe | Select-Object -First 1).FullName
  foreach ($case in 'off after start', 'off before start') {
    Say "=== B: $case"
    $env:REFLUX_HOME = Join-Path $work ("data-" + $case.Replace(' ', '-')); New-Item -ItemType Directory $env:REFLUX_HOME -Force | Out-Null
    if ($case -eq 'off before start') { [Mon]::Off(); Start-Sleep 5 }
    $p = Start-Process $exe -PassThru; Remove-Item Env:REFLUX_HOME; $null = $p.Handle
    $t = [Diagnostics.Stopwatch]::StartNew()
    while ($t.Elapsed.TotalSeconds -lt 120) { $p.Refresh(); if ($p.MainWindowHandle -ne 0) { break }; Start-Sleep -Milliseconds 500 }
    Say "  window: $($p.MainWindowHandle -ne 0) after $([int]$t.Elapsed.TotalSeconds) s"
    Start-Sleep 10
    if ($case -eq 'off after start') { [Mon]::Off(); Say "  display off"; Start-Sleep 15 }
    $t = [Diagnostics.Stopwatch]::StartNew(); Say "  asking it to close: $(taskkill /pid $p.Id 2>&1)"
    $ended = $p.WaitForExit(60000)
    Say ("  ended: {0} after {1:N1} s{2}" -f $ended, $t.Elapsed.TotalSeconds, $(if ($ended) { ", exit code $($p.ExitCode)" } else { '' }))
    if (-not $ended) {
      Say "  threads: $($p.Threads.Count); still waiting for the display to come back (moved by the host)"
      $ended = $p.WaitForExit(600000)
      Say ("  ended once the display was back: {0} after {1:N1} s" -f $ended, $t.Elapsed.TotalSeconds)
      if (-not $ended) { taskkill /f /pid $p.Id | Out-Null; Say "  ended by /f" }
    }
    Get-Content (Join-Path $work ("data-" + $case.Replace(' ', '-') + '\reflux.log')) -Tail 5 -ErrorAction SilentlyContinue | ForEach-Object { Say "  log: $_" }
  }
}
powercfg /setacvalueindex SCHEME_CURRENT SUB_VIDEO VIDEOIDLE $ac; powercfg /setdcvalueindex SCHEME_CURRENT SUB_VIDEO VIDEOIDLE $dc; powercfg /setactive SCHEME_CURRENT
Say "  display timeout put back: $((powercfg /q SCHEME_CURRENT SUB_VIDEO VIDEOIDLE | Select-String 'Current AC Power Setting Index').ToString().Trim())"
Say "=== done"
