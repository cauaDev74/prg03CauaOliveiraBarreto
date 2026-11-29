# Atividade 18 — Versionando o banco com Flyway

Branch: `feature/atividade-18-migrations` → PR para `main`.

## O que foi feito

- **Flyway no `pom.xml`** (Task 01): `flyway-core` e `flyway-database-postgresql`, ambos 10.10.0. A aula usa `flyway-mysql`, mas este projeto roda em PostgreSQL (Supabase), então o módulo é o do Postgres.
- **Pasta `src/main/resources/db/migration`** com as três migrations (SQL escrito à mão, tipos e tamanhos decididos por mim, não pelo Hibernate):

  | Arquivo | O que faz |
  |---|---|
  | `V1__cria_tabela_usuarios.sql` | `CREATE TABLE usuarios` (id identity, nome, cpf, email, login, senha, `UNIQUE` em cpf e login) |
  | `V2__adiciona_coluna_telefone.sql` | `ALTER TABLE ... ADD COLUMN telefone VARCHAR(20)` (aceita `NULL`, não quebra quem já tem dados) |
  | `V3__adiciona_unique_email.sql` | `ADD CONSTRAINT uk_usuarios_email UNIQUE (email)` |

- **`FlywayUtil`** (`br.com.ifba.infrastructure.util`): chama `Flyway.configure()...load().migrate()`. Lê URL, usuário e senha do próprio `persistence.xml` (o que fica no `.gitignore`), então **nenhuma credencial entra no código**.
- **Chamada antes de qualquer tela**: `Prg03CauaOliveiraBarreto.main` chama `FlywayUtil.migrar()` e só depois abre o `LoginView` (antes era um `Hello World`). O `JPAUtil` também chama `FlywayUtil.migrar()` antes de criar a fábrica, para a ordem valer mesmo quando uma tela é executada direto; a segunda chamada não faz nada.
- **`Usuario`**: ganhou `telefone` (`@Column(length = 20)`) e `unique = true` no `email`, espelhando V2 e V3.
- **`hibernate.hbm2ddl.auto` = `validate`** (Task 04) no `persistence.xml` e no `persistence.xml.exemplo`. A partir daqui quem manda no schema é a migration; o Hibernate só confere.

## Divergência Entity × migration (Task 04)

Conferi a tabela criada pela V1–V3 contra a `Usuario` coluna a coluna (nome, tipo, tamanho e nulabilidade): **não encontrei divergência**. A V1 já nasce com os tamanhos da Entity (`nome` 100, `cpf` 14, `email` 100, `login` 50, `senha` 255).

> Se a aplicação não subir com `validate` na sua máquina, anote aqui qual coluna divergia e como foi resolvida.

## Task 05 — Provar que funciona do zero

O banco do projeto é um Postgres no Supabase, onde não dá para executar `DROP DATABASE` no banco `postgres`. O equivalente é apagar as tabelas do projeto (inclusive a de histórico) e rodar a aplicação:

```sql
DROP TABLE IF EXISTS usuarios CASCADE;
DROP TABLE IF EXISTS flyway_schema_history;
```

Depois rode `Prg03CauaOliveiraBarreto`. As três migrations devem aplicar em sequência. Confira com:

```sql
SELECT installed_rank, version, description, installed_by, installed_on, success
FROM flyway_schema_history ORDER BY installed_rank;
```

Esperado: três linhas (versões 1, 2 e 3), todas com `success = true`. Salve o print nesta pasta como `flyway_schema_history.png`.

> Se o banco já tem a tabela `usuarios` criada pelo `update` do Hibernate, a V1 falha com "relation already exists". Por isso o passo acima (apagar e recomeçar) é necessário uma vez.

## Task 06 — Manter a rede

Os testes existentes (`mvn test`) não dependem de banco: o `UsuarioRepositorio` é em memória. A única mudança nas classes testadas é o campo opcional `telefone` em `Usuario`, que não altera nenhum construtor nem o `equals`/`hashCode`.

> Anexe nesta pasta o print da suíte verde (`testes.png`).

## Entrega

- Arquivos da atividade: `Atividades/Atividade 18 - MIGRATIONS/`.
- `persistence.xml` com credenciais reais continua fora do repositório; as migrations **vão versionadas**, porque agora fazem parte do projeto.
