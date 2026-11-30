# Checklist — Atividade 22: Spring no seu projeto

- [x] **Branch:** `feature/atividade-22-spring`, criada a partir da `main` já com a Atividade 21 mergeada.
- [x] **Task 01 — Adicione o Spring ao projeto:** `spring-boot-starter` 3.2.0 no `pom.xml` (starter básico, sem servidor) e a classe de entrada nova `Prg03CauaOliveiraBarretoApplication` (`@SpringBootApplication`, `.headless(false)`, `context.getBean(LoginView.class)`). O `Main` antigo foi apagado.
- [x] **Task 02 — Anote cada camada:** `@Component` em `LoginView`, `CadastroView` e `ListagemUsuarioView`; `@Controller` em `UsuarioController`; `@Service` em `UsuarioService`; `@Repository` em `UsuarioDao`. Nenhum `@Autowired`, nenhum construtor ou corpo de método alterado.
- [ ] **Task 03 — Prove que a lógica não mudou:** nenhuma classe de teste foi alterada (`git diff main -- src/test` vazio), mas a suíte precisa ser rodada na sua máquina (`mvn test`, 71 testes esperados).
- [x] **Task 04 — Configuração no `application.properties`:** a conexão e as opções do Hibernate saíram do `persistence.xml` e foram para o `application.properties` (`ConfiguracaoBanco` lê o arquivo; `FlywayUtil` e `JPAUtil` passaram a usá-lo).

## Antes de abrir o PR
- [ ] Copiar `prg03CauaOliveiraBarreto/application.properties.exemplo` para `src/main/resources/application.properties` e preencher `url`, `username` e `password` (os valores que estavam no seu `persistence.xml`; a url vai **sem** o `?user=...&password=...`). O arquivo está no `.gitignore`.
- [ ] Print da barra verde **antes** (rodar `mvn test` na `main`): `testes-antes.png`.
- [ ] Print da barra verde **depois** (`mvn test` na branch): `testes-depois.png`.
- [ ] Abrir o app pela `Prg03CauaOliveiraBarretoApplication` e conferir login, cadastro, edição e exclusão. Print da tela abrindo sem o Main: `tela-sem-main.png`.
- [ ] Se a IDE tinha uma configuração de execução apontando para o `Prg03CauaOliveiraBarreto`, trocar para `Prg03CauaOliveiraBarretoApplication`.
- [ ] Colocar os três prints nesta pasta (`Atividades/Atividade 22 - SPRING/`).
- [ ] Commit, push, Pull Request para `main`, revisão do diff, merge e delete da branch.
