# PRG03 — Programação Orientada a Objetos

Repositório da disciplina de **Programação Orientada a Objetos** (ADS — IFBA),
reunindo os conceitos vistos em aula aplicados a um projeto único: o back-end
de um **e-commerce de autopeças**, construído em **Java** com **Spring Boot**.

Cada atividade da disciplina é entregue numa branch própria, com PR revisado
e testes JUnit cobrindo o que foi implementado — então o histórico de commits
e PRs deste repositório é, na prática, o histórico de aprendizado da matéria.

## Sobre o projeto

O domínio é o de uma loja de autopeças vendendo online: usuários se cadastram,
autenticam, montam pedidos com itens de um catálogo de produtos. É um projeto
real (pensado para um negócio da família), usado aqui como base prática pra
aplicar cada conceito de POO — classes e objetos, relacionamentos, herança,
polimorfismo — conforme a disciplina avança.

## Stack

- **Java** — linguagem principal
- **Spring Boot** — framework de back-end (em construção ao longo da matéria)
- **JUnit 5** — testes unitários
- **Maven** — build e dependências
- **Flyway** — versionamento do banco (migrations em SQL)
- **Git/GitHub** — uma branch `feature/atividade-XX-nome` por atividade, com PR para `main`

## Estrutura

```
src/main/java/br/com/ifba/
├── usuario/                      # domínio: uma camada por pacote, classe e interface juntas
│   ├── view/                     # Telas Swing (só conhecem o UsuarioIController)
│   ├── controller/               # UsuarioIController + UsuarioController (só repassa ao Service)
│   ├── service/                  # UsuarioIService + UsuarioService (regras de negócio), ValidarUsuario, ControleAcesso
│   ├── dao/                      # UsuarioIDao + UsuarioDao (acesso aos dados)
│   ├── entity/                   # Usuario, Cliente, Admin
│   ├── exception/                # UsuarioNaoEncontradoException
│   └── interfaces/               # Contratos (ex.: Autenticavel)
├── pedido/entity/                # Pedido, ItemPedido, StatusPedido
├── produto/entity/               # Produto
├── prg03cauaoliveirabarreto/     # Prg03CauaOliveiraBarreto (main): monta a pilha e injeta as dependências
└── infrastructure/               # o que serve a todos os domínios
    ├── entity/PersistenceEntity.java   # @MappedSuperclass com o id (toda entidade herda)
    ├── dao/GenericIDao.java            # Contrato do CRUD: save, update, delete, findById, findAll
    ├── dao/GenericDao.java             # Implementação única: EntityManager, transação, rollback e close
    ├── exception/                      # PersistenciaException (banco) e NegocioException (regra de negócio)
    └── util/
        ├── JPAUtil.java    # Cria o EntityManagerFactory uma única vez e entrega EntityManagers
        └── FlywayUtil.java # Aplica as migrations pendentes antes de a aplicação subir

src/main/resources/
├── db/migration/    # Migrations do Flyway (V1__..., V2__...): o histórico do banco
├── images/          # Imagens das telas (carregadas via getResource("/images/..."))
└── META-INF/        # persistence.xml (configuração do JPA/Hibernate)

src/test/java/...    # Testes JUnit, espelhando o pacote de cada classe testada
```

## Configuração do banco de dados

O projeto usa **JPA/Hibernate** com **PostgreSQL**. As credenciais **não são
versionadas**:

1. Copie `persistence.xml.exemplo` para `src/main/resources/META-INF/persistence.xml`
2. Preencha `url`, `user` e `password` da sua conexão
3. O `persistence.xml` real já está no `.gitignore` — só o `.exemplo` vai pro repositório
4. O schema é criado pelas **migrations** (`db/migration`), aplicadas pelo Flyway ao iniciar a aplicação; o Hibernate só valida (`hbm2ddl.auto=validate`). Nunca edite uma migration já aplicada: corrija com uma nova.

## Convenção de entrega

1. Branch `feature/atividade-XX-nome-da-atividade` a partir da `main`
2. Implementação + testes
3. Print da suíte completa passando, salvo em `ATIVIDADE XX - NOME/`
4. Pull Request para `main`, com descrição do que foi feito e por quê
5. Revisão do diff → merge → delete da branch

## Notas de design

**Por que `Usuario` tem dois construtores?** Um vazio (construção incremental
via setters — útil em cadastros feitos em etapas, ou em testes que montam o
objeto aos poucos) e um com os 5 campos obrigatórios (quando os dados já
chegam prontos de uma vez — como `Cliente`/`Admin` montando o `Usuario`
herdado num único passo, via `super(...)`). Sobrecarga sem motivo é só código
duplicado — essa aqui resolve dois cenários reais e distintos.
