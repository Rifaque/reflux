# B-026 matrix: each way of closing Reflux, from a fresh start with its own data folder, idle on Home.
# Usage: powershell -ExecutionPolicy Bypass -File Q:\b026\matrix.ps1 [-Cases a,b] [-Rounds 1] [-Watch 40]
param([string[]]$Cases = @('sc_close', 'wm_close_app', 'taskkill_app', 'taskkill_launcher', 'taskkill_im', 'wm_close_launcher_hidden', 'kill_app_f', 'kill_launcher_f'),
      [int]$Rounds = 1, [int]$Watch = 40, [string]$Name = 'matrix')
$global:Log = "Q:\logs\b026\$Name.txt"
New-Item -ItemType Directory -Force Q:\logs\b026 | Out-Null
. "$PSScriptRoot\lib.ps1"
Say "=== B-026 $Name on $([Environment]::OSVersion.VersionString), $(whoami); installed: $((Get-Item $Exe).VersionInfo.FileVersion) $((Get-Item $Exe).LastWriteTime)"
if (Get-Reflux) { Show-Tree 'already running before the matrix: stopping'; Get-Reflux | ForEach-Object { taskkill /f /pid $_.ProcessId | Out-Null }; Start-Sleep 2 }

foreach ($round in 1..$Rounds) {
  foreach ($case in $Cases) {
    Say "=== $case, round $round"
    $r = Start-Reflux "C:\b026\home-$case-$round"
    if (-not $r.app) { Show-Tree 'no window'; Watch-Exit $r 1 (Get-Date); continue }
    Start-Sleep 20
    Show-Tree 'before'
    $l = $r.launcher.Id; $a = $r.app.Id; $win = $r.app.MainWindowHandle
    $t0 = Get-Date
    switch ($case) {
      'sc_close' { Say "  WM_SYSCOMMAND SC_CLOSE to the window (Alt+F4, the title bar's X): $([W]::PostMessage($win, 0x112, [IntPtr]0xF060, [IntPtr]::Zero))" }
      'wm_close_app' { Say "  WM_CLOSE to the window: $([W]::PostMessage($win, 0x10, [IntPtr]::Zero, [IntPtr]::Zero))" }
      'taskkill_app' { taskkill /pid $a 2>&1 | ForEach-Object { Say "  $_" } }
      'taskkill_launcher' { taskkill /pid $l 2>&1 | ForEach-Object { Say "  $_" } }
      'taskkill_im' { taskkill /im Reflux.exe 2>&1 | ForEach-Object { Say "  $_" } }
      'wm_close_launcher_hidden' { foreach ($h in [W]::MessageOnly($l)) { Say "  WM_CLOSE to the launcher's message-only window $([W]::Describe($h)): $([W]::PostMessage($h, 0x10, [IntPtr]::Zero, [IntPtr]::Zero))" } }
      'kill_app_f' { taskkill /f /pid $a 2>&1 | ForEach-Object { Say "  $_" } }
      'kill_launcher_f' { taskkill /f /pid $l 2>&1 | ForEach-Object { Say "  $_" } }
    }
    Start-Sleep -Milliseconds 1500
    Show-Tree '1.5 s after the action'
    Watch-Exit $r $Watch $t0
  }
}
Say "=== done"
