# Decisões e trade-offs

1. **`veiculo_id` em `locacoes` não tem chave estrangeira.** Os bancos são separados (Database per Service), e uma FK entre bancos acoplaria os dois esquemas. A existência e o status do veículo são conferidos pela API do frota-service no momento da reserva.
2. **Placa, diária e percentual de multa são copiados para a locação na reserva.** O contrato vale pelo preço do dia em que foi fechado. Se a categoria mudar de preço depois, as locações já feitas não mudam, e o cálculo da multa não depende de a frota estar no ar.
3. **Multa de atraso = dias de atraso × diária × (1 + percentual / 100).** Cada dia de atraso custa uma diária mais o percentual da categoria. Exemplo testado: 2 dias × R$ 200 × 1,25 = R$ 500. Devolução antecipada não dá desconto: as diárias contratadas continuam valendo.
4. **Tabelas criadas por scripts; o usuário da aplicação não tem DDL.** O Hibernate roda com `ddl-auto=validate` e só confere se as entidades batem com o banco. Isso é privilégio mínimo: um bug ou uma injeção na aplicação não consegue apagar tabelas.
5. **Dois `RestClient.Builder`.** O `@LoadBalanced` resolve `http://frota-service` pelo Eureka e alterna as instâncias. O comum (`@Primary`) é usado pelo próprio cliente do Eureka: se ele usasse o builder balanceado, dependeria do Eureka para falar com o Eureka.
6. **Enum como VARCHAR.** O Hibernate 7 mapearia `@Enumerated(STRING)` para o tipo `ENUM` nativo do MariaDB, e o `validate` falharia contra a coluna `VARCHAR(20)` com `CHECK`. Por isso as entidades usam `@JdbcTypeCode(SqlTypes.VARCHAR)`.
7. **Códigos HTTP.** 400 = dado malformado (Bean Validation); 404 = recurso inexistente; 409 = conflito de estado (veículo indisponível, transição inválida, duplicidade); 422 = regra de negócio (CNH vencida antes do fim da locação, datas incoerentes); 503 = frota indisponível (fallback).
8. **Ordem na reserva.** Valida o cliente e a CNH (local, barato) antes de chamar a frota. Grava a locação com `saveAndFlush` e só então muda o status na frota. Se a chamada à frota falhar, a exceção desfaz a transação local, e a locação não fica gravada sem o veículo reservado.

## Resiliência (Resilience4j)

Configurada por código em `ResilienceConfig`, usando os módulos `resilience4j-circuitbreaker`, `-retry`, `-bulkhead` e `-micrometer` 2.3.0, sem o starter de Spring Boot. Motivo: a implementação foi feita com a API da biblioteca, que não depende de autoconfiguração do Spring Boot. O custo é configurar tudo em Java e escrever um endpoint próprio do Actuator (`CircuitBreakersEndpoint`). Já existe o starter oficial `io.github.resilience4j:resilience4j-spring-boot4` (2.4.0) no Maven Central. Migrar para ele, com as anotações `@CircuitBreaker`/`@Retry`/`@Bulkhead`, configuração em `application.properties` e os endpoints nativos do Actuator, fica como melhoria futura.

| Padrão | Configuração | Por quê |
|---|---|---|
| Circuit Breaker `frota` | janela de 6 chamadas, mínimo 4, abre com 50% de falhas, 10 s aberto, 2 chamadas de teste em meio-aberto | valores pequenos para o experimento ser visível em segundos |
| 4xx não conta | `ignoreExceptions(HttpClientErrorException)` | 404 "veículo não existe" é resposta válida da frota, não falha |
| Retry | 3 tentativas, 300 ms, **só nas leituras (GET)** | repetir o PATCH de status pode duplicar efeito; a leitura é idempotente |
| Bulkhead | até 10 chamadas simultâneas, espera de 200 ms | se a frota ficar lenta, não esgota as threads do locacoes-service |
| Fallback | qualquer falha que não seja 4xx vira `503 Frota indisponivel` (ProblemDetail + `Retry-After: 10`) | nega a reserva em vez de criar locação sem garantia do veículo |

Ordem dos decoradores na leitura: Retry → CircuitBreaker → Bulkhead → HTTP. Cada tentativa conta para o circuito, então ele abre rápido quando a frota cai.

Estado exposto em `GET http://localhost:8082/actuator/circuitbreakers` e nas métricas `resilience4j.circuitbreaker.*`.

## Troubleshooting (mínimo de 3 problemas reais no Windows)


### 1. Java 24 no lugar do Java 21

- **Sintoma:** `java -version` mostrava 24; `JAVA_HOME` apontava para `C:\Program Files\Java\jdk-24` e o `mvn` compilava com ele.
- **Causa:** o JDK 24 instalado antes é o padrão da máquina (PATH e `JAVA_HOME`).
- **Solução:** instalado o Temurin 21 sem remover o 24. O `start-all.ps1` localiza o JDK 21 (ou usa `$env:JAVA21_HOME`), define `JAVA_HOME` e o PATH **só naquela janela** e sobe os serviços com o `java.exe` dele pelo caminho completo.

### 2. `setup-db.ps1` não achava o cliente do MariaDB 13.1

- **Sintoma:** `Cliente do MariaDB nao encontrado`.
- **Causa:** o instalador do MariaDB 13.1 não coloca a pasta `bin` no PATH, e a busca original não encontrava o executável na pasta de instalação.
- **Solução:** a busca foi reescrita: se `mariadb`/`mysql` não estiverem no PATH, procura em `%ProgramFiles%\MariaDB*\bin` (versão mais nova primeiro), testando `mariadb.exe` e `mysql.exe`.

### 3. JVM continuava rodando depois de "parada" (jar travado no `clean`)

- **Sintoma:** `mvn clean` falhou com `Failed to delete ...\eureka-server.jar: O arquivo já está sendo usado por outro processo`.
- **Causa:** o `java` do PATH era o atalho do Oracle em `C:\Program Files\Common Files\Oracle\Java\javapath`. Ele inicia a JVM real como processo **filho**; o `Start-Process -PassThru` devolveu o PID do atalho, e o `Stop-Process` nesse PID deixou a JVM viva, segurando o `.jar`.
- **Solução:** encerrar a JVM real (PID visto no log/`Get-CimInstance Win32_Process`) e fazer o `start-all.ps1` chamar o `java.exe` do JDK 21 pelo caminho completo, de modo que o PID salvo em `.pids.json` seja o da própria JVM e o `stop-all.ps1` funcione.

### 4. POST sem corpo voltava 415 no PowerShell 5.1

- **Sintoma:** no teste "Devolver de novo (409)", veio `415 Content-Type 'application/x-www-form-urlencoded;charset=UTF-8' is not supported`.
- **Causa:** o `Invoke-WebRequest` do Windows PowerShell 5.1, num POST sem `-Body`, envia `Content-Type: application/x-www-form-urlencoded`. O endpoint aceita um corpo JSON opcional, então o Spring recusa o tipo antes de chegar à regra de negócio.
- **Solução:** a função `Chamar` do `test-api.ps1` envia `{}` como JSON em POST, PUT e PATCH sem corpo. Clientes reais (Swagger, curl com `-H "Content-Type: application/json"`) não passam por isso.

### 5. Gateway respondia 503 logo depois do `start-all`

- **Sintoma:** as primeiras chamadas a `/api/locacoes` voltaram 503 sem corpo, e o log do gateway mostrava `No servers available for service: locacoes-service`.
- **Causa:** o gateway sobe por último, mas o cache do LoadBalancer e a busca no Eureka (`registry-fetch-interval-seconds=5`) levam alguns segundos para enxergar as instâncias.
- **Solução:** o `start-all.ps1` agora só termina quando o gateway responde 200 em `/api/veiculos` e `/api/clientes` e as portas 8081 e 8091 já apareceram em `/api/veiculos/instancia` (gateway → frota) e em `/api/locacoes/diagnostico/frota` (locações → frota). O limite é de 90 s; se passar disso, o script falha dizendo o que ficou pendente. O `test-api.ps1` pode ser rodado logo em seguida.
