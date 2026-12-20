param([Parameter(Mandatory = $true)][int]$ProcessId, [int]$TimeoutMs = 5000)
# Asks every window of one process whether the session may end (WM_QUERYENDSESSION), as Windows does before a restart,
# and reports each answer. Nothing is shut down: WM_ENDSESSION is never sent.
Add-Type @'
using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Text;
public static class EndSessionProbe {
    public delegate bool EnumProc(IntPtr hWnd, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool EnumWindows(EnumProc cb, IntPtr lParam);
    [DllImport("user32.dll")] public static extern bool EnumThreadWindows(uint threadId, EnumProc cb, IntPtr lParam);
    [DllImport("user32.dll")] public static extern uint GetWindowThreadProcessId(IntPtr hWnd, out uint pid);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetClassName(IntPtr hWnd, StringBuilder s, int n);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)] public static extern int GetWindowText(IntPtr hWnd, StringBuilder s, int n);
    [DllImport("user32.dll")] public static extern bool IsWindowVisible(IntPtr hWnd);
    [DllImport("user32.dll", SetLastError = true)] public static extern IntPtr SendMessageTimeout(IntPtr hWnd, uint msg, IntPtr wParam, IntPtr lParam, uint flags, uint timeout, out IntPtr result);
    public static List<IntPtr> TopLevelOf(uint pid) {
        var found = new List<IntPtr>();
        EnumWindows((h, l) => { uint p; GetWindowThreadProcessId(h, out p); if (p == pid) found.Add(h); return true; }, IntPtr.Zero);
        return found;
    }
    public static string Describe(IntPtr h) {
        var c = new StringBuilder(256); GetClassName(h, c, 256);
        var t = new StringBuilder(256); GetWindowText(h, t, 256);
        return string.Format("0x{0:X} class={1} title=\"{2}\" visible={3}", h.ToInt64(), c, t, IsWindowVisible(h));
    }
}
'@
$WM_QUERYENDSESSION = 0x0011
$ENDSESSION_LOGOFF = 0x80000000
$SMTO_ABORTIFHUNG = 0x0002
$windows = [EndSessionProbe]::TopLevelOf([uint32]$ProcessId)
"process $ProcessId has $($windows.Count) top-level windows"
foreach ($h in $windows) {
    $result = [IntPtr]::Zero
    $sw = [Diagnostics.Stopwatch]::StartNew()
    $sent = [EndSessionProbe]::SendMessageTimeout($h, $WM_QUERYENDSESSION, [IntPtr]::Zero, [IntPtr]::Zero, $SMTO_ABORTIFHUNG, [uint32]$TimeoutMs, [ref]$result)
    $sw.Stop()
    $err = [Runtime.InteropServices.Marshal]::GetLastWin32Error()
    $answer = if ($sent -eq [IntPtr]::Zero) { "NO ANSWER (timed out or hung, error $err)" } elseif ($result -eq [IntPtr]::Zero) { "REFUSES (returned FALSE)" } else { "allows (returned $result)" }
    "{0}  ->  {1} in {2} ms" -f ([EndSessionProbe]::Describe($h)), $answer, $sw.ElapsedMilliseconds
}
