# Atividade 17 — CRUD completo com tratamento de erros

Branch: `feature/atividade-17-crud-jpa` → PR para `main`.

## O que foi feito

- **JPAUtil** (`br.com.ifba.infrastructure.util`): cria o `EntityManagerFactory` uma única vez e entrega um `EntityManager` novo a cada chamada. Nenhuma tela cria a fábrica.
- **Telas ligadas ao banco**
  - `CadastroView`: grava com `persist`, dentro de transação.
  - `ListagemUsuarioView`: lista com JPQL; busca por nome com `where`; remove com `find` + `remove`.
  - `EdicaoUsuarioView`: atualiza com `merge`, dentro de transação.
- **Exceção do domínio**: `UsuarioNaoEncontradoException` (estende `RuntimeException`, mensagem montada no construtor).
- **Tratamento**: `try/catch/finally` em toda operação com o banco — `rollback()` no `catch` quando a transação está aberta, `close()` no `finally`, mensagem ao usuário com `JOptionPane`.
- **Testes JUnit** (`UsuarioRepositorioTest`): `assertThrows` quando o login não existe e `assertDoesNotThrow` no caminho normal.

## Justificativa da Task 04 (retorno `null` → `throw`)

**Método:** `UsuarioRepositorio.buscarPorLogin(String login)` (e `buscarPorLoginVarrendoLista`).

**Antes:** devolvia `null` quando o login não existia.

**O que acontecia se ninguém verificasse o retorno:** o código compilava e rodava normalmente, e o `null` seguia adiante pelo sistema. O erro só aparecia quando alguém chamasse algum método em cima dele (por exemplo `usuario.getNome()`), como um `NullPointerException` longe de onde o problema foi descoberto, sem dizer qual login faltou. Pior: se o resultado nem fosse usado, nada avisava que a busca falhou.

**Agora:** o método lança `UsuarioNaoEncontradoException("Usuário não encontrado: <login>")` no lugar onde descobre o problema. Quem chama não consegue ignorar em silêncio: ou captura e decide o que fazer, ou o programa para e o erro aparece.

Nas telas, a mesma exceção é lançada quando o `find` por id devolve `null` (edição e exclusão, caso o registro tenha sido apagado depois que a listagem foi carregada) e é capturada na própria tela, que mostra a mensagem em um `JOptionPane`.

## Entrega

- Arquivos da atividade: `Atividades/Atividade 17 - CRUD COM JPA/`.
- Prints a anexar nesta pasta: suíte de testes passando, tela de listagem com dados do banco, edição, exclusão e uma mensagem de erro.
- `persistence.xml` com credenciais reais continua fora do repositório (só o `persistence.xml.exemplo` é versionado).
