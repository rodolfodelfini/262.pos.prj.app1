# Modelo de dados

## db_frota

```mermaid
erDiagram
    CATEGORIAS ||--o{ VEICULOS : classifica
    CATEGORIAS {
        bigint id PK
        varchar nome UK
        varchar descricao
        decimal valor_diaria
        decimal percentual_multa_atraso
    }
    VEICULOS {
        bigint id PK
        varchar placa UK
        varchar marca
        varchar modelo
        int ano
        int quilometragem
        varchar status
        bigint categoria_id FK
    }
```

## db_locacoes

```mermaid
erDiagram
    CLIENTES ||--o{ LOCACOES : realiza
    CLIENTES {
        bigint id PK
        varchar nome
        varchar cpf UK
        varchar email
        varchar telefone
        varchar cnh UK
        date validade_cnh
    }
    LOCACOES {
        bigint id PK
        bigint cliente_id FK
        bigint veiculo_id "referencia externa, sem FK"
        varchar veiculo_placa
        decimal valor_diaria
        decimal percentual_multa_atraso
        date data_inicio
        date data_fim_prevista
        date data_retirada
        date data_devolucao
        varchar status
        decimal valor_diarias
        decimal valor_multa
        decimal valor_total
    }
```
