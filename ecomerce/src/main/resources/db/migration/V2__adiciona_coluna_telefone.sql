-- V2__adiciona_coluna_telefone.sql
-- Requisito novo: guardar o telefone do usuário.
-- Opcional (aceita NULL), para não quebrar quem já tem usuários cadastrados.

ALTER TABLE usuarios
    ADD COLUMN telefone VARCHAR(20);
