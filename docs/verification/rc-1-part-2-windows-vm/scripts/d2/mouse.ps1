# Pointer input in the guest: moves to each X,Y (screen pixels) and does the action there. Steps like "move:512,384",
# "click:930,704", "dclick:x,y", "right:x,y", "drag:x1,y1,x2,y2", "wheel:x,y,-120", "wait:500". Logs to Q:\logs\d2\mouse.txt.
param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Steps)
Add-Type @'
using System; using System.Runtime.InteropServices;
public static class Ptr {
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(int f, int dx, int dy, int data, IntPtr extra);
  public static void Down() { mouse_event(0x2, 0, 0, 0, IntPtr.Zero); } public static void Up() { mouse_event(0x4, 0, 0, 0, IntPtr.Zero); }
  public static void RDown() { mouse_event(0x8, 0, 0, 0, IntPtr.Zero); } public static void RUp() { mouse_event(0x10, 0, 0, 0, IntPtr.Zero); }
  public static void Wheel(int d) { mouse_event(0x800, 0, 0, d, IntPtr.Zero); }
}
'@
[void][Ptr]::SetProcessDPIAware()   # coordinates are the screen's own pixels at any scale
# Under -Command, PowerShell splits "click:977,678" at the comma: a token with a colon starts a step, numbers join it.
$joined = New-Object System.Collections.Generic.List[string]
foreach ($t in @($Steps | ForEach-Object { $_ })) { if ("$t" -match ':') { $joined.Add("$t") } else { $joined[$joined.Count - 1] += ",$t" } }
foreach ($s in $joined) {
  $k, $a = $s.Split(':', 2); $n = if ($a) { ($a -split '[ ,]+') | ForEach-Object { [int]$_ } } else { @() }
  switch ($k) {
    'move' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null }
    'click' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null; Start-Sleep -Milliseconds 120; [Ptr]::Down(); Start-Sleep -Milliseconds 60; [Ptr]::Up() }
    'dclick' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null; Start-Sleep -Milliseconds 120; [Ptr]::Down(); [Ptr]::Up(); Start-Sleep -Milliseconds 80; [Ptr]::Down(); [Ptr]::Up() }
    'right' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null; Start-Sleep -Milliseconds 120; [Ptr]::RDown(); Start-Sleep -Milliseconds 60; [Ptr]::RUp() }
    'drag' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null; Start-Sleep -Milliseconds 150; [Ptr]::Down()
             foreach ($t in 1..20) { [Ptr]::SetCursorPos($n[0] + ($n[2] - $n[0]) * $t / 20, $n[1] + ($n[3] - $n[1]) * $t / 20) | Out-Null; Start-Sleep -Milliseconds 30 }
             Start-Sleep -Milliseconds 150; [Ptr]::Up() }
    'wheel' { [Ptr]::SetCursorPos($n[0], $n[1]) | Out-Null; Start-Sleep -Milliseconds 120; [Ptr]::Wheel($n[2]) }
    'wait' { Start-Sleep -Milliseconds $n[0] }
  }
  "$(Get-Date -Format HH:mm:ss.fff) $s" | Out-File Q:\logs\d2\mouse.txt -Append -Encoding utf8
  Start-Sleep -Milliseconds 200
}
