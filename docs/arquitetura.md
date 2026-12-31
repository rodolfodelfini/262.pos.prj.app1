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

PREENCHER: justificativa da divisão.

## Endpoints (pelo gateway)

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/veiculos/instancia` | Instância da frota que respondeu |
| GET | `/api/locacoes/diagnostico/frota` | Instância da frota que atendeu o locacoes-service |
