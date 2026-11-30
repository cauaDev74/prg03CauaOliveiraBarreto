# PR — Atividade 20: Arquitetura em Camadas

## O que foi feito
- **Camadas completas** para o domínio `usuario`: `view → controller → service → dao`, cada uma conversando com a de baixo só pela interface (`UsuarioIController`, `UsuarioIService`, `UsuarioIDao`).
- **Pacotes:** as camadas ficam dentro do pacote do domínio, `br.com.ifba.prg03cauaoliveirabarreto.<camada>` (`view`, `controller`, `service`, `dao`, `entity`, `exception`, `interfaces`). Só `br.com.ifba.infrastructure` fica de fora, porque serve a todos os domínios. `Pedido`/`ItemPedido`/`StatusPedido` e `Produto` ficam em `prg03cauaoliveirabarreto.entity`.
- **Regras de negócio no Service**, sinalizadas com `NegocioException` (nova, em `infrastructure.exception`): campos obrigatórios, CPF, senha mínima, palavras proibidas e login único. As telas capturam `NegocioException`/`PersistenciaException` e só mostram a mensagem.
- **Injeção de dependência por construtor** em todas as camadas; o `main` monta a pilha (`UsuarioDao → UsuarioService → UsuarioController → LoginView`).
- **`findById`** adicionado ao Service e ao Controller, completando o vocabulário padrão (`save`, `update`, `delete`, `findById`, `findAll`).
- **Testes sem banco:** `FakeUsuarioDao` (lista em memória) + `UsuarioServiceTest` (regras do Service) + `UsuarioControllerTest` (o Controller só repassa).

## Task 06 — isolamento da view (busca na pasta `view`)
| Busca | Resultado |
|---|---|
| `EntityManager` | nenhuma ocorrência |
| `.dao.` (import de classes do pacote dao) | nenhuma ocorrência |
| `jakarta.persistence` | nenhuma ocorrência |

Também não há `new UsuarioDao()`, `new UsuarioService(...)` ou `new UsuarioController(...)` fora do `main`.

## Como validar
1. `mvn test` — todos os testes devem passar (print em `testes.png`).
2. Executar o `main`: login, cadastro, listagem, edição e exclusão funcionam como antes (prints `*ComController.png`).
