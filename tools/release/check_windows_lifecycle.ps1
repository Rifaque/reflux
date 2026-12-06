<#
.SYNOPSIS
B-026: a packaged Reflux on Windows is one process, and ends when it is asked to close, however it is asked.

.DESCRIPTION
Unpacks the Windows archive (reflux-<version>-windows-x64.zip), and for each way of asking Reflux to close, a number of times:
starts Reflux.exe with a data folder of its own (REFLUX_HOME) and waits for its window; requires that Reflux.exe is the only
Reflux process (the launcher of JDK 21's jpackage started a second one, and a close sent to the first left it behind error
boxes, holding Reflux.exe, so Setup said Reflux was open); requires that Setup's test (install.iss, InUse: Reflux.exe cannot
be opened for writing) sees it running; asks it to close; and requires that it ends within the bound with exit code 0, with
no error box shown, and that Setup's test then sees nothing running. The ways: `taskkill /pid` without /f (the close a
script, an uninstaller or Task Manager's process list sends), `taskkill /im Reflux.exe` without /f, and the window's close
(WM_SYSCOMMAND SC_CLOSE: the title bar's X, Alt+F4).

It opens Reflux's window on this desktop: run it on a build machine or a virtual machine, never on a desktop in use.
Whatever is still running at the end of a round is ended (taskkill /f), so nothing is left behind.

.EXAMPLE
powershell -ExecutionPolicy Bypass -File tools/release/check_windows_lifecycle.ps1 -Archive build/release/reflux-0.9.0-beta.3-windows-x64.zip
#>
param(
    [Parameter(Mandatory = $true)][string]$Archive,
    [int]$Rounds = 2,
    [int]$OpenSeconds = 120,
    [int]$CloseSeconds = 30
)
$ErrorActionPreference = 'Stop'

Add-Type @'
using System; using System.Collections.Generic; using System.Runtime.InteropServices; using System.Text;
public static class RefluxLifecycle {
    delegate bool EnumProc(IntPtr h, IntPtr l);
    [DllImport("user32.dll")] static extern bool EnumWindows(EnumProc f, IntPtr l);
    [DllImport("user32.dll")] static extern int GetWindowThreadProcessId(IntPtr h, out int pid);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)] static extern int GetClassName(IntPtr h, StringBuilder s, int n);
    [DllImport("user32.dll")] static extern bool IsWindowVisible(IntPtr h);
    [DllImport("user32.dll")] public static extern bool PostMessage(IntPtr h, uint m, IntPtr w, IntPtr l);
    [DllImport("kernel32.dll", SetLastError = true, CharSet = CharSet.Unicode)]
    static extern IntPtr CreateFileW(string p, uint a, uint s, IntPtr sa, uint c, uint f, IntPtr t);
    [DllImport("kernel32.dll")] static extern bool CloseHandle(IntPtr h);

    /** The visible top-level windows of a process, by class: "SunAwtFrame" is Reflux's, "#32770" a message box. */
    public static List<KeyValuePair<IntPtr, string>> Windows(int pid) {
        var found = new List<KeyValuePair<IntPtr, string>>();
        EnumWindows((h, l) => {
            int owner; GetWindowThreadProcessId(h, out owner);
            if (owner == pid && IsWindowVisible(h)) { var s = new StringBuilder(256); GetClassName(h, s, 256); found.Add(new KeyValuePair<IntPtr, string>(h, s.ToString())); }
            return true;
        }, IntPtr.Zero);
        return found;
    }

    /** Setup's test (install.iss, InUse): the file cannot be opened for writing, sharing everything (error 32). */
    public static bool InUse(string path) {
        IntPtr h = CreateFileW(path, 0x40000000, 7, IntPtr.Zero, 3, 0, IntPtr.Zero);
        if (h.ToInt64() == -1) return Marshal.GetLastWin32Error() == 32;
        CloseHandle(h); return false;
    }
}
'@

$work = Join-Path ([IO.Path]::GetTempPath()) ("reflux-lifecycle-" + [Guid]::NewGuid().ToString('N').Substring(0, 8))
New-Item -ItemType Directory $work | Out-Null
Expand-Archive -Path $Archive -DestinationPath $work
$exe = Get-ChildItem $work -Recurse -Filter Reflux.exe | Where-Object { $_.Directory.Parent.FullName -eq $work } | Select-Object -First 1
if (-not $exe) { throw "No Reflux.exe at the top of $Archive" }
$exe = $exe.FullName
Write-Host "Reflux: $exe ($((Get-Item $exe).VersionInfo.FileVersion))"

function Get-RefluxProcesses { @(Get-CimInstance Win32_Process -Filter "Name='Reflux.exe'" | Where-Object { $_.ExecutablePath -eq $exe }) }

$failures = New-Object System.Collections.Generic.List[string]
$ways = @('taskkill /pid', 'taskkill /im', 'the window')
foreach ($way in $ways) {
    foreach ($round in 1..$Rounds) {
        $label = "$way, round $round"
        $data = Join-Path $work "data-$($ways.IndexOf($way))-$round"
        New-Item -ItemType Directory $data | Out-Null
        $env:REFLUX_HOME = $data
        $reflux = Start-Process -FilePath $exe -PassThru
        Remove-Item Env:REFLUX_HOME
        $null = $reflux.Handle   # kept, so its exit code can be read after it ends
        try {
            $window = [IntPtr]::Zero
            $deadline = (Get-Date).AddSeconds($OpenSeconds)
            while ((Get-Date) -lt $deadline -and -not $reflux.HasExited) {
                # Whichever Reflux process has the window: with a launcher that starts a second one, it is that one's.
                foreach ($p in @(Get-RefluxProcesses)) {
                    $frame = [RefluxLifecycle]::Windows([int]$p.ProcessId) | Where-Object { $_.Value -eq 'SunAwtFrame' } | Select-Object -First 1
                    if ($frame) { $window = $frame.Key; break }
                }
                if ($window -ne [IntPtr]::Zero) { break }
                Start-Sleep -Milliseconds 500
            }
            if ($window -eq [IntPtr]::Zero) { $failures.Add("${label}: Reflux showed no window within $OpenSeconds s"); continue }
            Start-Sleep -Seconds 5   # its first page settled
            $all = @(Get-RefluxProcesses)
            if ($all.Count -ne 1) {
                $failures.Add("${label}: $($all.Count) Reflux processes, not one: " + (($all | ForEach-Object { "$($_.ProcessId) (parent $($_.ParentProcessId))" }) -join ', '))
                continue
            }
            if (-not [RefluxLifecycle]::InUse($exe)) { $failures.Add("${label}: Setup's test does not see the running Reflux"); continue }

            $asked = [Diagnostics.Stopwatch]::StartNew()   # Process.ExitTime can read as 1601 once the process is gone: timed here
            switch ($way) {
                'taskkill /pid' { & taskkill.exe /pid $reflux.Id | Out-Host }
                'taskkill /im' { & taskkill.exe /im Reflux.exe | Out-Host }
                'the window' { [void][RefluxLifecycle]::PostMessage($window, 0x0112, [IntPtr]0xF060, [IntPtr]::Zero) }
            }
            $boxes = $false
            while ($asked.Elapsed.TotalSeconds -lt $CloseSeconds -and -not $reflux.WaitForExit(250)) {
                if ([RefluxLifecycle]::Windows($reflux.Id) | Where-Object { $_.Value -eq '#32770' }) { $boxes = $true }
            }
            $took = $asked.Elapsed.TotalSeconds
            if (-not $reflux.HasExited) {
                $failures.Add("${label}: Reflux was still running $CloseSeconds s after it was asked to close" + $(if ($boxes) { ', behind a message box' } else { '' }))
                continue
            }
            Write-Host ("{0}: ended within {1:N2} s of being asked, exit code {2}" -f $label, $took, $reflux.ExitCode)
            if ($reflux.ExitCode -ne 0) { $failures.Add("${label}: exit code $($reflux.ExitCode), not 0") }
            if ($boxes) { $failures.Add("${label}: a message box was shown as it closed") }
            Start-Sleep -Seconds 1
            if ([RefluxLifecycle]::InUse($exe)) { $failures.Add("${label}: Setup's test still sees Reflux running after it ended") }
            $left = @(Get-RefluxProcesses)
            if ($left.Count) { $failures.Add("${label}: left behind: " + (($left | ForEach-Object { $_.ProcessId }) -join ', ')) }
        } finally {
            foreach ($p in @(Get-RefluxProcesses)) { & taskkill.exe /f /pid $p.ProcessId | Out-Null }
        }
    }
}

Remove-Item -Recurse -Force $work -ErrorAction SilentlyContinue
if ($failures.Count) {
    $failures | ForEach-Object { Write-Host "FAILED $_" }
    exit 1
}
Write-Host "One Reflux process, ended each time it was asked to close ($($ways.Count) ways, $Rounds rounds each)."
