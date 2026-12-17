# Atividade 24 — Lombok e Log no seu projeto

O código repetitivo (getters, setters, construtores, `equals`/`hashCode`) foi trocado
pelas anotações do **Lombok**, e o projeto passou a registrar mensagens com **SLF4J**
(`@Slf4j`) no lugar do console.

## Task 01 — Dependência e IDE

- `pom.xml`: `org.projectlombok:lombok` **1.18.36** com `<scope>provided</scope>`
  (só o compilador precisa dele; a versão é explícita porque o projeto não tem parent).
- Confirmação: o `Usuario` não tem mais nenhum getter escrito, e o Service, as telas
  e os testes compilam chamando `getLogin()`, `getSenha()` etc.
- Na IDE: habilitar *annotation processing* (IntelliJ: Settings → Build → Compiler →
  Annotation Processors; NetBeans já processa pelo Maven).

## Task 02 — Entidades enxutas

A única `@Entity` do projeto é o `Usuario` (o id fica na `PersistenceEntity`).

| Classe | O que mudou |
|---|---|
| `Usuario` | `@Getter @Setter` em cada atributo, `@NoArgsConstructor`, `@AllArgsConstructor`, `@ToString(exclude = "senha")`, `@EqualsAndHashCode(exclude = "senha")`. Sem `@Data`. |
| `PersistenceEntity` | o id com Lombok no lugar do getter/setter escrito à mão |

- O construtor de 5 parâmetros do `Usuario` (sem telefone) continua escrito à mão:
  `Admin`, `Cliente` e os testes usam ele.
- **Por que o id ficou com `@Setter` também:** a atividade pede só `@Getter`, mas o
  `FakeUsuarioDao` e o `UsuarioServiceTest` chamam `setId()`. Tirar o setter quebraria a
  suíte, e a Task 03 proíbe alterar os testes.
- **Por que sem `@Data`:** ele gera setter para tudo (inclusive o id) e `equals`/`hashCode`/
  `toString` com **todos** os campos — a senha entraria na comparação e apareceria em
  qualquer log que imprimisse o usuário.
- `Pedido`, `Produto`, `ItemPedido` não são `@Entity`, então não foram alterados.

### `git diff --stat`

```text
 .gitignore                                         |  3 +
 .../application.properties.exemplo                 | 15 +++-
 prg03CauaOliveiraBarreto/pom.xml                   |  8 ++
 .../infrastructure/entity/PersistenceEntity.java   | 16 ++--
 .../controller/UsuarioController.java              | 12 +--
 .../prg03cauaoliveirabarreto/entity/Usuario.java   | 98 +++++-----------------
 .../service/UsuarioService.java                    | 32 +++++--
 7 files changed, 86 insertions(+), 98 deletions(-)
```

**Linhas apagadas:** 98 no total. Só no `Usuario.java` foram **75 apagadas** para 23
escritas (contando os comentários novos).

## Task 03 — A suíte não muda

```text
[INFO] Tests run: 58, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Nenhum arquivo de `src/test/` aparece no `git diff --stat` acima.

Pontos de atenção:
- O `equals` antigo comparava só o `login`. Com `@EqualsAndHashCode(exclude = "senha")`
  ele passou a comparar nome, cpf, email, telefone e login. Nenhum teste compara dois
  objetos `Usuario` diferentes, por isso a suíte não percebeu.
- O `UsuarioControllerTest` espera `NullPointerException` em `new UsuarioController(null)`.
  O `@RequiredArgsConstructor` sozinho não confere null; o `@NonNull` (do Lombok) no
  atributo faz o construtor gerado lançar a exceção, como o `Objects.requireNonNull` fazia.

## Task 04 — `@RequiredArgsConstructor`

`UsuarioService` e `UsuarioController` perderam o construtor escrito à mão. Os atributos
injetados (`dao` e `service`) são `final` + `@NonNull`, e o Spring injeta pelo construtor
gerado. As telas (`LoginView` etc.) continuam com construtor próprio porque chamam o
`initComponents()` do NetBeans.

## Task 05 — Aposente o println

O projeto não tinha nenhum `System.out.println`. O `UsuarioService` recebeu `@Slf4j` e
mensagens nos quatro níveis, sempre com `{}`:

| Nível | Mensagem |
|---|---|
| `INFO` | `Salvando usuário: {}` / `Usuário cadastrado` |
| `DEBUG` | `senha forte: {}` (só true/false, nunca a senha) |
| `WARN` | `login inexistente: {}` |
| `ERROR` | `falha ao salvar o usuário {}` (com a exceção) |

`application.properties`:
- `spring.jpa.show-sql=false` — o SQL do Hibernate era o ruído do console;
- `logging.level.root=WARN` e `logging.level.org.hibernate=WARN` — bibliotecas só falam se for aviso ou erro;
- `logging.level.br.com.ifba=DEBUG` — as classes do projeto mostram tudo;
- `logging.file.name=logs/app.log` — as mensagens também vão para arquivo (a pasta `logs/` está no `.gitignore`).

> **E a senha — aparece em algum lugar do log?** Não. Nenhuma mensagem usa `getSenha()`,
> e o `toString()` gerado exclui a senha.

## Prints

- Tela abrindo: `tela-abrindo.png`
- Barra verde: `testes.png`
- Console com as mensagens de log: `log.png`
