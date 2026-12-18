package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

/** Contrato apresentado às telas. */
public interface UsuarioIController {

    /** Cadastra um novo usuário. */
    Usuario save(Usuario usuario);

    /** Atualiza os dados de um usuário existente. */
    Usuario update(Usuario usuario);

    /** Remove o usuário informado. */
    void delete(Usuario usuario);

    /** Busca um usuário pelo identificador (null se não existir). */
    Usuario findById(Long id);

    /** Retorna todos os usuários cadastrados. */
    List<Usuario> findAll();

    /** Busca usuários pelo termo informado no nome. */
    List<Usuario> findByNome(String termo);

    /** Verifica se o login e a senha informados são válidos. */
    boolean autenticar(String login, String senha);

    /** Busca o usuário pelo login (usado para abrir a sessão depois do login). */
    Usuario findByLogin(String login);
}
