# Retrospectiva

## Atividade 16 — JPA e Hibernate

### A pergunta do DTO

Numa tela de listagem, `Usuario` **não deveria expor `senha`** (nunca precisa sair do back-end) nem `cpf` (dado sensível, só faz sentido em telas de detalhe/edição para quem tem permissão). O `id` também não precisa aparecer pro usuário — é detalhe interno de persistência. Na listagem bastam `nome`, `email` e `login`.
