# PR — Atividade 22: Spring no seu projeto

O projeto passa a subir pelo Spring Boot: o `Main` que montava DAO, Service e Controller à mão desaparece, e o contêiner do Spring lê os construtores, cria os objetos na ordem certa e entrega a tela pronta. O código das camadas não mudou; só mudou quem faz a montagem.

## Task 01 — Spring no projeto
- `pom.xml`: dependência `spring-boot-starter` 3.2.0 (o starter básico: contêiner e busca de componentes, sem servidor; a aplicação continua desktop). As dependências de JPA, Flyway e testes continuam.
- Classe de entrada nova, `br.com.ifba.Prg03CauaOliveiraBarretoApplication`, com `@SpringBootApplication`, `.headless(false)` (obrigatório em aplicação desktop) e `context.getBean(LoginView.class)`. Ela fica na raiz `br.com.ifba`, então a varredura de componentes cobre todos os pacotes. Mantive a chamada a `FlywayUtil.migrar()` antes de subir o contexto, para as migrations continuarem rodando antes de qualquer tela (comportamento da Atividade 18).
- `Prg03CauaOliveiraBarreto` (o antigo `Main`) foi removido. As quatro telas tinham um `main` de apoio do NetBeans que chamava o `Main` antigo; a chamada agora aponta para a nova classe (uma linha em cada).
- `maven.compiler.release` passou de 26 para 21 e o `exec.mainClass` aponta para a nova classe. O Spring Boot 3.2 (Spring 6.1) não consegue ler bytecode do Java 26 na busca de componentes, e o slide usa Java 21.

## Task 02 — Anotações

| Camada | Classe | Anotação |
|---|---|---|
| View | `LoginView`, `CadastroView`, `ListagemUsuarioView` | `@Component` |
| Controller | `UsuarioController` | `@Controller` |
| Service | `UsuarioService` | `@Service` |
| DAO | `UsuarioDao` | `@Repository` |

Uma anotação (mais o import) por classe, sem `@Autowired` e sem tocar em construtor ou método.
- `EdicaoUsuarioView` ficou **sem** anotação de propósito: o construtor dela recebe um `Usuario` (o registro escolhido na lista), que é um dado e não um bean. Anotada, o Spring tentaria injetar um `Usuario` e a aplicação não subiria. Ela continua sendo criada com `new` pela `ListagemUsuarioView`, como antes.
- `GenericDao` também não é anotada: é a base genérica (recebe o `Class` no construtor) e quem vira bean é o `UsuarioDao`.

## Task 03 — Lógica intacta
Nenhuma classe de teste foi alterada. Os testes de Service continuam usando o `FakeUsuarioDao`, sem subir o Spring. Prints de antes e depois em `testes-antes.png` e `testes-depois.png`.

## Task 04 — `application.properties`
- Novo `application.properties.exemplo` (o real fica no `.gitignore`, como o `persistence.xml`): `spring.datasource.url`, `username`, `password`, `driver-class-name`, `spring.jpa.hibernate.ddl-auto=validate`, `spring.jpa.show-sql` e `spring.jpa.properties.hibernate.format_sql`. São as mesmas chaves do slide, então o arquivo continua valendo quando o Spring Data entrar.
- `persistence.xml.exemplo` ficou só com o provider e a lista de entidades.
- Nova `ConfiguracaoBanco` lê o arquivo e traduz as chaves do Spring para as do Hibernate. `JPAUtil` passa essas propriedades ao criar o `EntityManagerFactory` e `FlywayUtil` usa a mesma conexão (antes ele lia o XML na mão, código que saiu). Se o arquivo não existir, a mensagem de erro diz para copiar o `.exemplo`.
- Como o slide diz "hoje mantemos o nosso DAO", usei o starter básico: o Spring ainda não cria o `EntityManager`; o `JPAUtil` continua entregando-o, agora com a configuração vinda do `application.properties`.
- `README.md` e `.gitignore` atualizados.

## Como testar
1. Copie `application.properties.exemplo` para `src/main/resources/application.properties` e preencha a conexão.
2. `mvn test` (71 testes).
3. Rode `Prg03CauaOliveiraBarretoApplication`: a tela de login abre sem nenhum `new` de DAO, Service ou Controller.
