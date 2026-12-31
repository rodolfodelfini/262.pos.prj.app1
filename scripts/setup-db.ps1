# Cria bancos, usuarios, tabelas e carga inicial. Pede a senha do root do MariaDB.
# Uso: .\scripts\setup-db.ps1          (cria)
#      .\scripts\setup-db.ps1 -Reset   (apaga os dados e recria)
param([switch]$Reset)
$ErrorActionPreference = 'Stop'

$cliente = Get-Command mariadb, mysql -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty Source
if (-not $cliente) {
    $pastas = Get-ChildItem $env:ProgramFiles -Directory -Filter 'MariaDB*' | Sort-Object Name -Descending
    foreach ($pasta in $pastas) {
        foreach ($exe in 'mariadb.exe', 'mysql.exe') {
            $caminho = Join-Path $pasta.FullName "bin\$exe"
            if (-not $cliente -and (Test-Path $caminho)) { $cliente = $caminho }
        }
    }
}
if (-not $cliente) { throw 'Cliente do MariaDB nao encontrado. Instale o MariaDB ou adicione a pasta bin ao PATH.' }

$porta = 3306
if ($env:DB_PORT) { $porta = $env:DB_PORT }
$arquivo = 'setup.sql'
if ($Reset) { $arquivo = 'reset-db.sql' }

Push-Location $PSScriptRoot
try {
    & $cliente -h localhost --protocol=tcp -P $porta -u root -p --default-character-set=utf8mb4 -e "source $arquivo"
    if ($LASTEXITCODE -ne 0) { throw "Falha ao executar $arquivo (codigo $LASTEXITCODE)." }
    Write-Host "Banco pronto ($arquivo)." -ForegroundColor Green
}
finally { Pop-Location }
