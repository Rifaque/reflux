# B-026 probe helpers: windows of a process (top-level and message-only), posting messages, the installer's in-use test.
Add-Type @'
using System; using System.Text; using System.Collections.Generic; using System.Runtime.InteropServices;
public static class W {
  public delegate bool EnumProc(IntPtr h, IntPtr l);
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc f, IntPtr l);
  [DllImport("user32.dll")] public static extern bool EnumChildWindows(IntPtr p, EnumProc f, IntPtr l);
  [DllImport("user32.dll")] public static extern IntPtr FindWindowEx(IntPtr p, IntPtr after, string cls, string title);
  [DllImport("user32.dll")] public static extern int GetWindowThreadProcessId(IntPtr h, out int pid);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetClassName(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] public static extern int GetWindowText(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
  [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
  [DllImport("kernel32.dll", SetLastError=true, CharSet=CharSet.Unicode)] public static extern IntPtr CreateFileW(string p, uint a, uint s, IntPtr sa, uint c, uint f, IntPtr t);
  [DllImport("kernel32.dll")] public static extern bool CloseHandle(IntPtr h);
  static string Cls(IntPtr h) { var s = new StringBuilder(256); GetClassName(h, s, 256); return s.ToString(); }
  static string Txt(IntPtr h) { var s = new StringBuilder(512); GetWindowText(h, s, 512); return s.ToString(); }
  public static string Describe(IntPtr h) {
    var sb = new StringBuilder();
    sb.AppendFormat("0x{0:X} class={1} visible={2} title=[{3}]", h.ToInt64(), Cls(h), IsWindowVisible(h), Txt(h));
    EnumChildWindows(h, (c, l) => { var t = Txt(c); if (t.Length > 0) sb.AppendFormat(" | child {0}: [{1}]", Cls(c), t.Replace("\r", " ").Replace("\n", " ")); return true; }, IntPtr.Zero);
    return sb.ToString();
  }
  public static List<IntPtr> TopLevel(int pid) {
    var r = new List<IntPtr>();
    EnumWindows((h, l) => { int p; GetWindowThreadProcessId(h, out p); if (p == pid) r.Add(h); return true; }, IntPtr.Zero);
    return r;
  }
  public static List<IntPtr> MessageOnly(int pid) {
    var r = new List<IntPtr>(); IntPtr after = IntPtr.Zero; IntPtr HWND_MESSAGE = new IntPtr(-3);
    while ((after = FindWindowEx(HWND_MESSAGE, after, null, null)) != IntPtr.Zero) { int p; GetWindowThreadProcessId(after, out p); if (p == pid) r.Add(after); }
    return r;
  }
  // The installer's test (install.iss, InUse): opened for writing, sharing everything; a sharing violation (32) means in use.
  public static bool InUse(string path) {
    IntPtr h = CreateFileW(path, 0x40000000, 7, IntPtr.Zero, 3, 0, IntPtr.Zero);
    if (h.ToInt64() == -1) return Marshal.GetLastWin32Error() == 32;
    CloseHandle(h); return false;
  }
}
'@

$App = "$env:LOCALAPPDATA\Programs\Reflux"
$Exe = "$App\Reflux.exe"
function Stamp { (Get-Date).ToString('HH:mm:ss.fff') }
function Say($s) { $line = "$(Stamp)  $s"; Write-Host $line; $line | Out-File -FilePath $global:Log -Append -Encoding utf8 }

function Get-Reflux {
  @(Get-CimInstance Win32_Process -Filter "Name='Reflux.exe'")
}

function Show-Tree($label) {
  Say "-- $label"
  foreach ($p in Get-Reflux) {
    $g = Get-Process -Id $p.ProcessId -ErrorAction SilentlyContinue
    Say ("  pid {0} ppid {1} threads {2} ws {3} MB started {4} path {5} cmd [{6}]" -f $p.ProcessId, $p.ParentProcessId, $p.ThreadCount,
      [int]($p.WorkingSetSize / 1MB), $p.CreationDate.ToString('HH:mm:ss.fff'), $p.ExecutablePath, $p.CommandLine)
    foreach ($h in [W]::TopLevel($p.ProcessId)) { Say ("    top     " + [W]::Describe($h)) }
    foreach ($h in [W]::MessageOnly($p.ProcessId)) { Say ("    message " + [W]::Describe($h)) }
    if ($g) {
      $mods = $g.Modules | Sort-Object { $_.BaseAddress.ToInt64() }
      foreach ($t in $g.Threads) {
        $a = $t.StartAddress.ToInt64(); $m = $mods | Where-Object { $a -ge $_.BaseAddress.ToInt64() -and $a -lt ($_.BaseAddress.ToInt64() + $_.ModuleMemorySize) } | Select-Object -First 1
        $where = if ($m) { "{0}+0x{1:X}" -f $m.ModuleName, ($a - $m.BaseAddress.ToInt64()) } else { "0x{0:X}" -f $a }
        $why = if ($t.ThreadState -eq 'Wait') { $t.WaitReason } else { '' }
        if ($p.ThreadCount -le 12) { Say ("    thread {0} {1} {2} start {3}" -f $t.Id, $t.ThreadState, $why, $where) }
      }
    }
  }
  Say ("  in use (installer's test): Reflux.exe {0}, jvm.dll {1}, libmpv-2.dll {2}" -f [W]::InUse($Exe), [W]::InUse("$App\runtime\bin\server\jvm.dll"), [W]::InUse("$App\app\resources\libmpv-2.dll"))
}

# Starts Reflux as a shortcut would, with its own data folder; returns @{launcher; app} once the window is up.
function Start-Reflux($dir) {
  New-Item -ItemType Directory -Force $dir | Out-Null
  $env:REFLUX_HOME = $dir
  $l = Start-Process -FilePath $Exe -PassThru
  Remove-Item Env:REFLUX_HOME
  $deadline = (Get-Date).AddSeconds(60)
  while ((Get-Date) -lt $deadline) {
    $l.Refresh()
    if ($l.MainWindowHandle -ne 0) { $null = $l.Handle; Say "  one process: the launcher runs Reflux itself (pid $($l.Id))"; return @{ launcher = $l; app = $l } }
    $c = Get-CimInstance Win32_Process -Filter "Name='Reflux.exe' AND ParentProcessId=$($l.Id)"
    if ($c) {
      $cp = Get-Process -Id $c.ProcessId
      if ($cp.MainWindowHandle -ne 0) { $null = $cp.Handle; $null = $l.Handle; return @{ launcher = $l; app = $cp } }
    }
    Start-Sleep -Milliseconds 500
  }
  Say "!! Reflux did not open a window within 60 s"
  return @{ launcher = $l; app = $null }
}

# After an action: watches both processes for up to $seconds, then reports what is left, and ends what is left.
function Watch-Exit($r, $seconds, $t0) {
  $l = $r.launcher; $a = $r.app
  $deadline = $t0.AddSeconds($seconds)
  while ((Get-Date) -lt $deadline -and -not ($l.HasExited -and $a.HasExited)) { Start-Sleep -Milliseconds 250 }
  foreach ($x in @(@('application', $a), @('launcher', $l))) {
    $n, $p = $x
    if ($p.HasExited) { Say ("  {0} {1}: ended {2:N2} s after the action, exit code {3}" -f $n, $p.Id, ($p.ExitTime - $t0).TotalSeconds, $p.ExitCode) }
    else { Say ("  {0} {1}: STILL RUNNING {2} s after the action" -f $n, $p.Id, $seconds) }
  }
  if (-not ($l.HasExited -and $a.HasExited)) {
    Show-Tree "left after $seconds s"
    if (Test-Path "$PSScriptRoot\..\setup.exe") {
      $s = Start-Process "$PSScriptRoot\..\setup.exe" -ArgumentList '/VERYSILENT', '/SUPPRESSMSGBOXES', '/NORESTART' -PassThru -Wait
      Say "  the installer, run silently now: exit $($s.ExitCode)"
    }
    foreach ($p in @($a, $l)) { if (-not $p.HasExited) { taskkill /f /pid $p.Id 2>&1 | ForEach-Object { Say "  cleanup: $_" } } }
    Start-Sleep 2
  }
  $left = Get-Reflux
  if ($left) { Say "!! still listed after cleanup: $($left.ProcessId -join ', ')" } else { Say "  nothing left; installer's test: in use $([W]::InUse($Exe))" }
}




