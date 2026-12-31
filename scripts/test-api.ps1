# Testes pelo gateway. Etapa 1: saude, roteamento e round-robin.
# Acrescente aqui o CRUD, os erros de validacao e o experimento de resiliencia.
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$script:falhas = 0

function Testar([string]$Nome, [scriptblock]$Acao) {
    try {
        $detalhe = & $Acao
        Write-Host "[OK]    $Nome - $detalhe" -ForegroundColor Green
    } catch {
        $script:falhas++
        Write-Host "[FALHA] $Nome - $($_.Exception.Message)" -ForegroundColor Red
    }
}

Testar 'Saude do gateway' {
    $r = Invoke-RestMethod "$base/actuator/health"
    if ($r.status -ne 'UP') { throw "status $($r.status)" }
    $r.status
}

Testar 'Rota para frota-service' {
    $r = Invoke-RestMethod "$base/api/veiculos/instancia"
    "porta $($r.porta)"
}

Testar 'Round-robin locacoes -> frota' {
    $portas = 1..6 | ForEach-Object { (Invoke-RestMethod "$base/api/locacoes/diagnostico/frota").porta }
    $distintas = @($portas | Select-Object -Unique).Count
    if ($distintas -lt 2) { throw "so uma instancia respondeu: $($portas -join ', ')" }
    $portas -join ', '
}

Write-Host ''
if ($script:falhas -gt 0) { Write-Host "$($script:falhas) teste(s) falharam." -ForegroundColor Red; exit 1 }
Write-Host 'Todos os testes passaram.' -ForegroundColor Green
