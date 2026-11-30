# Checklist — Atividade 21: SOLID e Clean Code

- [x] **Task 01 — Encontre os cinco:** um exemplo de S, O, L, I e D, com arquivo e linha, no `SOLID.md`.
- [x] **Task 02 — Encontre as violações:** cinco violações documentadas (S, L, I, DRY, DRY), cada uma com princípio e motivo.
- [x] **Task 03 — Corrija duas:** corrigidas S (`CadastroView`) e L (`FakeUsuarioDao`). Explicação no `DESCRICAO_PR.md`.
- [x] **Task 04 — Limpe os nomes:** sete nomes renomeados (`.java` e `.form` atualizados juntos).
- [x] **Task 05 — Um comentário a menos:** um comentário reescrito e seis apagados.
- [x] **Task 06 — Mantenha a rede:** 71 testes verdes (69 anteriores + 2 novos de contrato do DAO).
- [x] **Pacotes:** tudo fora de `infrastructure` está em `br.com.ifba.prg03cauaoliveirabarreto`.

## Antes de abrir o PR
- [ ] Rodar `mvn test` na sua máquina e conferir que está verde (71 testes).
- [ ] Salvar o print como `testes.png` nesta pasta.
- [ ] Abrir o app e testar login, cadastro, edição e exclusão (a `CadastroView` foi refatorada e as telas `CadastroView`/`LoginView` tiveram componentes renomeados).
- [ ] Conferir que o `src/main/resources/META-INF/persistence.xml` local lista `br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario` (o arquivo não é versionado).
- [ ] Branch `feature/atividade-21-solid` → Pull Request para `main`.
