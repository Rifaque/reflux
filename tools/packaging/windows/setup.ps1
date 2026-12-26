<#
.SYNOPSIS
Reflux Setup for Windows as built, from its first start to its removal, through the command the website shows (docs/release/RELEASE.md,
"The Windows installer").

.DESCRIPTION
Serves install.ps1, filled in for the installer given, and the installer itself on 127.0.0.1, and runs the command as a person
would: install, run again, update from the published version before it, repair, reinstall, uninstall, and what is refused: another
file than the published one, no network, an operation that is not one, a Reflux that is open. Your library's place is looked at
after each.

It installs and removes Reflux for the account it runs in, so it is for a build machine or a virtual machine only. It stops where
a Reflux is installed or a library is there.

.EXAMPLE
powershell -ExecutionPolicy Bypass -File tools/packaging/windows/setup.ps1 -Setup out\reflux-<version>-windows-x64-setup.exe -Before old\reflux-0.9.0-beta.3-windows-x64-setup.exe -Disposable
#>
param(
    [Parameter(Mandatory = $true)][string]$Setup,
    [string]$Before,
    [string]$Shell = 'powershell',
    [switch]$Disposable
)
$ErrorActionPreference = 'Stop'
if (-not $Disposable) { throw 'This installs and removes Reflux. Say -Disposable, on a computer that is.' }
$key = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\{4F0D1D0E-5D2B-4C7E-9A52-7F3B6C1E8A21}_is1'
$app = Join-Path $env:LOCALAPPDATA 'Programs\Reflux'
$data = Join-Path $env:LOCALAPPDATA 'Reflux'
if ((Test-Path $key) -or (Test-Path $app) -or (Test-Path $data)) { throw 'Reflux or its library is on this computer already. Nothing was done.' }

$Setup = (Resolve-Path -LiteralPath $Setup).ProviderPath
$version = [IO.Path]::GetFileName($Setup) -replace '^reflux-(.*)-windows-x64-setup\.exe$', '$1'
$work = Join-Path ([IO.Path]::GetTempPath()) ('reflux-check-' + [Guid]::NewGuid().ToString('N'))
$null = New-Item -ItemType Directory -Path $work
$script:failures = 0
function Pass($what) { Write-Host "PASS $what" }
function Fail($what, $why) { Write-Host "FAIL $what"; ($why | Out-String).Trim() -split "`r?`n" | Select-Object -Last 12 | ForEach-Object { Write-Host "     $_" }; $script:failures++ }
function Check($what, [bool]$good, $why) { if ($good) { Pass $what } else { Fail $what $why } }

# A server for two files and nothing else, on this computer only.
$listener = New-Object Net.Sockets.TcpListener ([Net.IPAddress]::Loopback), 0
$listener.Start(); $port = $listener.LocalEndpoint.Port; $listener.Stop()
$base = "http://127.0.0.1:$port"
$text = [IO.File]::ReadAllText((Join-Path $PSScriptRoot '..\..\install\install.ps1'))
$sum = (Get-FileHash -LiteralPath $Setup -Algorithm SHA256).Hash
# Its HTTPS is taken out for that address, and left in where that is what is checked.
function Fill($to, $url, $hash, $scheme = 'http') {
    [IO.File]::WriteAllText((Join-Path $work $to), $text.Replace("-ne 'https'", "-ne '$scheme'").Replace('@VERSION@', $version).Replace('@WINDOWS_NAME@', "reflux-$version-windows-x64-setup.exe").Replace('@WINDOWS_URL@', $url).Replace('@WINDOWS_SIZE@', [string](Get-Item -LiteralPath $Setup).Length).Replace('@WINDOWS_SHA256@', $hash))
}
Fill 'install.ps1' "$base/setup.exe" $sum.ToLower()
Fill 'other.ps1' "$base/setup.exe" ('0' * 64)
Fill 'gone.ps1' 'http://127.0.0.1:9/setup.exe' $sum.ToLower()
Fill 'plain.ps1' "$base/setup.exe" $sum.ToLower() 'https'
$server = Start-Job -ArgumentList $port, $work, $Setup {
    param($port, $work, $setup)
    $listener = New-Object Net.Sockets.TcpListener ([Net.IPAddress]::Loopback), $port
    $listener.Start()
    while ($true) {
        # Asked, not waited for: a job that waits in there cannot be stopped.
        if (-not $listener.Pending()) { Start-Sleep -Milliseconds 50; continue }
        $client = $listener.AcceptTcpClient()
        try {
            $stream = $client.GetStream()
            $asked = (New-Object IO.StreamReader $stream).ReadLine().Split(' ')[1].TrimStart('/')
            $file = if ($asked -eq 'setup.exe') { $setup } elseif ($asked -match '^[a-z]+\.ps1$') { Join-Path $work $asked }
            $in = [IO.File]::OpenRead($file)
            $head = [Text.Encoding]::ASCII.GetBytes("HTTP/1.1 200 OK`r`nContent-Type: text/plain; charset=utf-8`r`nContent-Length: $($in.Length)`r`nConnection: close`r`n`r`n")
            $stream.Write($head, 0, $head.Length); $in.CopyTo($stream); $in.Dispose(); $stream.Flush()
        } catch { } finally { $client.Dispose() }
    }
}

# The command as the website has it, with nobody at the terminal. Gives what it said and how it ended.
function Command($arguments = '', $script = 'install.ps1') {
    $line = if ($arguments) { "& ([scriptblock]::Create((irm $base/$script))) $arguments" } else { "irm $base/$script | iex" }
    $out = Join-Path $work 'out.txt'; $err = Join-Path $work 'err.txt'
    $run = Start-Process $Shell -ArgumentList "-NoProfile -NonInteractive -ExecutionPolicy Bypass -Command `"$line`"" -RedirectStandardOutput $out -RedirectStandardError $err -NoNewWindow -PassThru
    $null = $run.Handle
    if (-not $run.WaitForExit(300000)) { $run.Kill(); return @{ code = 'still running'; said = '' } }
    # An error is cut into lines at the width of the window.
    return @{ code = $run.ExitCode; said = ([IO.File]::ReadAllText($out) + [IO.File]::ReadAllText($err)) -replace '\s+', ' ' }
}
function Does($what, $arguments, $words) { $end = Command $arguments; Check $what ($end.code -eq 0 -and $end.said.Contains($words)) "$($end.code): $($end.said)" }
function Refuses($what, $arguments, $words, $script = 'install.ps1') { $end = Command $arguments $script; Check $what ($end.code -ne 0 -and $end.code -is [int] -and ($end.said -replace ' ').Contains($words -replace ' ')) "$($end.code): $($end.said)" }

$zip = Join-Path $app 'app'
function Sums { Get-ChildItem -LiteralPath $app -Recurse -File | Where-Object { $_.Name -notmatch '^unins\d+\.' } | ForEach-Object { $_.FullName.Substring($app.Length + 1) + ' ' + (Get-FileHash -LiteralPath $_.FullName).Hash } | Sort-Object }
function Same($what) { $now = Sums; $differ = Compare-Object $script:whole $now; Check $what (-not $differ -and -not (Test-Path (Join-Path $app '.previous'))) ($differ | Out-String) }
function Library($after) { Check "the library is as it was after $after" ((Get-Content (Join-Path $data 'library.keep')) -eq 'a library' -and (Get-Content (Join-Path $data 'downloads\film.mkv')) -eq 'a film') '' }

try {
    for ($try = 0; $try -lt 50; $try++) { try { $null = Invoke-WebRequest "$base/install.ps1" -UseBasicParsing; break } catch { Start-Sleep -Milliseconds 200 } }
    $null = New-Item -ItemType Directory -Force (Join-Path $data 'downloads')
    Set-Content (Join-Path $data 'library.keep') 'a library'; Set-Content (Join-Path $data 'downloads\film.mkv') 'a film'

    Refuses 'an argument it does not know is refused' '-Upgrade' 'Not understood'
    Refuses 'two operations at once are refused' '-Repair -Reinstall' 'one at a time'
    Refuses 'a file that is not the published one is not opened' '-Install' 'SHA-256 differs' 'other.ps1'
    Refuses 'no network is said' '-Install' 'did not finish' 'gone.ps1'
    Refuses 'an address without HTTPS is refused' '-Install' 'not HTTPS' 'plain.ps1'
    foreach ($task in '-Update', '-Repair', '-Reinstall') { Refuses "$task with nothing installed is refused" $task 'not installed here' }
    Refuses '-Uninstall with nothing installed is refused' '-Uninstall -Yes' 'not installed here'
    Check 'and nothing came of any of it' (-not (Test-Path $app) -and -not (Test-Path $key)) ''

    Does 'the command installs' '' "Reflux $version is installed in $app"
    $script:whole = Sums
    Check 'Windows lists it, with its version' ((Get-ItemProperty $key).DisplayVersion -eq $version) ''
    Check 'it is in the Start menu' (Test-Path (Join-Path ([Environment]::GetFolderPath('Programs')) 'Reflux.lnk')) ''
    Does 'it says what is installed' '-Status' "Installed by Reflux Setup: $version"
    Refuses 'run again it replaces nothing unasked' '' 'Say what to do with it'
    Does 'the same version is nothing to update' '-Update' 'nothing to update'
    Does 'a repair of a whole one finds nothing' '-Repair' 'Every file is as it should be'
    Same 'and it is as it was'

    $jar = Get-ChildItem $zip -Filter *.jar | Select-Object -First 1
    Add-Content -LiteralPath $jar.FullName 'x'; Remove-Item (Join-Path $app 'runtime\bin\java.dll')
    Set-Content (Join-Path $app 'mine.txt') 'mine'
    Does 'a repair finds the changed and the missing one' '-Repair' '2 files were missing or changed'
    Check "what somebody put there stays" ((Get-Content (Join-Path $app 'mine.txt')) -eq 'mine') ''
    Remove-Item (Join-Path $app 'mine.txt'); Same 'and it is whole again'
    Remove-Item (Join-Path $app 'install-manifest.txt'), (Join-Path $app 'Reflux.exe')
    Does 'a repair without the list and the program' '-Repair' 'missing or changed'
    Same 'and it is whole again, list and program too'
    Add-Content -LiteralPath $jar.FullName 'x'
    Does 'a reinstall replaces every file' '-Reinstall' 'Your library and settings are as they were'
    Same 'and it is whole'

    # Another version by the number in its program, which is what Setup goes by.
    Copy-Item (Join-Path $env:SystemRoot 'System32\notepad.exe') (Join-Path $app 'Reflux.exe') -Force
    Refuses 'an older one is not put over a newer one' '-Reinstall' 'older one'
    Does 'nor is it an update' '-Update' 'nothing to update'
    Does 'unless asked' '-Reinstall -AllowOlder' 'is installed in'
    Same 'and then it is whole'

    $held = [IO.File]::Open((Join-Path $app 'Reflux.exe'), 'Open', 'Read', 'Read')
    foreach ($task in '-Repair', '-Reinstall') { Refuses "$task waits for a Reflux that is open" $task 'Reflux is open' }
    Refuses 'and so does uninstalling' '-Uninstall -Yes' 'If it is open, close it'
    $held.Dispose(); Same 'and nothing was changed'

    # Stopped in the middle, as by the power.
    foreach ($wait in 300, 900) {
        $run = Start-Process $Setup -ArgumentList '/SP- /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /OPERATION=reinstall' -PassThru
        for ($n = 0; $n -lt 600 -and -not (Test-Path (Join-Path $app '.previous')); $n++) { Start-Sleep -Milliseconds 50 }
        Start-Sleep -Milliseconds $wait
        $half = Test-Path (Join-Path $app '.previous')
        $null = & taskkill /f /t /pid $run.Id 2>&1
        Get-Process | Where-Object { $_.Name -like 'reflux-*setup*' } | Stop-Process -Force -ErrorAction SilentlyContinue
        Start-Sleep -Milliseconds 500
        Check "stopped after $wait ms with files set aside" $half ''
        Does 'the next repair finishes it' '-Repair' 'is installed in'
        Same 'and it is whole'
    }
    Library 'all of that'

    Refuses 'nothing is uninstalled without a yes' '-Uninstall' 'Add -Yes'
    Does 'uninstalls, without a network' '-Uninstall -Yes' 'Reflux is uninstalled'
    Check 'nothing of it is left' (-not (Test-Path $app) -and -not (Test-Path $key) -and -not (Test-Path (Join-Path ([Environment]::GetFolderPath('Programs')) 'Reflux.lnk'))) (Get-ChildItem $app -Recurse -ErrorAction SilentlyContinue)
    Library 'uninstalling'

    if ($Before) {
        $old = Start-Process $Before -ArgumentList '/SP- /VERYSILENT /SUPPRESSMSGBOXES /NORESTART' -PassThru; $null = $old.Handle; $old.WaitForExit()
        $was = (Get-ItemProperty $key).DisplayVersion
        Does "$was is seen" '-Status' "Installed by Reflux Setup: $was"
        Refuses 'and not replaced unasked' '' 'Say what to do with it'
        Does "$was is updated" '-Update' "Reflux $version is installed in"
        Same 'and nothing of the old one is left'
        Library 'the update'
        Does 'and uninstalled' '-Uninstall -Yes' 'Reflux is uninstalled'
    } else { Write-Host '     no earlier installer given: the update was not checked' }
} finally {
    Stop-Job $server; Remove-Job $server -Force
    Remove-Item -LiteralPath $work -Recurse -Force -ErrorAction SilentlyContinue
}
Check 'no downloads are left behind' (-not (Get-ChildItem ([IO.Path]::GetTempPath()) -Filter 'reflux-install-*')) ''
Write-Host "== $script:failures failure(s)"
exit [int]($script:failures -ne 0)
