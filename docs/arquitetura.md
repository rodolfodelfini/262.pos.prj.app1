# Arquitetura

```mermaid
flowchart LR
    C[Cliente / Swagger] --> G[api-gateway :8080]
    G -->|lb://frota-service| F1[frota-service :8081]
    G -->|lb://frota-service| F2[frota-service :8091]
    G -->|lb://locacoes-service| L[locacoes-service :8082]
    L -->|RestClient @LoadBalanced| F1
    L -->|RestClient @LoadBalanced| F2
    F1 --> DF[(db_frota)]
    F2 --> DF
    L --> DL[(db_locacoes)]
    G -.descoberta.-> E[eureka-server :8761]
    F1 -.registro.-> E
    F2 -.registro.-> E
    L -.registro.-> E
```

## Fronteiras de serviço

- **Frota:** o que a locadora possui, quanto custa e em que estado está cada veículo.
- **Locações:** quem aluga, por quanto tempo e quanto paga.

**Justificativa da divisão.** Os dois contextos mudam por motivos diferentes e têm donos diferentes no negócio: a frota é gerida pela operação (compra, preço por categoria, manutenção), e as locações pelo atendimento (cadastro de cliente, contrato, cobrança). Cada serviço tem o próprio banco (`db_frota`, `db_locacoes`), com usuário próprio e sem acesso ao banco do outro. A única dependência é **locações → frota**, por HTTP via Eureka, para consultar o veículo e mudar o status dele. A frota não conhece locações. Por isso a frota pode escalar sozinha (duas instâncias, 8081 e 8091), e uma falha dela degrada só as operações de locação que dependem dela, que é o que o Resilience4j controla.

## Endpoints (pelo gateway, prefixo `http://localhost:8080/api`)

Todos os erros saem em `application/problem+json` (ProblemDetail). Erros de validação trazem o campo `erros` com a mensagem de cada campo.

### Frota (`frota-service`). Toda resposta traz o cabeçalho `X-Instance-Port`

| Método | Rota | Descrição | Códigos |
|---|---|---|---|
| GET | `/categorias` | Lista categorias | 200 |
| GET | `/categorias/{id}` | Busca categoria | 200, 404 |
| POST | `/categorias` | Cria categoria | 201, 400, 409 (nome repetido) |
| PUT | `/categorias/{id}` | Atualiza categoria | 200, 400, 404, 409 |
| DELETE | `/categorias/{id}` | Exclui categoria sem veículos | 204, 404, 409 |
| GET | `/veiculos?status=` | Lista veículos (filtro opcional por status) | 200 |
| GET | `/veiculos/{id}` | Busca veículo (inclui diária e multa da categoria) | 200, 404 |
| POST | `/veiculos` | Cria veículo | 201, 400, 404 (categoria), 409 (placa) |
| PUT | `/veiculos/{id}` | Atualiza dados do veículo (não muda status) | 200, 400, 404, 409 |
| PATCH | `/veiculos/{id}/status` | Muda status (`DISPONIVEL`, `RESERVADO`, `LOCADO`, `MANUTENCAO`, `INATIVO`) | 200, 400, 404 |
| DELETE | `/veiculos/{id}` | Exclui veículo que não esteja reservado ou locado | 204, 404, 409 |
| GET | `/veiculos/instancia` | Instância que respondeu (diagnóstico) | 200 |

### Locações (`locacoes-service`)

| Método | Rota | Descrição | Códigos |
|---|---|---|---|
| GET | `/clientes` | Lista clientes | 200 |
| GET | `/clientes/{id}` | Busca cliente | 200, 404 |
| POST | `/clientes` | Cria cliente | 201, 400, 409 (CPF/CNH repetido) |
| PUT | `/clientes/{id}` | Atualiza cliente | 200, 400, 404, 409 |
| DELETE | `/clientes/{id}` | Exclui cliente sem locações | 204, 404, 409 |
| GET | `/locacoes?status=&clienteId=` | Lista locações | 200 |
| GET | `/locacoes/{id}` | Busca locação | 200, 404 |
| POST | `/locacoes` | Reserva: `{clienteId, veiculoId, dataInicio, dataFimPrevista}` | 201, 400, 404, 409 (veículo indisponível), 422 (CNH vencida), 503 (frota fora) |
| POST | `/locacoes/{id}/retirada` | Retirada: `{data}` opcional (padrão: hoje) | 200, 404, 409, 422, 503 |
| POST | `/locacoes/{id}/devolucao` | Devolução: `{data}` opcional; calcula a multa | 200, 404, 409, 422, 503 |
| POST | `/locacoes/{id}/cancelamento` | Cancela reserva | 200, 404, 409, 503 |
| GET | `/locacoes/diagnostico/frota` | Instância da frota que atendeu o locacoes-service | 200, 503 |

### Observabilidade

- `http://localhost:8082/actuator/circuitbreakers`: estado e contadores do circuit breaker `frota`
- `http://localhost:8082/actuator/metrics/resilience4j.circuitbreaker.state` (e `.calls`, `.failure.rate`)
- `/actuator/health` em todos os serviços

## Ciclo de vida da locação

```mermaid
stateDiagram-v2
    [*] --> RESERVADA: POST /locacoes (veículo -> RESERVADO)
    RESERVADA --> EM_ANDAMENTO: retirada (veículo -> LOCADO)
    RESERVADA --> CANCELADA: cancelamento (veículo -> DISPONIVEL)
    EM_ANDAMENTO --> FINALIZADA: devolução + multa (veículo -> DISPONIVEL)
```
