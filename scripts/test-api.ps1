# Testes pelo gateway: saude, roteamento, CRUD, validacoes, regras de locacao e experimento de caos.
# Uso: .\scripts\test-api.ps1            (tudo, inclusive o caos: derruba e religa a frota)
#      .\scripts\test-api.ps1 -SemCaos   (pula o experimento de caos)
# Pode rodar varias vezes: cria registros novos com placa, CPF e CNH aleatorios.
param([switch]$SemCaos)
$ErrorActionPreference = 'Stop'
$base = 'http://localhost:8080'
$api = "$base/api"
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

# Chamada HTTP que nao lanca excecao em 4xx/5xx (compativel com Windows PowerShell 5.1)
function Chamar([string]$Metodo, [string]$Url, $Corpo = $null) {
    $p = @{ Method = $Metodo; Uri = $Url; UseBasicParsing = $true; TimeoutSec = 15 }
    # Sem corpo, o PowerShell 5.1 envia x-www-form-urlencoded e o Spring responde 415: manda {} em JSON
    if ($null -eq $Corpo -and $Metodo -in 'POST', 'PUT', 'PATCH') { $Corpo = @{} }
    if ($null -ne $Corpo) {
        $p.ContentType = 'application/json; charset=utf-8'
        $p.Body = [Text.Encoding]::UTF8.GetBytes(($Corpo | ConvertTo-Json -Depth 5))
    }
    try {
        $r = Invoke-WebRequest @p
        $status = [int]$r.StatusCode; $texto = $r.Content; $cab = $r.Headers
    } catch {
        $resp = $_.Exception.Response
        if (-not $resp) { throw }
        $status = [int]$resp.StatusCode; $cab = $resp.Headers
        $texto = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd()
    }
    $json = $null
    if ($texto) { try { $json = $texto | ConvertFrom-Json } catch { } }
    [pscustomobject]@{ Status = $status; Json = $json; Texto = $texto; Cabecalhos = $cab }
}

function Esperar([int]$Esperado, $Resposta) {
    if ($Resposta.Status -ne $Esperado) { throw "esperado $Esperado, veio $($Resposta.Status): $($Resposta.Texto)" }
}

$rnd = New-Object Random
function Digitos([int]$n) { -join (1..$n | ForEach-Object { $rnd.Next(0, 10) }) }
$hoje = Get-Date
function Dia([int]$d) { $hoje.AddDays($d).ToString('yyyy-MM-dd') }

Write-Host '== Etapa 1: saude e roteamento' -ForegroundColor Cyan
Testar 'Saude do gateway' {
    $r = Invoke-RestMethod "$base/actuator/health"
    if ($r.status -ne 'UP') { throw "status $($r.status)" }
    $r.status
}
Testar 'Rota para frota-service' {
    $r = Invoke-RestMethod "$api/veiculos/instancia"
    "porta $($r.porta)"
}
Testar 'Round-robin locacoes -> frota' {
    $portas = 1..6 | ForEach-Object { (Invoke-RestMethod "$api/locacoes/diagnostico/frota").porta }
    $distintas = @($portas | Select-Object -Unique).Count
    if ($distintas -lt 2) { throw "so uma instancia respondeu: $($portas -join ', ')" }
    $portas -join ', '
}
Testar 'Cabecalho X-Instance-Port alterna pelo gateway' {
    $portas = 1..6 | ForEach-Object { (Chamar GET "$api/categorias").Cabecalhos['X-Instance-Port'] }
    if (@($portas | Select-Object -Unique).Count -lt 2) { throw "portas: $($portas -join ', ')" }
    $portas -join ', '
}

Write-Host '== Etapa 2: frota (categorias e veiculos)' -ForegroundColor Cyan
$sufixo = Digitos 6
$cat = $null; $vei = $null
Testar 'POST /categorias (201)' {
    $r = Chamar POST "$api/categorias" @{ nome = "Teste $sufixo"; descricao = 'Criada pelo test-api'; valorDiaria = 150.00; percentualMultaAtraso = 20.00 }
    Esperar 201 $r; $script:cat = $r.Json; "id $($cat.id)"
}
Testar 'GET /categorias/{id} (200)' { $r = Chamar GET "$api/categorias/$($cat.id)"; Esperar 200 $r; $r.Json.nome }
Testar 'PUT /categorias/{id} (200)' {
    $r = Chamar PUT "$api/categorias/$($cat.id)" @{ nome = "Teste $sufixo"; descricao = 'Atualizada'; valorDiaria = 200.00; percentualMultaAtraso = 25.00 }
    Esperar 200 $r; "diaria $($r.Json.valorDiaria), multa $($r.Json.percentualMultaAtraso)%"
}
$placa = 'TST' + (Digitos 4)
Testar 'POST /veiculos (201)' {
    $r = Chamar POST "$api/veiculos" @{ placa = $placa; marca = 'Fiat'; modelo = 'Argo 1.0'; ano = 2025; quilometragem = 100; categoriaId = $cat.id }
    Esperar 201 $r; $script:vei = $r.Json; "id $($vei.id), placa $($vei.placa), $($vei.status)"
}
Testar 'PUT /veiculos/{id} (200)' {
    $r = Chamar PUT "$api/veiculos/$($vei.id)" @{ placa = $placa; marca = 'Fiat'; modelo = 'Argo Drive 1.0'; ano = 2025; quilometragem = 350; categoriaId = $cat.id }
    Esperar 200 $r; "$($r.Json.modelo), $($r.Json.quilometragem) km"
}
Testar 'GET /veiculos?status=DISPONIVEL (200)' {
    $r = Chamar GET "$api/veiculos?status=DISPONIVEL"; Esperar 200 $r
    if (@($r.Json | Where-Object { $_.status -ne 'DISPONIVEL' }).Count -gt 0) { throw 'veio veiculo com outro status' }
    "$(@($r.Json).Count) disponiveis"
}
Testar 'PATCH /veiculos/{id}/status MANUTENCAO e volta (200)' {
    $r = Chamar PATCH "$api/veiculos/$($vei.id)/status" @{ status = 'MANUTENCAO' }; Esperar 200 $r
    $r = Chamar PATCH "$api/veiculos/$($vei.id)/status" @{ status = 'DISPONIVEL' }; Esperar 200 $r
    $r.Json.status
}

Write-Host '== Etapa 2: erros da frota (ProblemDetail)' -ForegroundColor Cyan
Testar 'Veiculo invalido (400 com campos)' {
    $r = Chamar POST "$api/veiculos" @{ placa = 'abc'; marca = ''; modelo = 'X'; ano = 1800; quilometragem = -1; categoriaId = 1 }
    Esperar 400 $r
    if (-not $r.Json.erros) { throw 'sem lista de erros' }
    ($r.Json.erros.PSObject.Properties | ForEach-Object { "$($_.Name): $($_.Value)" }) -join '; '
}
Testar 'Veiculo inexistente (404)' { $r = Chamar GET "$api/veiculos/999999"; Esperar 404 $r; "$($r.Json.title): $($r.Json.detail)" }
Testar 'Placa duplicada (409)' {
    $r = Chamar POST "$api/veiculos" @{ placa = $placa; marca = 'Fiat'; modelo = 'Argo'; ano = 2025; quilometragem = 0; categoriaId = $cat.id }
    Esperar 409 $r; $r.Json.detail
}
Testar 'Excluir categoria com veiculos (409)' { $r = Chamar DELETE "$api/categorias/1"; Esperar 409 $r; $r.Json.detail }
Testar 'Content-Type de erro e application/problem+json' {
    $r = Chamar GET "$api/categorias/999999"; Esperar 404 $r
    $tipo = $r.Cabecalhos['Content-Type']
    if ($tipo -notlike 'application/problem+json*') { throw "veio $tipo" }
    $tipo
}

Write-Host '== Etapa 3: clientes' -ForegroundColor Cyan
$cli = $null
$cpf = Digitos 11; $cnh = Digitos 11
Testar 'POST /clientes (201)' {
    $r = Chamar POST "$api/clientes" @{ nome = 'Cliente Teste'; cpf = $cpf; email = 'teste@example.com'; telefone = '61900000099'; cnh = $cnh; validadeCnh = (Dia 3650) }
    Esperar 201 $r; $script:cli = $r.Json; "id $($cli.id)"
}
Testar 'PUT /clientes/{id} (200)' {
    $r = Chamar PUT "$api/clientes/$($cli.id)" @{ nome = 'Cliente Teste Atualizado'; cpf = $cpf; email = 'teste2@example.com'; telefone = '61900000099'; cnh = $cnh; validadeCnh = (Dia 3650) }
    Esperar 200 $r; $r.Json.nome
}
Testar 'Cliente invalido (400)' {
    $r = Chamar POST "$api/clientes" @{ nome = ''; cpf = '123'; email = 'nao-e-email'; cnh = 'x' }
    Esperar 400 $r; ($r.Json.erros.PSObject.Properties | ForEach-Object Name) -join ', '
}
Testar 'CPF duplicado (409)' {
    $r = Chamar POST "$api/clientes" @{ nome = 'Outro'; cpf = $cpf; email = 'o@example.com'; cnh = (Digitos 11); validadeCnh = (Dia 365) }
    Esperar 409 $r; $r.Json.detail
}
Testar 'CRUD: criar e excluir cliente sem locacoes (204)' {
    $r = Chamar POST "$api/clientes" @{ nome = 'Temporario'; cpf = (Digitos 11); email = 't@example.com'; cnh = (Digitos 11); validadeCnh = (Dia 365) }
    Esperar 201 $r
    $d = Chamar DELETE "$api/clientes/$($r.Json.id)"; Esperar 204 $d
    $g = Chamar GET "$api/clientes/$($r.Json.id)"; Esperar 404 $g
    "cliente $($r.Json.id) excluido"
}

Write-Host '== Etapa 3: locacoes (reservar, retirar, devolver, cancelar)' -ForegroundColor Cyan
$loc = $null
Testar 'Reservar (201) e calcular diarias' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = $vei.id; dataInicio = (Dia 0); dataFimPrevista = (Dia 3) }
    Esperar 201 $r; $script:loc = $r.Json
    if ([decimal]$loc.valorDiarias -ne 600) { throw "diarias $($loc.valorDiarias), esperado 600 (3 x 200)" }
    "locacao $($loc.id) $($loc.status), 3 diarias = $($loc.valorDiarias)"
}
Testar 'Veiculo ficou RESERVADO na frota' { $r = Chamar GET "$api/veiculos/$($vei.id)"; if ($r.Json.status -ne 'RESERVADO') { throw $r.Json.status }; $r.Json.status }
Testar 'Recusar veiculo indisponivel (409)' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = $vei.id; dataInicio = (Dia 0); dataFimPrevista = (Dia 2) }
    Esperar 409 $r; $r.Json.detail
}
Testar 'Recusar CNH vencida (422)' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = 5; veiculoId = 3; dataInicio = (Dia 0); dataFimPrevista = (Dia 2) }
    Esperar 422 $r; $r.Json.detail
}
Testar 'Veiculo inexistente na reserva (404)' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = 999999; dataInicio = (Dia 0); dataFimPrevista = (Dia 2) }
    Esperar 404 $r; $r.Json.detail
}
Testar 'Reserva com datas invalidas (400)' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = $vei.id; dataInicio = '2020-01-01'; dataFimPrevista = '2020-01-01' }
    Esperar 400 $r; ($r.Json.erros.PSObject.Properties | ForEach-Object Name) -join ', '
}
Testar 'Retirar (200) -> EM_ANDAMENTO e veiculo LOCADO' {
    $r = Chamar POST "$api/locacoes/$($loc.id)/retirada" @{ data = (Dia 0) }; Esperar 200 $r
    $v = Chamar GET "$api/veiculos/$($vei.id)"
    if ($r.Json.status -ne 'EM_ANDAMENTO' -or $v.Json.status -ne 'LOCADO') { throw "$($r.Json.status) / $($v.Json.status)" }
    "$($r.Json.status) / veiculo $($v.Json.status)"
}
Testar 'Devolver com 2 dias de atraso (200) e calcular multa' {
    $r = Chamar POST "$api/locacoes/$($loc.id)/devolucao" @{ data = (Dia 5) }; Esperar 200 $r
    # multa = 2 dias x 200 x (1 + 25/100) = 500; total = 600 + 500
    if ([decimal]$r.Json.valorMulta -ne 500 -or [decimal]$r.Json.valorTotal -ne 1100) { throw "multa $($r.Json.valorMulta), total $($r.Json.valorTotal)" }
    "$($r.Json.status), multa $($r.Json.valorMulta), total $($r.Json.valorTotal)"
}
Testar 'Veiculo voltou a DISPONIVEL' { $r = Chamar GET "$api/veiculos/$($vei.id)"; if ($r.Json.status -ne 'DISPONIVEL') { throw $r.Json.status }; $r.Json.status }
Testar 'Devolver de novo (409)' { $r = Chamar POST "$api/locacoes/$($loc.id)/devolucao" $null; Esperar 409 $r; $r.Json.detail }
Testar 'Reservar e cancelar (200) -> CANCELADA e veiculo DISPONIVEL' {
    $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = $vei.id; dataInicio = (Dia 1); dataFimPrevista = (Dia 2) }; Esperar 201 $r
    $c = Chamar POST "$api/locacoes/$($r.Json.id)/cancelamento" $null; Esperar 200 $c
    $v = Chamar GET "$api/veiculos/$($vei.id)"
    if ($c.Json.status -ne 'CANCELADA' -or $v.Json.status -ne 'DISPONIVEL') { throw "$($c.Json.status) / $($v.Json.status)" }
    "locacao $($r.Json.id) $($c.Json.status) / veiculo $($v.Json.status)"
}
Testar 'Excluir cliente com locacoes (409)' { $r = Chamar DELETE "$api/clientes/$($cli.id)"; Esperar 409 $r; $r.Json.detail }

if (-not $SemCaos) {
    Write-Host '== Etapa 4: experimento de caos (derruba as duas instancias da frota)' -ForegroundColor Cyan
    $arquivoPids = Join-Path $PSScriptRoot '.pids.json'
    $cbUrl = 'http://localhost:8082/actuator/circuitbreakers'

    Testar 'Circuito fechado antes do caos' {
        $r = Invoke-RestMethod $cbUrl
        if ($r.frota.estado -ne 'CLOSED') { throw $r.frota.estado }
        $r.frota.estado
    }

    $registros = @(Get-Content $arquivoPids -Raw | ConvertFrom-Json | ForEach-Object { $_ })
    foreach ($reg in $registros | Where-Object { $_.Porta -in 8081, 8091 }) {
        Stop-Process -Id $reg.Id -Force -ErrorAction SilentlyContinue
        Write-Host "  derrubado $($reg.Nome) (pid $($reg.Id)) as $(Get-Date -Format HH:mm:ss)"
    }
    Start-Sleep -Seconds 2

    Testar 'Reservas com a frota fora: 503 (fallback) e circuito OPEN' {
        $codigos = 1..8 | ForEach-Object {
            (Chamar POST "$api/locacoes" @{ clienteId = 1; veiculoId = 3; dataInicio = (Dia 0); dataFimPrevista = (Dia 1) }).Status
        }
        $estado = (Invoke-RestMethod $cbUrl).frota.estado
        if (@($codigos | Where-Object { $_ -ne 503 }).Count -gt 0) { throw "codigos: $($codigos -join ', ')" }
        if ($estado -ne 'OPEN') { throw "circuito $estado" }
        "codigos $($codigos -join ', '); circuito $estado"
    }
    Testar 'Resposta 503 em ProblemDetail' {
        $r = Chamar POST "$api/locacoes" @{ clienteId = 1; veiculoId = 3; dataInicio = (Dia 0); dataFimPrevista = (Dia 1) }
        Esperar 503 $r; "$($r.Json.title): $($r.Json.detail)"
    }

    # Religa as duas instancias com o mesmo Java 21 do start-all
    $jdk21 = $env:JAVA21_HOME
    if (-not $jdk21) {
        $jdk21 = Get-ChildItem "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Java" `
            -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1 -ExpandProperty FullName
    }
    $raiz = Split-Path $PSScriptRoot -Parent
    $jar = Join-Path $raiz 'frota-service/target/frota-service.jar'
    $novos = @()
    foreach ($porta in 8081, 8091) {
        $nome = "frota-service-$porta"
        $p = Start-Process -FilePath (Join-Path $jdk21 'bin\java.exe') -ArgumentList '-jar', "`"$jar`"", "--server.port=$porta" `
            -RedirectStandardOutput (Join-Path $raiz "logs/$nome.log") -RedirectStandardError (Join-Path $raiz "logs/$nome.err.log") `
            -PassThru -WindowStyle Hidden
        $novos += @{ Nome = $nome; Id = $p.Id; Porta = $porta }
        Write-Host "  religado $nome (pid $($p.Id)) as $(Get-Date -Format HH:mm:ss)"
    }
    $todos = @($registros | Where-Object { $_.Porta -notin 8081, 8091 } | ForEach-Object { @{ Nome = $_.Nome; Id = $_.Id; Porta = $_.Porta } }) + $novos
    ConvertTo-Json -InputObject $todos | Set-Content $arquivoPids

    Testar 'Frota volta e o circuito fecha (reserva 201)' {
        $limite = (Get-Date).AddSeconds(150); $estado = ''; $status = 0
        while ((Get-Date) -lt $limite) {
            Start-Sleep -Seconds 5
            $status = (Chamar GET "$api/locacoes/diagnostico/frota").Status
            $estado = (Invoke-RestMethod $cbUrl).frota.estado
            if ($status -eq 200 -and $estado -eq 'CLOSED') { break }
        }
        if ($estado -ne 'CLOSED') { throw "circuito $estado, diagnostico $status" }
        $r = Chamar POST "$api/locacoes" @{ clienteId = $cli.id; veiculoId = $vei.id; dataInicio = (Dia 1); dataFimPrevista = (Dia 2) }
        Esperar 201 $r
        $null = Chamar POST "$api/locacoes/$($r.Json.id)/cancelamento" $null
        "circuito $estado as $(Get-Date -Format HH:mm:ss); reserva $($r.Json.id) criada (e cancelada)"
    }
}

Write-Host ''
if ($script:falhas -gt 0) { Write-Host "$($script:falhas) teste(s) falharam." -ForegroundColor Red; exit 1 }
Write-Host 'Todos os testes passaram.' -ForegroundColor Green
