# What of an earlier Reflux is left in the installation folder: the folder set aside, and jars the manifest does not list.
param([string]$Label)
$app = "$env:LOCALAPPDATA\Programs\Reflux"; $out = "Q:\logs\rc1q\left-$Label.txt"
"=== $Label" | Out-File $out -Encoding utf8
"set-aside folder (.previous) present: $(Test-Path "$app\.previous")" | Out-File $out -Append -Encoding utf8
$manifest = Get-ChildItem $app -File | Where-Object { $_.Name -like '*.manifest' -or $_.Name -like 'install*.txt' } | Select-Object -First 1
"manifest: $($manifest.Name)" | Out-File $out -Append -Encoding utf8
$files = @(Get-ChildItem $app -Recurse -File | ForEach-Object { $_.FullName.Substring($app.Length + 1) })
"files in the folder: $($files.Count)" | Out-File $out -Append -Encoding utf8
if ($manifest) {
  $listed = @(Get-Content $manifest.FullName | Where-Object { $_ -and $_ -notlike '#*' })
  $extra = @($files | Where-Object { $listed -notcontains $_ -and $_ -ne $manifest.Name -and $_ -notlike 'unins*' })
  "listed in the manifest: $($listed.Count); in the folder but not listed: $($extra.Count)" | Out-File $out -Append -Encoding utf8
  $extra | Select-Object -First 20 | ForEach-Object { "  extra: $_" } | Out-File $out -Append -Encoding utf8
}
"main jars: $((Get-ChildItem "$app\app" -Filter 'app-*.jar' | ForEach-Object Name) -join ', ')" | Out-File $out -Append -Encoding utf8
