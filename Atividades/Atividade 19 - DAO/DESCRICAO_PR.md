# Atividade 19 — Camada de acesso a dados (DAO)

Branch: `feature/atividade-19-dao` → PR para `main`.

> Esta branch parte da `feature/atividade-18-migrations` (usa o `FlywayUtil`, o `JPAUtil` com Flyway e o `validate`). Abra este PR depois do merge da Atividade 18.

## O problema

As três telas (`CadastroView`, `EdicaoUsuarioView`, `ListagemUsuarioView`) repetiam o mesmo bloco: abrir `EntityManager`, `begin`, operar, `commit`, `catch` com `rollback`, `finally` com `close`. Só mudava uma linha (`persist`, `merge` ou `remove`). Uma correção no tratamento de erro virava uma caçada por várias cópias, e nada disso era testável porque vivia dentro do listener do botão.

## O que foi feito

| Task | Entrega |
|---|---|
| 01 | `infrastructure.entity.PersistenceEntity` (`@MappedSuperclass`, só o `id` com `@Id @GeneratedValue` + getter/setter). `Usuario` herda dela e perdeu o próprio `id`. A superclasse também foi listada no `persistence.xml.exemplo`. |
| 02 | `infrastructure.dao.GenericIDao<Entity extends PersistenceEntity>` com `save`, `update`, `delete`, `findById` e `findAll`. |
| 03 | `infrastructure.dao.GenericDao`: recebe `Class<Entity> tipo` no construtor; toda escrita tem `try/catch/finally` (`rollback()` no `catch`, `close()` no `finally`) e lança `PersistenciaException` (nova, em `infrastructure.exception`). |
| 04 | `prg03cauaoliveirabarreto.dao.UsuarioIDao` (declara `findByLogin` e `findByNome`) e `UsuarioDao extends GenericDao<Usuario> implements UsuarioIDao`, com `super(Usuario.class)`. |
| 05 | As três telas não importam mais `EntityManager` nem `JPAUtil`; chamam só `usuarioDao.save/update/delete/findByNome`. O `try/catch` das telas agora trata `PersistenciaException` (erro de domínio) e mostra a mensagem. |
| 06 | `GenericDaoTest` e `UsuarioDaoTest` com `assertThrows` para cada operação que falha, conferindo também `rollback` e `close`. |

### Decisões

- **`update` e `delete` checam se o registro existe** antes de `merge`/`remove` (comportamento que as telas já tinham): sem isso o `merge` de um registro apagado por outra tela inseriria um novo. Quando não existe, lança `PersistenciaException("Registro não encontrado...")`.
- **`findByLogin` lança `UsuarioNaoEncontradoException`** quando não acha, igual à regra da Atividade 17 (nada de `null` silencioso).
- **`findByNome("")` devolve todos**, ordenados por nome; a tela de listagem usa o mesmo método para "campo vazio" e "campo preenchido".
- **Pacote do DAO específico:** o projeto organiza por camada (`entity`, `view`, `repository`...), não por domínio, então os DAOs ficam em `br.com.ifba.prg03cauaoliveirabarreto.dao`. Mover tudo para `usuario.entity/usuario.dao/usuario.view` seria uma refatoração grande e fora do escopo desta atividade.
- **Testes sem banco e sem biblioteca de mock:** `GenericDao` e `UsuarioDao` têm um segundo construtor que recebe de onde vêm os `EntityManager`s (`Supplier<EntityManager>`); o construtor normal continua usando o `JPAUtil`. Nos testes, um `EntityManager` falso (`java.lang.reflect.Proxy`) registra as chamadas e falha onde o teste mandar.
- Só `Usuario` é entidade JPA hoje (`Pedido`, `Produto` e `ItemPedido` ainda não são mapeadas), então só há `UsuarioDao`. Uma nova entidade nasce com o CRUD pronto: herdar de `PersistenceEntity` + criar `XIDao`/`XDao` com `super(X.class)`.

## Conferência da Task 05

Busca por `EntityManager`, `JPAUtil` e `jakarta.persistence` em `view/`: nenhuma ocorrência.

## Entrega

- Arquivos da atividade: `Atividades/Atividade 19 - DAO/`.
- Prints a anexar nesta pasta: suíte de testes passando (`testes.png`) e as telas de cadastro, listagem, edição e exclusão funcionando com o banco.
- `persistence.xml` com credenciais reais continua fora do repositório; só o `persistence.xml.exemplo` é versionado.
