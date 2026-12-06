# Sound: the peak level of each audio session on the default output device, by process, sampled for some seconds.
param([int]$Seconds = 10, [string]$Out = 'Q:\logs\d2\sound-meter.txt')
Add-Type @'
using System; using System.Runtime.InteropServices; using System.Collections.Generic;
[ComImport, Guid("BCDE0395-E52F-467C-8E3D-C4579291692E")] class MMDeviceEnumerator {}
[Guid("A95664D2-9614-4F35-A746-DE8DB63617E6"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IMMDeviceEnumerator { int NotImpl1(); [PreserveSig] int GetDefaultAudioEndpoint(int flow, int role, out IMMDevice d); }
[Guid("D666063F-1587-4E43-81F1-B948E807363F"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IMMDevice { [PreserveSig] int Activate(ref Guid iid, int ctx, IntPtr p, [MarshalAs(UnmanagedType.IUnknown)] out object o); int OpenPropertyStore(int a, out IntPtr p); [PreserveSig] int GetId([MarshalAs(UnmanagedType.LPWStr)] out string id); }
[Guid("77AA99A0-1BD6-484F-8BC7-2C654C9A9B6F"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IAudioSessionManager2 { int NotImpl1(); int NotImpl2(); [PreserveSig] int GetSessionEnumerator(out IAudioSessionEnumerator e); }
[Guid("E2F5BB11-0570-40CA-ACDD-3AA01277DEE8"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IAudioSessionEnumerator { [PreserveSig] int GetCount(out int n); [PreserveSig] int GetSession(int i, out IAudioSessionControl2 s); }
[Guid("bfb7ff88-7239-4fc9-8fa2-07c950be9c6d"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IAudioSessionControl2 { [PreserveSig] int GetState(out int s); int a(); int b(); int c(); int d(); int e(); int f(); int g(); int h();
  [PreserveSig] int GetSessionIdentifier([MarshalAs(UnmanagedType.LPWStr)] out string s); [PreserveSig] int GetSessionInstanceIdentifier([MarshalAs(UnmanagedType.LPWStr)] out string s); [PreserveSig] int GetProcessId(out int pid); }
[Guid("C02216F6-8C67-4B5B-9D00-D008E73E0064"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface IAudioMeterInformation { [PreserveSig] int GetPeakValue(out float p); }
[Guid("87CE5498-68D6-44E5-9215-6DA47EF883D8"), InterfaceType(ComInterfaceType.InterfaceIsIUnknown)]
interface ISimpleAudioVolume { int SetMasterVolume(float l, ref Guid g); [PreserveSig] int GetMasterVolume(out float l); int SetMute(bool m, ref Guid g); [PreserveSig] int GetMute(out bool m); }
public static class Meter {
  public static string Device() { var en = (IMMDeviceEnumerator)new MMDeviceEnumerator(); IMMDevice d; en.GetDefaultAudioEndpoint(0, 1, out d); string id; d.GetId(out id); return id; }
  public static List<string> Sample() {
    var r = new List<string>();
    var en = (IMMDeviceEnumerator)new MMDeviceEnumerator(); IMMDevice d; en.GetDefaultAudioEndpoint(0, 1, out d);
    Guid g = typeof(IAudioSessionManager2).GUID; object o; d.Activate(ref g, 23, IntPtr.Zero, out o);
    IAudioSessionEnumerator e; ((IAudioSessionManager2)o).GetSessionEnumerator(out e); int n; e.GetCount(out n);
    for (int i = 0; i < n; i++) { IAudioSessionControl2 s; e.GetSession(i, out s); int pid, st; s.GetProcessId(out pid); s.GetState(out st);
      float p; ((IAudioMeterInformation)s).GetPeakValue(out p); float v; bool m; ((ISimpleAudioVolume)s).GetMasterVolume(out v); ((ISimpleAudioVolume)s).GetMute(out m);
      r.Add(pid + "|" + st + "|" + p.ToString("F4") + "|" + v.ToString("F2") + "|" + m); }
    return r; }
}
'@
"--- $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') default output device: $([Meter]::Device())" | Out-File $Out -Encoding utf8
$peaks = @{}
foreach ($i in 1..($Seconds * 4)) {
  foreach ($row in [Meter]::Sample()) { $f = $row.Split('|'); $pid_ = [int]$f[0]
    if (-not $peaks.ContainsKey($pid_)) { $peaks[$pid_] = New-Object System.Collections.Generic.List[double] }
    $peaks[$pid_].Add([double]$f[2]); if ($i -eq 1) { $name = (Get-Process -Id $pid_ -ErrorAction SilentlyContinue).ProcessName; "session pid $pid_ ($name): state $($f[1]) (1 active), session volume $($f[3]), muted $($f[4])" | Out-File $Out -Append -Encoding utf8 } }
  Start-Sleep -Milliseconds 250 }
foreach ($k in $peaks.Keys) { $l = $peaks[$k]; $nz = @($l | Where-Object { $_ -gt 0.001 }).Count
  "pid $k ($((Get-Process -Id $k -ErrorAction SilentlyContinue).ProcessName)): $($l.Count) samples over $Seconds s, peak max $(($l | Measure-Object -Maximum).Maximum.ToString('F4')), mean $(($l | Measure-Object -Average).Average.ToString('F4')), above 0.001 in $nz" | Out-File $Out -Append -Encoding utf8 }
"done" | Out-File $Out -Append -Encoding utf8
