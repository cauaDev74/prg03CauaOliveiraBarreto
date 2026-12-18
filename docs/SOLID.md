# SOLID — auditoria do meu código (Atividade 21)

Caminhos abreviados (tudo em `prg03CauaOliveiraBarreto/src/...`):

- `main` = `main/java/br/com/ifba/prg03cauaoliveirabarreto`
- `infra` = `main/java/br/com/ifba/infrastructure`
- `test` = `test/java/br/com/ifba/prg03cauaoliveirabarreto`

Linhas conferidas no estado **final** da branch `feature/atividade-21-solid`. Para as violações corrigidas, as linhas "antes" são do commit `5a7949f` (`git show 5a7949f:<arquivo>`).

> Mudança de estrutura feita junto com esta atividade: todo o domínio (view, controller, service, dao, entity, exception, interfaces) vive em `br.com.ifba.prg03cauaoliveirabarreto`. Só `infrastructure` fica fora. Os pacotes duplicados `usuario`, `pedido` e `produto` foram removidos.

## Task 01 — Um exemplo de cada princípio

| Princípio | Onde | Por que é um bom exemplo |
|---|---|---|
| **S** — Responsabilidade Única | `main/controller/UsuarioController.java` (l. 9–58) | Só repassa a chamada ao Service. Muda quando o contrato com as telas muda e por nenhum outro motivo: a regra mora no `UsuarioService` e o acesso ao banco no `UsuarioDao`. |
| **O** — Aberto/Fechado | `main/dao/UsuarioDao.java` (l. 13) sobre `infra/dao/GenericDao.java` (l. 13) | `UsuarioDao extends GenericDao<Usuario>` ganha `save/update/delete/findById/findAll` sem ninguém editar o `GenericDao`. Um DAO novo nasce estendendo, não editando. |
| **L** — Substituição de Liskov | `main/entity/Admin.java` (l. 4 e l. 26) | Todo `Admin` é um `Usuario`. A sobrescrita de `isAdministrador()` troca só o valor retornado e não quebra quem usa o tipo geral (`ControleAcesso.temAcessoAdministrativo`, `main/service/ControleAcesso.java` l. 10, nunca pergunta qual é a classe concreta). |
| **I** — Segregação de Interfaces | `main/dao/UsuarioIDao.java` (l. 8 e l. 12) sobre `infra/dao/GenericIDao.java` (l. 8) | `findByLogin` só existe no contrato de `Usuario`. Uma entidade sem login não é obrigada a implementá-lo. |
| **D** — Inversão de Dependência | `main/service/UsuarioService.java` (l. 12 e l. 15) e `main/Prg03CauaOliveiraBarreto.java` (l. 21–23) | O Service guarda um `UsuarioIDao` (abstração) e o recebe pelo construtor. Quem escolhe a implementação é o `main`: `UsuarioDao` em produção, `FakeUsuarioDao` nos testes. |

## Task 02 — Violações encontradas

| # | Princípio | Onde (antes) | O que estava errado | Situação |
|---|---|---|---|---|
| 1 | **S** — Responsabilidade Única | `main/view/CadastroView.java` l. 191–222 (`btnCadastrarActionPerformed`). Mesmo padrão em `main/view/EdicaoUsuarioView.java` l. 116 (`btnSalvarActionPerformed`) e `main/view/ListagemUsuarioView.java` l. 166 (`tabelaUsuariosMouseClicked`) | Um método só lia os campos, conferia termos e senhas, montava a entidade, chamava o controller, mostrava mensagens e fechava a janela. Qualquer mudança de mensagem, de campo ou de fluxo obrigava a abrir o mesmo bloco. | **Corrigida** na `CadastroView` |
| 2 | **L** — Substituição de Liskov | `test/service/FakeUsuarioDao.java` l. 25–42 (`update` e `delete`) contra `infra/dao/GenericDao.java` l. 66–68 e l. 96–99 | O `GenericDao` lança `PersistenciaException` ao atualizar ou excluir um registro inexistente. O Fake lançava outra exceção no `update` (`UsuarioNaoEncontradoException`) e **ignorava em silêncio** no `delete`. Trocar o DAO real pelo dublê mudava o comportamento do Service, e um teste podia passar por um caminho que não existe em produção. | **Corrigida** |
| 3 | **I** — Segregação de Interfaces | `main/view/LoginView.java` l. 18 e l. 25 | O `LoginView` só precisa de `autenticar`, mas depende do `UsuarioIController` inteiro (inclusive `delete`). Ele guarda o controller completo porque o repassa à `ListagemUsuarioView` (l. 164) e à `CadastroView` (l. 186). | **Não corrigida**: separar o contrato exigiria uma fábrica de telas ou um controller de login à parte. Hoje essa complexidade custa mais que a dor (ver aula, "Princípio não é lei"). |
| 4 | **DRY** (Clean Code) | `main/service/UsuarioService.java` l. 24–27 (`save`) e l. 36–39 (`update`) | As mesmas quatro linhas de `trim()` copiadas nos dois métodos: "como normalizar um usuário" tem duas casas. | **Não corrigida** (fora das duas escolhidas) |
| 5 | **DRY** | `main/service/ValidarUsuario.java` l. 9 (`camposPreenchidos`) contra `main/service/UsuarioService.java` (`vazio` e a checagem de campos obrigatórios) | A regra "campo obrigatório" existe em dois lugares. A versão do `ValidarUsuario` não é chamada por nenhuma classe de produção, só pelos testes. | **Não corrigida**: remover exigiria mexer na suíte de testes; fica para uma limpeza própria. |

## Task 03 — As duas correções (detalhes no PR)

- **#1 (S)** — `CadastroView.btnCadastrarActionPerformed` virou um roteiro (`CadastroView.java` l. 191–198): `formularioEstaConfirmado()` → `montarUsuario()` → `salvarComFeedback(usuario)`. Os detalhes ficaram em métodos pequenos: `lerSenha()`, `lerConfirmacaoSenha()` e `mostrarErro(mensagem)` (l. 202–247). O comportamento é o mesmo: mesma ordem de verificações, mesmas mensagens, mesmo `dispose()` só quando salva.
- **#2 (L)** — `FakeUsuarioDao.update` e `delete` agora lançam a mesma `PersistenciaException` que o `GenericDao` para registro inexistente (`FakeUsuarioDao.java` l. 26–52). Dois testes novos travam esse contrato em `UsuarioServiceTest`: `atualizarUsuarioInexistenteFalhaComoNoDaoReal` (l. 157) e `excluirUsuarioInexistenteFalhaComoNoDaoReal` (l. 165). Conferi que eles **falham** com o Fake antigo.

## Task 04 — Nomes renomeados

Os arquivos `.form` foram alterados junto com os `.java`, para o editor visual não perder a ligação.

| Antes | Depois | Onde |
|---|---|---|
| `jCheckBox1` (e `jCheckBox1ActionPerformed`) | `chkAceitoTermos` | `CadastroView.java` e `.form` |
| `lblResultado1` | `lblLoginDigitado` | `LoginView.java` e `.form` |
| `lblResultado2` | `lblStatusAcesso` | `LoginView.java` e `.form` |
| `ValidarUsuario.senhaForte` (o nome mentia: só confere o tamanho) | `senhaTemTamanhoMinimo` | `ValidarUsuario`, `UsuarioService` e `ValidarUsuarioTest` (6 nomes de teste) |
| `u` (parâmetro) | `usuario` | `UsuarioController` (`save`, `update`, `delete`) e `UsuarioService.validarDados` |
| `usuario(String)` (helper de teste, igual ao nome da variável local) | `usuarioValidoComSenha(String)` | `UsuarioServiceTest` (19 usos) |
| `name`, `senhaConfirmar` (variáveis locais) | `lerSenha()` / `lerConfirmacaoSenha()` (as variáveis deixaram de existir) | `CadastroView` |

## Task 05 — Comentários

- `ValidarUsuario.cpfValido` (l. 18–19): `//Método para validar o cpf` só repetia o nome. Reescrito para explicar o **porquê**: só o formato (11 dígitos) é conferido, sem dígitos verificadores.
- Apagados por só traduzirem o código ou por mentirem: `//Método para analisar a força da senha` (o nome novo `senhaTemTamanhoMinimo` já diz o que faz), `//Método para comparar as senhas`, `//Método para procurar palavras proibidas`, `//Método para verificar o preechimento dos campos` (`ValidarUsuario`), e `//Coleta os dados do input` e `//Mostra o resultado` (`LoginView`). A `CadastroView` perdeu `//Coleta de dados` ao extrair `montarUsuario()`.

## Task 06 — Rede de testes

71 testes, 0 falhas (69 anteriores + 2 novos de contrato do DAO). Nenhum teste existente mudou de comportamento: só foram renomeados (`senhaForte_...` e o helper).
