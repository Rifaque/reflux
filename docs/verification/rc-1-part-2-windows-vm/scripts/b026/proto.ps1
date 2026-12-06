param([string]$Mode, [string[]]$Cases)
$o = & "$PSScriptRoot\swap.ps1" -Mode $Mode
if ($Cases) { & "$PSScriptRoot\matrix.ps1" -Name "proto-$Mode" -Cases $Cases } else { & "$PSScriptRoot\matrix.ps1" -Name "proto-$Mode" }
Add-Content -Path "Q:\logs\b026\proto-$Mode.txt" -Value $o
