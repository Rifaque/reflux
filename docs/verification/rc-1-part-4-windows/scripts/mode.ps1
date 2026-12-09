param([string]$Dev = '\\.\DISPLAY5', [int]$W = 0, [int]$H = 0, [int]$Hz = 0)
# Reads (no size given) or sets the display mode of $Dev for this session only (CDS_UPDATEREGISTRY not used: nothing persists
# past a sign-out, and the user's own setting is restored explicitly at the end).
Add-Type @"
using System; using System.Runtime.InteropServices;
public class DMode {
 [StructLayout(LayoutKind.Sequential, CharSet=CharSet.Ansi)] public struct DEVMODE { [MarshalAs(UnmanagedType.ByValTStr, SizeConst=32)] public string n; public short a,b,c,d; public int f; public int x,y,o,fo; public short cl,du,yr,tt,co; [MarshalAs(UnmanagedType.ByValTStr, SizeConst=32)] public string fn; public short lp; public int bpp,w,h,df,freq; public int i1,i2,i3,i4,i5,i6,i7,i8; }
 [DllImport("user32.dll", CharSet=CharSet.Ansi)] public static extern bool EnumDisplaySettings(string dev, int mode, ref DEVMODE dm);
 [DllImport("user32.dll", CharSet=CharSet.Ansi)] public static extern int ChangeDisplaySettingsEx(string dev, ref DEVMODE dm, IntPtr hwnd, int flags, IntPtr p);
}
"@
$d = New-Object DMode+DEVMODE; $d.a = [int16][Runtime.InteropServices.Marshal]::SizeOf($d)
[void][DMode]::EnumDisplaySettings($Dev, -1, [ref]$d)
if ($W -gt 0) {
  $d.w = $W; $d.h = $H; $d.freq = $Hz; $d.f = 0x80000 -bor 0x100000 -bor 0x400000  # PELSWIDTH | PELSHEIGHT | DISPLAYFREQUENCY
  $r = [DMode]::ChangeDisplaySettingsEx($Dev, [ref]$d, [IntPtr]::Zero, 0, [IntPtr]::Zero)
  "set $Dev ${W}x${H}@$Hz -> $r (0 = applied)"
  Start-Sleep 4
  [void][DMode]::EnumDisplaySettings($Dev, -1, [ref]$d)
}
"current $Dev $($d.w)x$($d.h)@$($d.freq)"
