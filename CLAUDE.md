# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Regras obrigatórias

- **Nunca use `var`.** Declare toda variável com o nome explícito do tipo (`List<User> users = ...`), inclusive em `for`, try-with-resources e lambdas. Use `import`; não é para escrever o nome com o pacote inteiro.
- **Arquitetura MVC padrão.**
- **Testes não são necessários.** Não crie nem atualize testes, a menos que seja pedido.
- **Dúvidas de implementação:** se a resposta estiver no próprio código, leia o código e siga o que ele faz. Caso contrário, pergunte antes de implementar, já informando qual é a sua recomendação.

## Git

**Trabalhe sempre na `main`.** Não crie branches nem pull requests; os commits vão direto para a `main`.

Siga o [Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/): `tipo(escopo opcional): descrição`, com a descrição em português, como já está no histórico (`chore: cria projeto Spring Boot inicial`).

| Tipo | Uso |
| --- | --- |
| `feat` | nova funcionalidade |
| `fix` | correção de bug |
| `refactor` | mudança de código que não corrige bug nem adiciona funcionalidade |
| `perf` | melhoria de desempenho |
| `docs` | documentação |
| `style` | formatação, sem mudar o comportamento |
| `test` | testes |
| `build` | dependências e build (`pom.xml`) |
| `ci` | integração contínua |
| `chore` | manutenção que não se encaixa nos anteriores |
| `revert` | reverte um commit |

Mudança que quebra compatibilidade leva `!` depois do tipo ou escopo (`feat!: ...`) e um rodapé `BREAKING CHANGE: ...`.

## Comandos

Use o Maven Wrapper (no PowerShell, `.\mvnw.cmd`; no Git Bash, `./mvnw`).

```bash
./mvnw compile                               # compila
./mvnw spring-boot:run                       # roda a aplicação (porta 8080)
./mvnw clean package -Dmaven.test.skip=true  # gera o jar sem testes
```

Não há linter configurado.

## Arquitetura

API do CodeConnect em Java 21, Spring Boot 4.2.1 (Web MVC e Spring Data JPA) e Lombok. O frontend fica em um diretório irmão (`../frontend`), fora deste repositório.

O pacote base é `br.com.code_connect` (com underscore, porque `code-connect` não é um nome de pacote válido em Java). O projeto ainda está no esqueleto inicial: só existe a classe `CodeConnectApplication`. Novas classes devem ficar abaixo do pacote base, separadas por camada:

- `controller`: endpoints REST. A "view" do MVC é o JSON da resposta.
- `service`: regras de negócio. O controller não acessa o repository diretamente.
- `repository`: interfaces Spring Data JPA.
- `model`: entidades JPA.

## Banco de dados

Os drivers de H2 e PostgreSQL estão no `pom.xml`, mas nenhum datasource está configurado em `application.properties`, então a aplicação sobe com o H2 em memória. Credenciais devem vir de variáveis de ambiente (`${DB_PASSWORD}`), nunca escritas no arquivo versionado.

## Spring Boot 4

Os nomes mudaram em relação ao Boot 3: o starter web é `spring-boot-starter-webmvc`, e o Jackson é a versão 3 (pacote `tools.jackson`, exceto as anotações, que continuam em `com.fasterxml.jackson.annotation`).
