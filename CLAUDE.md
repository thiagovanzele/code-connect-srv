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
./mvnw spring-boot:run                       # roda a aplicação (porta 8080; o banco precisa estar no ar)
./mvnw clean package -Dmaven.test.skip=true  # gera o jar sem testes
```

A aplicação só sobe com um `.env` na raiz (copie de `.env.example` e preencha): o Spring e o Compose leem o mesmo arquivo. Rode os comandos a partir da raiz, porque o `.env` é lido do diretório de execução.

O `docker-compose.yml` fica na pasta acima (`../`), fora deste repositório, e sobe PostgreSQL, API (perfil prod) e frontend. Rode a partir dela:

```bash
docker compose --env-file backend/.env up --build   # sobe tudo
docker compose --env-file backend/.env up -d postgres   # sobe só o banco, para o perfil dev
docker compose --env-file backend/.env down         # para os containers; os dados ficam no volume
docker compose --env-file backend/.env down -v      # apaga também os dados
```

Não há linter configurado.

## Arquitetura

API do CodeConnect em Java 21, Spring Boot 4.2.1 (Web MVC e Spring Data JPA) e Lombok. O frontend fica em um diretório irmão (`../frontend`), fora deste repositório.

O pacote base é `br.com.code_connect` (com underscore, porque `code-connect` não é um nome de pacote válido em Java). As classes devem ficar abaixo do pacote base, separadas por camada:

- `controller`: endpoints REST. A "view" do MVC é o JSON da resposta.
- `service`: regras de negócio. O controller não acessa o repository diretamente.
- `repository`: interfaces Spring Data JPA.
- `model`: entidades JPA.
- `dto`: records de entrada e saída. Entidades nunca vão no JSON.
- `exception`: exceções de negócio e o `ApiExceptionHandler`, que responde os erros com `ProblemDetail`.
- `config`: segurança, JWT e inicialização.

A API é stateless, autenticada por JWT em `Authorization: Bearer`. São públicos o cadastro e o login (`/api/auth/*`), a leitura de posts, comentários e tags (`GET /api/posts`, `/api/posts/{id}`, `/api/posts/{id}/comments` e `/api/tags`) e o compartilhamento (`POST /api/posts/{id}/shares`). As roles são `USUARIO` e `ADMIN`.

O código é escrito em inglês; as mensagens ao usuário, em português.

## Banco de dados

| Perfil | Banco | `ddl-auto` |
| --- | --- | --- |
| `dev` (padrão) | PostgreSQL do Compose (`127.0.0.1:${PORTA_POSTGRES_DOCKER}`) | `update` |
| `prod` | PostgreSQL | `update` |

O perfil é trocado pela variável de ambiente `SPRING_PROFILES_ACTIVE` (no `.env` ela não funciona ao rodar pelo Maven). Credenciais e segredos ficam só no `.env`, nunca em arquivo versionado. Uma chave nova no `.env` também entra no `.env.example`.

A busca de posts usa o full text search do PostgreSQL. O `schema.sql`, que roda depois do Hibernate e precisa ser idempotente, cria a coluna `posts.search_vector`, não mapeada na entidade.

O seed (`SeedInitializer`) grava dados de exemplo quando não há nenhum post. É sempre ligado no `dev`; no `prod`, só com `SEED_ATIVO=true`.

## Spring Boot 4

Os nomes mudaram em relação ao Boot 3: o starter web é `spring-boot-starter-webmvc`, e o Jackson é a versão 3 (pacote `tools.jackson`, exceto as anotações, que continuam em `com.fasterxml.jackson.annotation`).
