# Inventory of the installed Reflux and its data, labelled; Reflux should be closed so the databases are copied whole.
param([string]$Label)
$out = "Q:\logs\rc1q\inv-$Label.txt"; $app = "$env:LOCALAPPDATA\Programs\Reflux"; $data = "$env:LOCALAPPDATA\Reflux"
$key = 'HKCU:\Software\Microsoft\Windows\CurrentVersion\Uninstall\{4f0d1d0e-5d2b-4c7e-9a52-7f3b6c1e8a21}_is1'
function W($m) { $m | Out-File $out -Append -Encoding utf8 }
"=== $Label $((Get-Date).ToString('yyyy-MM-dd HH:mm:ss'))" | Out-File $out -Encoding utf8
if (Test-Path "$app\Reflux.exe") { $v = (Get-Item "$app\Reflux.exe").VersionInfo; W "Reflux.exe: FileVersion $($v.FileVersion), $((Get-Item "$app\Reflux.exe").Length) bytes, sha256 $((Get-FileHash "$app\Reflux.exe").Hash)" } else { W "Reflux.exe: absent" }
if (Test-Path "$app\app\Reflux.cfg") { W "cfg: $((Get-Content "$app\app\Reflux.cfg" -TotalCount 2) -join ' / ')" }
if (Test-Path "$app\app") { Get-ChildItem "$app\app" -Filter 'app-*.jar' | ForEach-Object { W "main jar: $($_.Name)" } }
if (Test-Path $key) { $k = Get-ItemProperty $key; W "registry: DisplayName '$($k.DisplayName)', DisplayVersion '$($k.DisplayVersion)', Publisher '$($k.Publisher)', App Path '$($k.'Inno Setup: App Path'.Replace($env:USERPROFILE,'%USERPROFILE%'))'" } else { W "registry: no entry" }
Get-ChildItem "$env:APPDATA\Microsoft\Windows\Start Menu\Programs" -Recurse -Filter '*Reflux*' -ErrorAction SilentlyContinue | ForEach-Object {
  $l = (New-Object -ComObject WScript.Shell).CreateShortcut($_.FullName); W "start menu: $($_.Name) -> $($l.TargetPath.Replace($env:USERPROFILE,'%USERPROFILE%'))" }
W "desktop shortcuts: $(@(Get-ChildItem "$env:USERPROFILE\Desktop","$env:PUBLIC\Desktop" -Filter '*Reflux*' -ErrorAction SilentlyContinue).Count)"
W "Reflux processes: $(@(Get-Process Reflux -ErrorAction SilentlyContinue).Count)"
if (Test-Path $data) {
  foreach ($f in @(Get-ChildItem $data -Recurse -File -Force)) {
    if ($f.Name -eq 'reflux.log') { continue }
    $h = try { (Get-FileHash -LiteralPath $f.FullName -ErrorAction Stop).Hash.Substring(0,16) } catch { 'locked' }
    W ("data: {0} {1} bytes {2}" -f $f.FullName.Substring($data.Length), $f.Length, $h)
  }
  $dbdir = "Q:\logs\rc1q\db-$Label"; New-Item -ItemType Directory $dbdir -Force | Out-Null
  foreach ($f in @(Get-ChildItem $data -File -Force | Where-Object { $_.Name -like 'library.db*' })) { Copy-Item -LiteralPath $f.FullName (Join-Path $dbdir $f.Name) }
} else { W "data: absent" }
W "=== end"
