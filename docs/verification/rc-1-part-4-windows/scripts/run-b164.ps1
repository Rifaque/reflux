# B-164: Sync C4 (60 fps) through Reflux's embedded player and through the same libmpv in mpv's own window, at 59, 60 and
# 144 Hz, then the comparator at 59 Hz with video-sync=display-resample. Sends no keyboard or mouse input: Reflux is driven by
# its own in-process UI test (IntegratedPlayerPerfTest), the comparator plays on its own. The main display's mode is changed
# for this session only and put back in `finally`, whatever happens. Stop at any time with Ctrl+C in this window.
param([int]$Seconds = 240, [string[]]$Only = @())
$ErrorActionPreference = 'Stop'
$repo    = '%USERPROFILE%\Documents\Projects\reflux'
$here    = '%USERPROFILE%\AppData\Local\Temp\claude\s\808230803553\scratchpad\b164'
$dll     = "$repo\build\libmpv\libmpv-2.dll"
$media   = "$here\media"
$film    = "$media\c4.mp4"
$out     = "$repo\docs\verification\rc-1-part-4-windows\b164"
$dev     = '\\.\DISPLAY5'
$python  = '%USERPROFILE%\AppData\Local\Programs\Python\Python311\python.exe'
New-Item -ItemType Directory -Force $out | Out-Null
$log = "$out\run.log"
function Note($s) { $line = "{0:yyyy-MM-dd HH:mm:ss}  {1}" -f (Get-Date), $s; $line; Add-Content -Path $log -Value $line -Encoding utf8 }
function Mode([int]$hz) { & powershell -NoProfile -ExecutionPolicy Bypass -File "$here\mode.ps1" -Dev $dev -W 2560 -H 1440 -Hz $hz }
function Current { (& powershell -NoProfile -ExecutionPolicy Bypass -File "$here\mode.ps1" -Dev $dev) -join ' ' }
# Native programs run through Start-Process: their output goes to files, never into PowerShell 5.1's error stream.
function Run([string]$exe, [string[]]$argv, [string]$base) {
  $p = Start-Process -FilePath $exe -ArgumentList $argv -Wait -PassThru -NoNewWindow -RedirectStandardOutput "$base.out.txt" -RedirectStandardError "$base.err.txt"
  $p.ExitCode
}

Note "B-164 run starts; $Seconds s a playback"
foreach ($p in $dll, $film, $python, "$here\mpvcmp.py", "$here\mode.ps1", "$repo\gradlew.bat") { if (-not (Test-Path $p)) { throw "missing: $p" } }
if ((Get-ChildItem $media -File).Count -ne 1) { throw "the media folder must hold Sync C4 alone" }
if ($Seconds -gt 580) { throw "Sync C4 is 600 s long and sampling starts about 7 s in: at most 580 s" }
$start = Current; Note "display at start: $start"
if ($start -notmatch '2560x1440@144') { throw "expected the main display at 2560x1440@144 to start; not changing anything" }
Note ("film: {0} ({1} bytes); libmpv: {2} (SHA-256 {3})" -f $film, (Get-Item $film).Length, $dll, (Get-FileHash $dll).Hash)
Note ("GPU: " + ((& nvidia-smi --query-gpu=name,driver_version --format=csv,noheader) -join ' '))

Push-Location $repo
try {
  Note "compiling the measurement test (no window)"
  $rc = Run "$repo\gradlew.bat" @(':desktop:app:testClasses', '-Preflux.android=false', '-q', '--no-daemon') "$out\compile"
  if ($rc -ne 0) { throw "compile failed ($rc); see compile.err.txt" }

  $runs = @(
    @{ Hz = 59;  Player = 'reflux' }, @{ Hz = 59;  Player = 'mpv' },
    @{ Hz = 60;  Player = 'reflux' }, @{ Hz = 60;  Player = 'mpv' },
    @{ Hz = 144; Player = 'reflux' }, @{ Hz = 144; Player = 'mpv' },
    @{ Hz = 59;  Player = 'mpv-resample' }
  )
  foreach ($r in $runs) {
    $name = "{0}hz-{1}" -f $r.Hz, $r.Player
    if ($Only.Count -gt 0 -and $Only -notcontains $name) { continue }
    if ($Seconds -ne 240) { $name = "$name-$Seconds`s" }
    $set = (Mode $r.Hz) -join ' '; Note "$name`: $set"
    if ($set -notmatch "current .*2560x1440@$($r.Hz)$") { Note "$name`: NOT RUN, the mode did not apply"; continue }
    Start-Sleep 5
    if ($r.Player -eq 'reflux') {
      $env:REFLUX_PERF_MEDIA = $media; $env:REFLUX_PERF_OUT = "$out\$name"; $env:REFLUX_PERF_SECONDS = "$Seconds"; $env:REFLUX_PLAYBACK_TIMING = "1"
      $rc = Run "$repo\gradlew.bat" @(':desktop:app:test', '--tests', '*IntegratedPlayerPerfTest*', '--rerun', '-Preflux.windowTests=true', '-Preflux.android=false', '--no-daemon') "$out\$name-gradle"
      Note "$name`: test exit $rc; report $out\$name\report.txt"
    } else {
      $argv = @('-I', "$here\mpvcmp.py", $dll, $film, "$Seconds")
      if ($r.Player -eq 'mpv-resample') { $argv += 'video-sync=display-resample' }
      $rc = Run $python $argv "$out\$name"
      Note "$name`: comparator exit $rc; $out\$name.out.txt"
    }
    Note "$name`: display after the run: $(Current)"
  }
} finally {
  Pop-Location
  Remove-Item Env:REFLUX_PERF_MEDIA, Env:REFLUX_PERF_OUT, Env:REFLUX_PERF_SECONDS, Env:REFLUX_PLAYBACK_TIMING -ErrorAction SilentlyContinue
  $back = (Mode 144) -join ' '; Note "restored: $back"
  if ($back -notmatch '2560x1440@144$') { Note "WARNING: 144 Hz not restored; set it in Settings > Display > Advanced display" }
  Note "B-164 run ends"
}
