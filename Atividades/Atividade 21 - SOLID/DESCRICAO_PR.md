# PR — Atividade 21: SOLID e Clean Code

A auditoria completa (princípios encontrados, violações, nomes e comentários) está em [`SOLID.md`](../../docs/SOLID.md), na pasta `docs/` do repositório (cópia nesta pasta).

## Reorganização dos pacotes
Todo o domínio passou a viver em `br.com.ifba.prg03cauaoliveirabarreto` (view, controller, service, dao, entity, exception, interfaces). Só `br.com.ifba.infrastructure` fica de fora. Os pacotes duplicados `usuario`, `pedido` e `produto` foram removidos (as classes eram cópias das que já existiam no pacote do domínio). O `persistence.xml.exemplo` aponta para `br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario`.

## Correções de violações (Task 03)

| Violação | O que mudou | Princípio atendido |
|---|---|---|
| `CadastroView.btnCadastrarActionPerformed` fazia vários trabalhos num método só | Virou um roteiro: `formularioEstaConfirmado()`, `montarUsuario()`, `salvarComFeedback()`, com `lerSenha()`, `lerConfirmacaoSenha()` e `mostrarErro()` de apoio. Mesmas mensagens e mesma ordem. | **S** — Responsabilidade Única |
| `FakeUsuarioDao.update/delete` respondiam diferente do `GenericDao` para registro inexistente | O Fake lança a mesma `PersistenciaException` do DAO real. Dois testes novos travam o contrato. | **L** — Substituição de Liskov |

## Nomes e comentários (Tasks 04 e 05)
Sete renomeações (`jCheckBox1`, `lblResultado1/2`, `senhaForte`, `u`, helper de teste, variáveis locais da `CadastroView`) com os `.form` atualizados junto. Seis comentários que só descreviam o código foram apagados e um foi reescrito para explicar o porquê. Tabela completa no `SOLID.md`.

## Task 06 — rede de testes
71 testes: os 69 existentes (só renomeados) mais 2 novos. Print em `testes.png` nesta pasta.
