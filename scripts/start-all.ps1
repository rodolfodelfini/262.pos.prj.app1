# Sobe tudo na ordem Eureka -> servicos -> gateway, aguardando a saude de cada um.
# Uso: .\scripts\start-all.ps1          (usa os .jar ja compilados)
#      .\scripts\start-all.ps1 -Build   (compila antes)
param([switch]$Build, [int]$TimeoutSegundos = 120)
$ErrorActionPreference = 'Stop'

$raiz = Split-Path $PSScriptRoot -Parent
$logs = Join-Path $raiz 'logs'
$arquivoPids = Join-Path $PSScriptRoot '.pids.json'
New-Item -ItemType Directory -Force $logs | Out-Null

if (Test-Path $arquivoPids) { throw 'Ja existe uma execucao registrada. Rode .\scripts\stop-all.ps1 antes.' }

# Usa o Java 21 (so nesta janela), mesmo que outro JDK seja o padrao da maquina.
# Ordem: $env:JAVA21_HOME, Temurin 21, Microsoft 21, qualquer jdk-21 em Program Files.
$jdk21 = $env:JAVA21_HOME
if (-not $jdk21) {
    $jdk21 = Get-ChildItem "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Java" `
        -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue |
        Sort-Object Name -Descending | Select-Object -First 1 -ExpandProperty FullName
}
if (-not $jdk21 -or -not (Test-Path (Join-Path $jdk21 'bin\java.exe'))) {
    throw 'Java 21 nao encontrado. Instale o JDK 21 ou defina $env:JAVA21_HOME.'
}
$env:JAVA_HOME = $jdk21
$env:Path = (Join-Path $jdk21 'bin') + ';' + $env:Path
$java = Join-Path $jdk21 'bin\java.exe'
Write-Host "Usando Java em $jdk21"

$instancias = @(
    @{ Projeto = 'eureka-server';    Porta = 8761 },
    @{ Projeto = 'frota-service';    Porta = 8081 },
    @{ Projeto = 'frota-service';    Porta = 8091 },
    @{ Projeto = 'locacoes-service'; Porta = 8082 },
    @{ Projeto = 'api-gateway';      Porta = 8080 }
)

if ($Build) {
    foreach ($projeto in ($instancias | ForEach-Object { $_.Projeto } | Select-Object -Unique)) {
        Write-Host "Compilando $projeto..."
        & mvn -q -f (Join-Path $raiz "$projeto/pom.xml") clean package
        if ($LASTEXITCODE -ne 0) { throw "Falha ao compilar $projeto." }
    }
}

$iniciados = @()
foreach ($i in $instancias) {
    $nome = "$($i.Projeto)-$($i.Porta)"
    $jar = Join-Path $raiz "$($i.Projeto)/target/$($i.Projeto).jar"
    if (-not (Test-Path $jar)) { throw "Nao encontrei $jar. Rode com -Build." }

    Write-Host "Subindo $nome..." -NoNewline
    $argumentos = @('-jar', "`"$jar`"", "--server.port=$($i.Porta)")
    $opcoes = @{
        FilePath               = $java
        ArgumentList           = $argumentos
        RedirectStandardOutput = (Join-Path $logs "$nome.log")
        RedirectStandardError  = (Join-Path $logs "$nome.err.log")
        PassThru               = $true
    }
    if ($env:OS -eq 'Windows_NT') { $opcoes.WindowStyle = 'Hidden' }
    $processo = Start-Process @opcoes

    $iniciados += @{ Nome = $nome; Id = $processo.Id; Porta = $i.Porta }
    ConvertTo-Json -InputObject $iniciados | Set-Content $arquivoPids

    $limite = (Get-Date).AddSeconds($TimeoutSegundos)
    $ok = $false
    while (-not $ok -and (Get-Date) -lt $limite) {
        if ($processo.HasExited) { break }
        try {
            $saude = Invoke-RestMethod "http://localhost:$($i.Porta)/actuator/health" -TimeoutSec 3
            $ok = $saude.status -eq 'UP'
        } catch { }
        if (-not $ok) { Start-Sleep -Seconds 2 }
    }
    if (-not $ok) {
        Write-Host ' FALHOU' -ForegroundColor Red
        throw "$nome nao ficou saudavel. Veja logs\$nome.log e depois rode .\scripts\stop-all.ps1."
    }
    Write-Host ' OK' -ForegroundColor Green
}

# Prontidao pelo gateway: o Eureka e o cache do LoadBalancer levam alguns segundos para
# enxergar as instancias. So termina quando as rotas respondem e as duas frotas foram vistas.
Write-Host 'Aguardando o gateway enxergar todas as instancias (ate 90 s)...' -NoNewline
$limite = (Get-Date).AddSeconds(90)
$pendencias = @()
do {
    $pendencias = @()
    foreach ($rota in '/api/veiculos', '/api/clientes') {
        try { $null = Invoke-WebRequest "http://localhost:8080$rota" -UseBasicParsing -TimeoutSec 3 }
        catch { $pendencias += "$rota sem 200" }
    }
    foreach ($rota in '/api/veiculos/instancia', '/api/locacoes/diagnostico/frota') {
        $vistas = @()
        foreach ($n in 1..4) {
            try { $vistas += [int](Invoke-RestMethod "http://localhost:8080$rota" -TimeoutSec 3).porta } catch { }
        }
        foreach ($porta in 8081, 8091) { if ($vistas -notcontains $porta) { $pendencias += "$rota sem a porta $porta" } }
    }
    if ($pendencias.Count -gt 0) { Start-Sleep -Seconds 2 }
} while ($pendencias.Count -gt 0 -and (Get-Date) -lt $limite)
if ($pendencias.Count -gt 0) {
    Write-Host ' FALHOU' -ForegroundColor Red
    throw "Gateway nao ficou pronto em 90 s. Pendente: $($pendencias -join '; '). Veja logs\ e o Eureka (http://localhost:8761)."
}
Write-Host ' OK' -ForegroundColor Green

Write-Host ''
Write-Host 'Tudo pronto: gateway roteando para frota (8081 e 8091) e locacoes.'
Write-Host 'Eureka:  http://localhost:8761'
Write-Host 'Swagger: http://localhost:8080/swagger-ui.html'
