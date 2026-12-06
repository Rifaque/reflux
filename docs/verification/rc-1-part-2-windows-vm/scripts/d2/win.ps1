# The state of Reflux's window: placement (normal, minimised, maximised), its rectangle, style, the monitor's work area, DPI.
param([string]$Tag = 'state', [string]$Out = 'Q:\logs\d2\window.txt')
Add-Type @'
using System; using System.Runtime.InteropServices; using System.Text;
public static class Win {
  public delegate bool EnumProc(IntPtr h, IntPtr l);
  [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc f, IntPtr l);
  [DllImport("user32.dll")] public static extern int GetWindowThreadProcessId(IntPtr h, out int pid);
  [DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetClassName(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetWindowText(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr h);
  [StructLayout(LayoutKind.Sequential)] public struct RECT { public int L, T, R, B; }
  [StructLayout(LayoutKind.Sequential)] public struct PLACEMENT { public int len, flags, show; public int mx, my, xx, xy; public RECT normal; }
  [DllImport("user32.dll")] public static extern bool GetWindowPlacement(IntPtr h, ref PLACEMENT p);
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern int GetWindowLong(IntPtr h, int i);
  [DllImport("user32.dll")] public static extern uint GetDpiForWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern IntPtr GetForegroundWindow();
  [StructLayout(LayoutKind.Sequential)] public struct MI { public int size; public RECT mon, work; public int flags; }
  [DllImport("user32.dll")] public static extern IntPtr MonitorFromWindow(IntPtr h, int f);
  [DllImport("user32.dll")] public static extern bool GetMonitorInfo(IntPtr m, ref MI i);
}
'@
$ids = @(Get-Process Reflux -ErrorAction SilentlyContinue).Id
$found = $null
[Win]::EnumWindows({ param($h, $l) $p = 0; [void][Win]::GetWindowThreadProcessId($h, [ref]$p)
  if ($ids -contains $p -and [Win]::IsWindowVisible($h)) { $c = New-Object Text.StringBuilder 64; [void][Win]::GetClassName($h, $c, 64); if ($c.ToString() -eq 'SunAwtFrame') { $script:found = $h } }
  $true }, [IntPtr]::Zero) | Out-Null
if (-not $found) { "--- $Tag $(Get-Date -Format HH:mm:ss): no Reflux window" | Out-File $Out -Append -Encoding utf8; exit }
$p = New-Object Win+PLACEMENT; $p.len = [Runtime.InteropServices.Marshal]::SizeOf($p); [void][Win]::GetWindowPlacement($found, [ref]$p)
$r = New-Object Win+RECT; [void][Win]::GetWindowRect($found, [ref]$r)
$mi = New-Object Win+MI; $mi.size = [Runtime.InteropServices.Marshal]::SizeOf($mi); [void][Win]::GetMonitorInfo([Win]::MonitorFromWindow($found, 2), [ref]$mi)
$t = New-Object Text.StringBuilder 256; [void][Win]::GetWindowText($found, $t, 256)
$style = [Win]::GetWindowLong($found, -16)
$show = @{1 = 'normal'; 2 = 'minimised'; 3 = 'maximised'}[$p.show]
"--- $Tag $(Get-Date -Format HH:mm:ss): '$t' $show; rect $($r.L),$($r.T) to $($r.R),$($r.B) ($($r.R - $r.L) x $($r.B - $r.T)); normal $($p.normal.L),$($p.normal.T) to $($p.normal.R),$($p.normal.B); style 0x$('{0:X8}' -f $style) (caption $([bool]($style -band 0xC00000)), thick frame $([bool]($style -band 0x40000))); monitor $($mi.mon.R) x $($mi.mon.B), work area to $($mi.work.R) x $($mi.work.B); dpi $([Win]::GetDpiForWindow($found)); foreground $([Win]::GetForegroundWindow() -eq $found)" | Out-File $Out -Append -Encoding utf8
