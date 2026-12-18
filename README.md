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

O projeto oficial é o `ecomerce/` (interface **Swing**); o `prg03CauaOliveiraBarreto/` está congelado.
Fluxo do `ecomerce`: login → Home (menu por perfil) → catálogo → carrinho → checkout → pedidos
(cliente acompanha o status; admin gerencia produtos, estoque e pedidos).

```
ecomerce/src/main/java/br/com/ifba/
├── Prg03CauaOliveiraBarretoApplication.java  # classe de entrada (@SpringBootApplication): o Spring monta a pilha
├── prg03cauaoliveirabarreto/     # o domínio: uma camada por pacote, classe e interface juntas
│   ├── view/                     # Telas Swing: Login, Cadastro, Home (troca o painel central), catálogo, carrinho, checkout, pedidos, gestão de produtos/estoque/pedidos
│   ├── controller/               # Usuario, Produto e Pedido (@Controller; só repassa ao Service)
│   ├── service/                  # Usuario, Produto e Pedido (@Service; regras de negócio), CarrinhoCompras, SessaoUsuario, ValidarUsuario, ControleAcesso
│   ├── dao/                      # UsuarioIDao: o contrato pequeno que o Service usa
│   ├── repository/               # Usuario, Produto e Pedido (Spring Data JPA: o Spring gera a implementação)
│   ├── entity/                   # Usuario, Cliente, Admin, Pedido, ItemPedido, StatusPedido, Produto
│   ├── exception/                # UsuarioNaoEncontradoException
│   └── interfaces/               # Contratos (ex.: Autenticavel)
└── infrastructure/               # o que serve a todos os domínios
    ├── entity/PersistenceEntity.java   # @MappedSuperclass com o id (toda entidade herda)
    └── exception/                      # PersistenciaException (banco) e NegocioException (regra de negócio)

ecomerce/src/main/resources/
├── db/migration/    # Migrations do Flyway: V1-V3 usuários, V4 perfil/endereço/admin, V5 produtos, V6 pedidos e itens
├── images/          # Imagens das telas (carregadas via getResource("/images/..."))
└── application.properties  # conexão com o banco e opções do Hibernate (não versionado)

ecomerce/src/test/java/...    # Testes JUnit, espelhando o pacote de cada classe testada
                              # (estoque e status de pedido, total do pedido, carrinho, hash de senha)
```

## Configuração do banco de dados

O projeto usa **Spring Data JPA** (JPA/Hibernate) com **PostgreSQL**. As credenciais **não são
versionadas**:

1. Copie `application.properties.exemplo` para `src/main/resources/application.properties`
2. Preencha `spring.datasource.url`, `spring.datasource.username` e `spring.datasource.password` da sua conexão
3. O `application.properties` real já está no `.gitignore` — só o `.exemplo` vai pro repositório
4. O schema é criado pelas **migrations** (`db/migration`), aplicadas pelo Flyway (o Spring Boot roda sozinho) ao iniciar a aplicação; o Hibernate só valida (`spring.jpa.hibernate.ddl-auto=validate`). Nunca edite uma migration já aplicada: corrija com uma nova.

## Convenção de entrega

1. Branch `feature/atividade-XX-nome-da-atividade` a partir da `main`
2. Implementação + testes
3. Print da suíte completa passando, salvo em `Atividade XX - NOME/`
4. Pull Request para `main`, com descrição do que foi feito e por quê
5. Revisão do diff → merge → delete da branch

## Notas de design

**Por que `Usuario` tem dois construtores?** Um vazio (construção incremental
via setters — útil em cadastros feitos em etapas, ou em testes que montam o
objeto aos poucos) e um com os 5 campos obrigatórios (quando os dados já
chegam prontos de uma vez — como `Cliente`/`Admin` montando o `Usuario`
herdado num único passo, via `super(...)`). Sobrecarga sem motivo é só código
duplicado — essa aqui resolve dois cenários reais e distintos.
