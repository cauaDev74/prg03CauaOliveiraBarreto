# Atividade 23 — Spring Data no seu projeto

A camada de persistência escrita à mão (DAO genérico, `EntityManager`, transações,
`try/catch/finally`) foi trocada pelo **Spring Data JPA**. O Service, as telas e as
regras de negócio continuam iguais: **DAO virou Repository, o desenho é o mesmo.**

## Task 01 — Dependência e configuração

- `pom.xml`: `spring-boot-starter-data-jpa` **3.2.0**. A versão é explícita porque o
  projeto não tem `spring-boot-starter-parent`; é a mesma do `spring-boot-starter`.
- O `hibernate-core 7.4` que estava declarado à mão saiu: o Spring 6.1 trabalha com o
  Hibernate 6, que o starter já traz (6.3.1).
- `application.properties`: `spring.jpa.hibernate.ddl-auto=validate` (já estava desde a
  Atividade 18). O Flyway cria e altera as tabelas; o Hibernate só confere.

## Task 02 — O que ficou sem dono

| Apagado | Por quê |
|---|---|
| `GenericDao`, `GenericIDao` | o CRUD agora vem do Spring Data |
| `UsuarioDao` | substituído pelo `UsuarioRepository` (interface, sem implementação) |
| `JPAUtil` | o `EntityManagerFactory` virou um bean criado pelo Spring |
| `ConfiguracaoBanco`, `FlywayUtil` | o Spring Boot lê o `application.properties` e roda o Flyway sozinho ao subir |
| `Prg03CauaOliveiraBarreto` (Main antigo) | ainda fazia `new UsuarioDao()` |
| `persistence.xml.exemplo` | a configuração está toda no `application.properties` |
| `GenericDaoTest`, `UsuarioDaoTest`, `EntityManagerFalso` | testavam as classes apagadas acima |

### `git diff --stat`

```text
git diff --stat HEAD~1 HEAD
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:
 .gitignore                                         |   4 +
 .vscode/settings.json                              |   4 +
 Atividades/ATIVIDADE 23 - SPRING DATA/README.md    | 102 +++++++++++
 Atividades/ATIVIDADE 23 - SPRING DATA/testes.png   | Bin 0 -> 53593 bytes
 README.md                                          |  23 +--
 prg03CauaOliveiraBarreto/.gitignore                |   3 -
 prg03CauaOliveiraBarreto/persistence.xml.exemplo   |  17 --
 prg03CauaOliveiraBarreto/pom.xml                   |  11 +-
 .../ifba/Prg03CauaOliveiraBarretoApplication.java  |   9 +-
 .../br/com/ifba/infrastructure/dao/GenericDao.java | 153 ----------------
 .../com/ifba/infrastructure/dao/GenericIDao.java   |  19 --
 .../infrastructure/util/ConfiguracaoBanco.java     |  99 -----------
 .../com/ifba/infrastructure/util/FlywayUtil.java   |  29 ----
 .../br/com/ifba/infrastructure/util/JPAUtil.java   |  32 ----
 .../Prg03CauaOliveiraBarreto.java                  |  27 ---
 .../prg03cauaoliveirabarreto/dao/UsuarioDao.java   |  62 -------
 .../prg03cauaoliveirabarreto/dao/UsuarioIDao.java  |  27 ++-
 .../repository/UsuarioRepository.java              | 122 +++++++++++++
 .../service/UsuarioIService.java                   |   3 +
 .../service/UsuarioService.java                    |  28 ++-
 .../infrastructure/dao/EntityManagerFalso.java     | 109 ------------
 .../ifba/infrastructure/dao/GenericDaoTest.java    | 193 ---------------------
 .../controller/UsuarioControllerTest.java          |   6 +
 .../dao/UsuarioDaoTest.java                        | 101 -----------
 .../service/FakeUsuarioDao.java                    |  24 +++
 .../service/UsuarioServiceConsultasTest.java       | 102 +++++++++++
:

```

**Total de linhas removidas:** 880 (última linha do `git diff --stat`, campo "deletions")

## Task 03 — A suíte não muda

Logo depois das Tasks 01 e 02 (antes das Tasks 04 e 05), a suíte rodou com
**52 testes, 0 falhas** sem nenhuma classe de teste alterada. Só saíram os três testes
das classes apagadas.

As Tasks 04 e 05 depois **acrescentaram** métodos ao `FakeUsuarioDao` e ao dublê do
`UsuarioControllerTest`, porque o contrato ganhou métodos novos, e criaram o
`UsuarioServiceConsultasTest`. Nenhum teste existente foi alterado. O print abaixo é da
suíte final (58 testes).

![Barra verde](testes.png)

### Uma diferença em relação ao slide

O slide faz `UsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioIDao`.
Neste projeto isso **não compila**: o `JpaRepository` tem
`Optional<Usuario> findById(Long)` e o `UsuarioIDao` tem `Usuario findById(Long)`, ou seja,
a mesma assinatura com retornos diferentes.

A solução foi estender `Repository<Usuario, Long>`, a interface-base do Spring Data, que
não tem nenhum método. O Spring Data continua gerando a implementação, e o repositório só
expõe o que o Service usa, que é a Segregação de Interfaces do slide. O `FakeUsuarioDao`
continuou com os mesmos métodos.

`update`, `delete` e `findByLogin` viraram métodos `default` curtos no repositório,
para manter o contrato antigo: erro quando o registro não existe e
`UsuarioNaoEncontradoException` quando o login não existe.

## Task 04 — Consulta derivada: `existsByLogin`

Antes, o `UsuarioService` buscava o usuário inteiro pelo login e tratava o "não achou"
para saber se o login estava livre. Agora pergunta só se existe:

```java
boolean existsByLogin(String login);                     // cadastro
boolean existsByLoginAndIdNot(String login, Long id);    // edição (pode manter o próprio login)
```

Testes: `UsuarioServiceConsultasTest`. O dublê usado ali **falha** se o Service chamar
`findByLogin`, o que prova que a regra usa o `exists`.

## Task 05 — Consulta com `@Query`

Lista de contatos da loja: usuários **com telefone** cujo nome contém um trecho,
**ordenados por nome**. O nome derivado seria
`findByTelefoneIsNotNullAndTelefoneNotAndNomeContainingIgnoreCaseOrderByNomeAsc`, então
a consulta foi escrita em JPQL:

```java
@Query("SELECT u FROM Usuario u "
        + "WHERE u.telefone IS NOT NULL AND u.telefone <> '' "
        + "AND LOWER(u.nome) LIKE LOWER(CONCAT('%', :trecho, '%')) "
        + "ORDER BY u.nome")
List<Usuario> buscarContatosComTelefone(@Param("trecho") String trecho);
```

Testes: `UsuarioServiceConsultasTest`. Eles verificam quem sem telefone fica de fora, o
filtro por nome e a ordenação. Os testes não usam banco. O JPQL é conferido pelo Spring
ao subir a aplicação: uma consulta errada impede a aplicação de iniciar.

Suíte final: **58 testes, 0 falhas**.

## Prints

- `tela.png`: a aplicação abrindo pela `Prg03CauaOliveiraBarretoApplication`
- `testes.png`: a barra verde da suíte
