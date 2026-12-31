# Locadora de Veículos: ecossistema de microsserviços

**Tema escolhido:** 6. Locadora de veículos

## Integrante

- **Nome completo:** Rodolfo Delfini
- **Matrícula:** 6926001744

Trabalho individual.

## Resumo do sistema

| Serviço | Porta | Responsabilidade |
|---|---|---|
| `eureka-server` | 8761 | Registro e descoberta de serviços |
| `api-gateway` | 8080 | Entrada única, rotas `lb://` e Swagger agregado |
| `frota-service` (serviço A) | 8081 e 8091 | Categorias e veículos |
| `locacoes-service` (serviço B) | 8082 | Clientes, reservas, retiradas e devoluções |

## Pré-requisitos

- Windows com PowerShell
- Java 21 (`java -version`)
- Maven 3.9 ou superior (`mvn -version`)
- MariaDB 10.11 ou superior, rodando em `localhost:3306`

## Execução no PowerShell

Na pasta raiz do projeto:

```powershell
# 1. Libera scripts apenas nesta janela
Set-ExecutionPolicy -Scope Process Bypass

# 2. Cria bancos, usuários, tabelas e dados (pede a senha do root do MariaDB)
.\scripts\setup-db.ps1

# 3. Compila e sobe tudo
.\scripts\start-all.ps1 -Build

# 4. Testa
.\scripts\test-api.ps1

# 5. Encerra
.\scripts\stop-all.ps1
```

Para voltar aos dados iniciais: `.\scripts\setup-db.ps1 -Reset` (apaga os dados atuais).

As senhas `lab_frota_123` e `lab_locacoes_123` são de laboratório. Se mudar a senha de um usuário no banco, defina `$env:FROTA_DB_PASSWORD` ou `$env:LOCACOES_DB_PASSWORD` antes de subir. Se o seu MariaDB não usa a porta 3306, defina `$env:DB_PORT` antes dos passos 2 e 3.

## Acesso

- Eureka: http://localhost:8761
- Swagger agregado: http://localhost:8080/swagger-ui.html
- Instância da frota: http://localhost:8080/api/veiculos/instancia
- Round-robin entre serviços: http://localhost:8080/api/locacoes/diagnostico/frota

## Documentação

Veja a pasta [docs](docs/).

## Limitações conhecidas e melhorias futuras

PREENCHER ao final.
