# Closes the running Reflux through its window (SC_CLOSE: the title bar's X, Alt+F4) and watches it end, then reopens it.
$global:Log = "Q:\logs\b026\play-sc_close-2.txt"
. "$PSScriptRoot\lib.ps1"
$p = @(Get-Reflux)
Say "=== sc_close, with a film playing: the running Reflux ($($p.ProcessId -join ', '))"
$l = Get-Process -Id $p[0].ProcessId; $null = $l.Handle
Show-Tree 'before'
Say "  libmpv-2.dll loaded in Reflux: $([bool]($l.Modules | Where-Object ModuleName -eq 'libmpv-2.dll'))"
$t0 = Get-Date
Say "  SC_CLOSE to the window: $([W]::PostMessage($l.MainWindowHandle, 0x112, [IntPtr]0xF060, [IntPtr]::Zero))"
Watch-Exit @{ launcher = $l; app = $l } 30 $t0
Get-Content "$env:LOCALAPPDATA\Reflux\reflux.log" -Tail 3 | ForEach-Object { Say "  log: $_" }
Start-Process -FilePath $Exe
Say "=== done"
