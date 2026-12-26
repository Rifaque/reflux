# Installs Reflux, updates it, repairs it, or removes it, in a terminal:
#
#   irm https://reflux.rsxdevelops.dev/install.ps1 | iex
#   & ([scriptblock]::Create((irm https://reflux.rsxdevelops.dev/install.ps1))) -Help
#
# This script only fetches Reflux Setup from Reflux's own release, checks that it is the file that was published, and runs
# it without its window. What is installed already, and what is done about it, is Reflux Setup's own work: the same program
# that opens as a window. Nothing asks for an administrator.
# Source: https://github.com/Rifaque/reflux/blob/main/tools/install/install.ps1
# The website's build writes the values below from the published release (docs/release/WEBSITE.md, "The install commands").
param(
    [switch]$Install, [switch]$Update, [switch]$Repair, [switch]$Reinstall, [switch]$Uninstall, [switch]$Status,
    [switch]$Yes, [string]$Folder, [switch]$NoMenu, [switch]$DesktopShortcut, [switch]$AllowOlder, [switch]$Help,
    [Parameter(ValueFromRemainingArguments = $true)][string[]]$Rest
)

# All of it is in one function, called on the last line: a script that was cut off on its way does nothing.
function Invoke-RefluxInstall {
    $version = '@VERSION@'
    $name = '@WINDOWS_NAME@'
    $url = '@WINDOWS_URL@'
    $size = [long]'@WINDOWS_SIZE@'
    $sha256 = '@WINDOWS_SHA256@'
    $key = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\{4F0D1D0E-5D2B-4C7E-9A52-7F3B6C1E8A21}_is1'
    $ErrorActionPreference = 'Stop'

    # The four, for a Reflux that is there. Enter updates, which over the same version changes nothing.
    function Read-Task($here) {
        Write-Host "Reflux $($here.installed) is installed ($($here.folder)). This is Reflux Setup $($here.version)."
        Write-Host ('  1) Update' + $(switch ($here.state) { 'same' { ': you have this version already' } 'older' { ': you have a newer one already' } default { " to $($here.version)" } }))
        Write-Host '  2) Repair: put back files that are missing or changed'
        Write-Host '  3) Reinstall: replace every file of Reflux'
        Write-Host '  4) Uninstall'
        Write-Host '  q) Leave'
        Write-Host 'Your library, settings and downloads stay, whichever you choose.'
        for ($try = 0; $try -lt 5; $try++) {
            $said = Read-Host 'Choose [1]'
            if (-not $said) { return 'update' }
            switch ($said.Trim()) { '1' { return 'update' } '2' { return 'repair' } '3' { return 'reinstall' } '4' { return 'uninstall' } 'q' { return '' } }
            Write-Host 'Answer with one of 1, 2, 3, 4, or q.'
        }
        return ''
    }

    # HTTPS only, wherever the download is sent on to; its size is known before it starts.
    function Receive-File([string]$from, [string]$to, [long]$size) {
        [Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12
        Add-Type -AssemblyName System.Net.Http
        $handler = New-Object Net.Http.HttpClientHandler
        $handler.AllowAutoRedirect = $false
        $client = New-Object Net.Http.HttpClient $handler
        $client.Timeout = [TimeSpan]::FromMinutes(60)
        $in = $null; $out = $null
        try {
            $address = [Uri]$from
            for ($hop = 0; ; $hop++) {
                if ($address.Scheme -ne 'https') { throw 'the address is not HTTPS' }
                $answer = $client.GetAsync($address, [Net.Http.HttpCompletionOption]::ResponseHeadersRead).GetAwaiter().GetResult()
                if ([int]$answer.StatusCode -ge 300 -and [int]$answer.StatusCode -lt 400 -and $answer.Headers.Location -and $hop -lt 5) { $address = New-Object Uri $address, $answer.Headers.Location; $answer.Dispose(); continue }
                $null = $answer.EnsureSuccessStatusCode()
                break
            }
            $in = $answer.Content.ReadAsStreamAsync().GetAwaiter().GetResult()
            $out = [IO.File]::Create($to)
            $part = New-Object byte[] 1048576
            $done = [long]0; $shown = -1
            while (($read = $in.Read($part, 0, $part.Length)) -gt 0) {
                $out.Write($part, 0, $read)
                $done += $read
                $now = [int][Math]::Floor($done * 100 / $size)
                if ($now -ge $shown + 5) { $shown = $now; Write-Progress -Activity 'Downloading Reflux Setup' -Status "$now %" -PercentComplete ([Math]::Min(100, $now)) }
            }
            Write-Progress -Activity 'Downloading Reflux Setup' -Completed
        } catch {
            throw "The download did not finish ($($_.Exception.GetBaseException().Message)). Check your connection and run the command again. Nothing was changed."
        } finally {
            if ($out) { $out.Dispose() }
            if ($in) { $in.Dispose() }
            $client.Dispose()
        }
    }

    # Runs Setup without a window and gives what it wrote about it (install.iss, Report).
    function Start-Setup([string]$setup, [string]$work, [string]$operation, [string]$more) {
        $report = Join-Path $work "$operation.txt"
        try { $running = Start-Process -FilePath $setup -ArgumentList "/SP- /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /OPERATION=$operation /REPORT=`"$report`"$more" -PassThru }
        catch { throw "Reflux Setup could not be started: $($_.Exception.Message) Nothing was changed." }
        $said = @{}
        # Setup writes with the file to itself, and a virus scanner may have it too, so the file can be refused for a moment (B-308).
        # While Setup runs that is no matter: only how far it is would be shown. What it said last is read once it has ended.
        function Read-Report([bool]$last) {
            for ($try = 1; Test-Path -LiteralPath $report; $try++) {
                try {
                    $file = [IO.File]::Open($report, 'Open', 'Read', 'ReadWrite')
                    $reader = New-Object IO.StreamReader $file, ([Text.Encoding]::UTF8)
                    try { return $reader.ReadToEnd() -split "`r?`n" } finally { $reader.Dispose() }
                } catch {
                    if (-not $last) { return }
                    if ($try -ge 50) { throw "What Reflux Setup said could not be read: $($_.Exception.GetBaseException().Message)" }
                }
                Start-Sleep -Milliseconds 100
            }
        }
        $activity = @{ install = 'Installing Reflux'; update = 'Updating Reflux'; repair = 'Repairing Reflux'; reinstall = 'Reinstalling Reflux' }[$operation]
        do {
            $ended = $running.WaitForExit(400)
            foreach ($line in @(Read-Report $ended)) { $at = "$line".IndexOf('='); if ($at -gt 0) { $said[$line.Substring(0, $at)] = $line.Substring($at + 1) } }
            if ($activity -and $said.progress) { Write-Progress -Activity $activity -Status "$($said.progress) %" -PercentComplete ([Math]::Min(100, [int]$said.progress)) }
        } until ($ended)
        if ($activity) { Write-Progress -Activity $activity -Completed }
        return $said
    }

    $usage = @'
Reflux Setup in a terminal. Without anything after it, it says what is here and asks what to do.
  -Install              install Reflux for you, without an administrator
  -Update               only if this is newer than what is installed
  -Repair               put back files that are missing or changed
  -Reinstall            replace every file of Reflux
  -Uninstall [-Yes]     remove it; your library, settings and downloads stay
  -Status               what is installed here
With them:
  -Folder <folder>      where to install; %LOCALAPPDATA%\Programs\Reflux unless you say
  -NoMenu               no entry in the Start menu
  -DesktopShortcut      a shortcut on the desktop
  -AllowOlder           also over a newer Reflux
'@
    $tasks = @(@{ install = $Install; update = $Update; repair = $Repair; reinstall = $Reinstall; uninstall = $Uninstall; status = $Status }.GetEnumerator() | Where-Object { $_.Value } | ForEach-Object { $_.Key })
    if ($Rest) { Write-Host $usage; throw "Not understood: $Rest" }
    if ($tasks.Count -gt 1) { Write-Host $usage; throw 'Only one at a time.' }
    if ($Help) { Write-Host $usage; return }
    if ($env:OS -ne 'Windows_NT') { throw 'This is the command for Windows. For other systems see https://reflux.rsxdevelops.dev/download' }
    if ([Environment]::OSVersion.Version.Major -lt 10 -or -not [Environment]::Is64BitOperatingSystem) { throw 'Reflux needs 64-bit Windows 10 or 11.' }
    if ($Folder.Contains('"')) { throw 'A folder has no quotation mark in its name.' }

    # Whether somebody is there to answer.
    $asks = [Environment]::UserInteractive -and -not [Console]::IsInputRedirected -and -not ([Environment]::GetCommandLineArgs() -match '^-noni')
    $task = [string]($tasks | Select-Object -First 1)
    $library = if ($env:REFLUX_HOME) { $env:REFLUX_HOME } else { Join-Path $env:LOCALAPPDATA 'Reflux' }

    # Windows' own entry for Reflux names its uninstaller, the one Windows Settings runs. It needs no download.
    function Remove-Reflux([bool]$asked) {
        $entry = Get-ItemProperty -LiteralPath $key -ErrorAction SilentlyContinue
        $program = if ($entry) { ([string]$entry.UninstallString) -replace '^"([^"]*)".*$', '$1' }
        if (-not $program -or -not (Test-Path -LiteralPath $program)) { throw 'Reflux is not installed here by Reflux Setup.' }
        if (-not $Yes -or $asked) {
            if (-not $asks) { throw 'Add -Yes to uninstall without being asked.' }
            Write-Host "Your library, settings and downloads stay in $library."
            if ((Read-Host "Uninstall Reflux from $($entry.InstallLocation.TrimEnd('\'))? Type yes") -ne 'yes') { Write-Host 'Nothing was changed.'; return }
        }
        $done = Start-Process -FilePath $program -ArgumentList '/VERYSILENT /SUPPRESSMSGBOXES /NORESTART' -PassThru
        $null = $done.Handle
        $done.WaitForExit()
        if ($done.ExitCode -ne 0) { throw 'Reflux was not uninstalled. If it is open, close it, then run the command again.' }
        # It answers a moment before it has deleted itself, which it does last.
        for ($wait = 0; $wait -lt 50 -and (Test-Path -LiteralPath $program); $wait++) { Start-Sleep -Milliseconds 200 }
        Start-Sleep -Milliseconds 300
        Write-Host "Reflux is uninstalled. Your library, settings and downloads are still in $library."
    }
    if ($task -eq 'uninstall') { Remove-Reflux $false; return }

    $work = Join-Path ([IO.Path]::GetTempPath()) ('reflux-install-' + [Guid]::NewGuid().ToString('N'))
    $null = New-Item -ItemType Directory -Path $work
    try {
        $setup = Join-Path $work $name
        Write-Host "Reflux $version, from $url"
        Write-Host "Downloading Reflux Setup ($([Math]::Floor($size / 1MB)) MB)"
        Receive-File $url $setup $size
        # Not Get-FileHash, which a PowerShell started from another one cannot always load.
        $hasher = [Security.Cryptography.SHA256]::Create()
        $stream = [IO.File]::OpenRead($setup)
        try { $sum = [BitConverter]::ToString($hasher.ComputeHash($stream)).Replace('-', '') } finally { $stream.Dispose(); $hasher.Dispose() }
        if ($sum -ne $sha256) {
            throw 'The file that arrived is not the one Reflux published, so it was not opened (its SHA-256 differs). Nothing was changed. Run the command again; if this stays, tell us: https://reflux.rsxdevelops.dev/support'
        }
        Write-Host 'Checked: it is the published file (SHA-256).'

        $here = Start-Setup $setup $work 'status' ''
        if (-not $here.state) { throw 'Reflux Setup could not start on this PC. Windows may have blocked it (Smart App Control). Nothing was changed.' }
        $there = $here.state -ne 'new'
        if ($task -eq 'status') {
            Write-Host $(if ($there) { "Installed by Reflux Setup: $($here.installed) in $($here.folder)" } else { 'Reflux Setup has not installed Reflux here.' })
            return
        }
        if (-not $task) {
            if ($there -and -not $asks) { throw "Reflux $($here.installed) is installed ($($here.folder)). Say what to do with it: -Update, -Repair, -Reinstall or -Uninstall -Yes. Nothing was changed." }
            $task = if (-not $there) { 'install' } else { Read-Task $here }
            if (-not $task) { Write-Host 'Nothing was changed.'; return }
            if ($task -eq 'uninstall') { Remove-Reflux $true; return }
        }
        if ($task -eq 'update' -and $here.state -eq 'same') { Write-Host "Reflux $version is installed already. There is nothing to update."; return }
        if ($task -eq 'update' -and $here.state -eq 'older') { Write-Host "Reflux $($here.installed) is installed, which is newer than $version. There is nothing to update."; return }

        $more = ''
        if ($Folder) { $more += ' /DIR="' + $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Folder).TrimEnd('\') + '"' }
        if ($AllowOlder) { $more += ' /ALLOWDOWNGRADE' }
        # Said only where it was asked for: without it, Setup keeps what was chosen before.
        if ($NoMenu) { $more += ' /MERGETASKS="!startmenu' + $(if ($DesktopShortcut) { ',desktopicon' }) + '"' } elseif ($DesktopShortcut) { $more += ' /MERGETASKS="desktopicon"' }
        $end = Start-Setup $setup $work $task $more
        if ($end.problem) { throw $end.problem.Replace('/ALLOWDOWNGRADE', '-AllowOlder') }
        if (-not $end.done) { throw 'Reflux Setup did not finish, and put back what was there. Run the command again.' }
        if ($null -ne $end.wrong -and $end.wrong -eq '0') { Write-Host 'Every file is as it should be. Its shortcuts were written again.' }
        elseif ($null -ne $end.wrong) { Write-Host "Reflux is repaired: $($end.wrong) $(if ($end.wrong -eq '1') { 'file was' } else { 'files were' }) missing or changed." }
        elseif ($there) { Write-Host "Reflux $version is installed in $($end.done). Your library and settings are as they were." }
        else { Write-Host "Reflux $version is installed in $($end.done). Start it from the Start menu, or with $($end.done)\Reflux.exe" }
    } finally {
        Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
    }
}

Invoke-RefluxInstall
