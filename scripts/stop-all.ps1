# Encerra somente os processos iniciados pelo start-all.ps1.
$ErrorActionPreference = 'Stop'
$arquivoPids = Join-Path $PSScriptRoot '.pids.json'
if (-not (Test-Path $arquivoPids)) { Write-Host 'Nada para encerrar.'; return }

$registros = @(Get-Content $arquivoPids -Raw | ConvertFrom-Json | ForEach-Object { $_ })
[array]::Reverse($registros)
foreach ($r in $registros) {
    $processo = Get-Process -Id $r.Id -ErrorAction SilentlyContinue
    if ($processo -and $processo.ProcessName -like 'java*') {
        Stop-Process -Id $r.Id -Force
        Write-Host "Encerrado: $($r.Nome)"
    } else {
        Write-Host "Ja estava parado: $($r.Nome)"
    }
}
Remove-Item $arquivoPids -Force
