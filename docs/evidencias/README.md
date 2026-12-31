# Evidências (saídas reais, 30/12/2026, Windows 11, Java 21 Temurin, MariaDB 13.1)

| Arquivo | Conteúdo |
|---|---|
| `01-start-all.txt` | `start-all.ps1 -Build`: compila e sobe as 5 instâncias com o Java 21 |
| `02-test-api.txt` | `test-api.ps1` completo: roteamento, round-robin, CRUD, validações (400/404/409/422) e o experimento de caos (as duas instâncias da frota derrubadas, 503, circuito OPEN, frota religada, circuito CLOSED) |
| `03-actuator-circuitbreakers.json` | `/actuator/circuitbreakers` do locacoes-service depois do teste |
| `04-actuator-metrica-cb.json` | métrica `resilience4j.circuitbreaker.calls` (tipos `successful`, `failed`, `ignored`) |
| `05-eureka-apps.json` | registro do Eureka com as instâncias |
| `06-log-fallback-locacoes.txt` | últimas linhas de fallback no log do locacoes-service durante o caos |
| `07-swagger-agregado.txt` | rotas `/v3/api-docs/frota` e `/v3/api-docs/locacoes` respondendo pelo gateway |
| `08-start-all-prontidao.txt` | `start-all.ps1` com a checagem de prontidão pelo gateway (rotas 200 e portas 8081/8091 vistas) |
| `09-test-api-semcaos.txt` | `test-api.ps1 -SemCaos` rodado imediatamente após o `start-all.ps1`, sem espera manual |
