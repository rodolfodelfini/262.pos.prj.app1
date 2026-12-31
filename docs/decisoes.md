# Decisões e trade-offs

Escreva com as suas palavras. Pontos que esta base já decidiu e você precisa saber justificar:

1. `veiculo_id` em `locacoes` não tem chave estrangeira, porque os bancos são separados.
2. Placa, diária e percentual de multa são copiados para a locação no momento da reserva.
3. Multa de atraso = dias de atraso x diária x (1 + percentual / 100).
4. As tabelas são criadas por scripts, e o usuário da aplicação não tem permissão de DDL.
5. Há dois `RestClient.Builder`: um comum e um `@LoadBalanced`.

## Troubleshooting (mínimo de 3 problemas reais no Windows)

Anote aqui cada erro que aparecer, com a solução.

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
