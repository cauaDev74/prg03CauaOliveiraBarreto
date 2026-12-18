-- V4__adiciona_perfil_endereco_admin.sql
-- Módulo 1: perfil de acesso (CLIENTE/ADMIN), endereço de entrega e um admin inicial.

ALTER TABLE usuarios
    ADD COLUMN perfil   VARCHAR(10) NOT NULL DEFAULT 'CLIENTE',
    ADD COLUMN endereco VARCHAR(255);

ALTER TABLE usuarios
    ADD CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('CLIENTE', 'ADMIN'));

-- Admin inicial: login "admin", senha "admin123" (guardada como hash BCrypt, nunca em texto puro).
-- Troque a senha depois do primeiro acesso.
INSERT INTO usuarios (nome, cpf, email, login, senha, perfil)
VALUES ('Administrador', '00000000000', 'admin@ecomerce.com', 'admin',
        '$2a$10$JN7HEw4QN9EEa87Su2H8m.K/brcdNBmhdLh2zT1apcsE6rJg0l22a', 'ADMIN');
