# B-231, in the QA VM: is a refusal of WM_QUERYENDSESSION real? Repeats Probe-EndSession.ps1's question, but names each
# window before asking and says whether it still exists after. Asks only: WM_ENDSESSION is never sent, nothing is restarted.
param([int]$Launches = 5, [int]$Rounds = 5)
$out = 'Q:\out\ask2.txt'
$apps = [ordered]@{ beta3 = "$env:LOCALAPPDATA\Programs\Reflux\Reflux.exe"; new = 'C:\RefluxNew\Reflux\Reflux.exe' }
function Say($t) { [IO.File]::AppendAllText($out, "$([DateTime]::UtcNow.ToString('HH:mm:ss.fff'))Z  $t`r`n") }
Add-Type @'
using System; using System.Collections.Generic; using System.Runtime.InteropServices; using System.Text;
public static class Q {
  public delegate bool P(IntPtr h, IntPtr l);
  [DllImport("user32.dll")] static extern bool EnumWindows(P c, IntPtr l);
  [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr h, out uint p);
  [DllImport("user32.dll", CharSet=CharSet.Unicode)] static extern int GetClassName(IntPtr h, StringBuilder s, int n);
  [DllImport("user32.dll")] public static extern bool IsWindow(IntPtr h);
  [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
  [DllImport("user32.dll", SetLastError=true)] public static extern IntPtr SendMessageTimeout(IntPtr h, uint m, IntPtr w, IntPtr l, uint f, uint t, out IntPtr r);
  public static List<IntPtr> Of(uint pid) { var f = new List<IntPtr>(); EnumWindows((h,l)=>{ uint p; GetWindowThreadProcessId(h, out p); if (p==pid) f.Add(h); return true; }, IntPtr.Zero); return f; }
  public static string Class(IntPtr h) { var s = new StringBuilder(256); GetClassName(h, s, 256); return s.ToString(); }
}
'@
foreach ($b in $apps.Keys) { foreach ($n in 1..$Launches) {
  $env:REFLUX_HOME = "C:\b231home-$b"; Start-Process $apps[$b]; Start-Sleep 25
  foreach ($r in 1..$Rounds) { foreach ($p in @(Get-Process Reflux -ErrorAction SilentlyContinue)) {
    foreach ($h in [Q]::Of([uint32]$p.Id)) {
      $c = [Q]::Class($h); $res = [IntPtr]::Zero
      $sent = [Q]::SendMessageTimeout($h, 0x11, [IntPtr]::Zero, [IntPtr]::Zero, 2, 5000, [ref]$res)
      $a = if ($sent -eq [IntPtr]::Zero) { 'NOANSWER' } elseif ($res -eq [IntPtr]::Zero) { 'FALSE' } else { 'TRUE' }
      Say "$b launch $n round $r pid $($p.Id) $('0x{0:X}' -f $h.ToInt64()) class=[$c] answer=$a exists-after=$([Q]::IsWindow($h)) class-after=[$([Q]::Class($h))]"
    } }; Start-Sleep 1 }
  Get-Process Reflux -ErrorAction SilentlyContinue | Where-Object { $_.MainWindowHandle -ne 0 } | ForEach-Object { [void][Q]::PostMessage($_.MainWindowHandle, 0x10, [IntPtr]::Zero, [IntPtr]::Zero) }
  Start-Sleep 8; Say "$b launch $n closed; left: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count)"
} }
Say 'finished'
