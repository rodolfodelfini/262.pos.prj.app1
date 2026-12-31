# Locadora de Veículos: ecossistema de microsserviços

**Tema escolhido:** 6. Locadora de veículos

## Integrante

- **Nome completo:** Rodolfo Delfini
- **Matrícula:** 6926001744

Trabalho individual.

**Repositório:** https://github.com/rodolfodelfini/262.pos.prj.app1

## Divisão de tarefas

Trabalho individual: Rodolfo Delfini fez todas as etapas (arquitetura, banco, frota, locações, resiliência, testes e documentação).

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
- MariaDB 10.11 ou superior, rodando em `localhost:3306` (testado com MariaDB 13.1)

O `start-all.ps1` procura o JDK 21 (Temurin, Microsoft ou `C:\Program Files\Java\jdk-21*`) e usa esse JDK só naquela janela, mesmo que outro Java seja o padrão da máquina. Para indicar outro caminho, defina `$env:JAVA21_HOME`.

## Execução no PowerShell

Na pasta raiz do projeto:

```powershell
# 1. Libera scripts apenas nesta janela
Set-ExecutionPolicy -Scope Process Bypass

# 2. Cria bancos, usuários, tabelas e dados (pede a senha do root do MariaDB)
.\scripts\setup-db.ps1

# 3. Compila e sobe tudo
.\scripts\start-all.ps1 -Build

# 4. Testa. O passo 3 só termina quando o gateway já roteia para as duas
#    instâncias da frota e para locações (limite de 90 s). Inclui o experimento de caos:
#    derruba as duas instâncias da frota, verifica o 503 e o circuito OPEN e religa tudo.
.\scripts\test-api.ps1
#    Sem o caos:
.\scripts\test-api.ps1 -SemCaos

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
- Circuit breaker: http://localhost:8082/actuator/circuitbreakers

## Regras de negócio

- Reserva só para veículo `DISPONIVEL` (senão 409) e cliente com CNH válida até o fim previsto (senão 422).
- Diárias = dias do período × diária da categoria, copiada na reserva.
- Multa de atraso = dias de atraso × diária × (1 + percentual da categoria / 100).
- O status do veículo acompanha a locação: reserva → `RESERVADO`, retirada → `LOCADO`, devolução ou cancelamento → `DISPONIVEL`.
- Se a frota estiver fora ou o circuito aberto, a operação é negada com 503 (ProblemDetail).

## Documentação

- [Arquitetura, fronteiras e endpoints](docs/arquitetura.md)
- [Modelo de dados](docs/modelo-dados.md)
- [Decisões, resiliência e troubleshooting no Windows](docs/decisoes.md)
- [Evidências](docs/evidencias/): saídas reais do `start-all.ps1`, do `test-api.ps1` (com o caos), do Actuator e do Eureka, e capturas de tela do Eureka (4 instâncias registradas), do Swagger agregado, do circuit breaker e do balanceamento (`instancia-8091.png`)

## Limitações conhecidas e melhorias futuras

- **Consistência entre serviços sem transação distribuída.** A locação é gravada e depois o status muda na frota. Se a frota falhar, a transação local é desfeita. Mas se o banco de locações falhar depois que a frota já aceitou o PATCH (raro), o veículo fica com status trocado até ajuste manual. Melhoria: Saga com eventos (outbox + mensageria).
- **Sem controle de concorrência na reserva.** Duas reservas simultâneas do mesmo veículo podem passar pela checagem `DISPONIVEL` antes do PATCH. Melhoria: o PATCH da frota aceitar só a transição esperada (`DISPONIVEL -> RESERVADO`) e devolver 409 nos outros casos, ou usar versão otimista.
- **Disponibilidade por status, não por agenda.** Um veículo reservado para fevereiro fica indisponível até lá. Melhoria: checar sobreposição de períodos.
- **Sem autenticação** (laboratório local) e com CORS aberto.
- **Resilience4j configurado por código.** Os parâmetros estão no Java, não em `application.properties`. Melhoria: migrar para o starter oficial `resilience4j-spring-boot4` (2.4.0, já publicado no Maven Central), com anotações, configuração por propriedades e os endpoints nativos do Actuator.
- **Sem testes unitários automatizados (JUnit).** A verificação é feita pelo `test-api.ps1` contra o sistema rodando.
- **O `test-api.ps1` cria registros novos a cada execução.** Para voltar aos dados iniciais, use `setup-db.ps1 -Reset`.
