-- V3__adiciona_unique_email.sql
-- Restrição nova: dois usuários não podem ter o mesmo e-mail.

ALTER TABLE usuarios
    ADD CONSTRAINT uk_usuarios_email UNIQUE (email);
