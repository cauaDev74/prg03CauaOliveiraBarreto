package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

/** Contrato das operações e regras do domínio de usuários. */
public interface UsuarioIService {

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

    /** Lista os usuários com telefone cadastrado cujo nome contém o trecho, ordenados por nome. */
    List<Usuario> listarContatos(String trecho);

    /** Verifica se o login e a senha informados são válidos. */
    boolean autenticar(String login, String senha);

    /** Busca o usuário pelo login (lança UsuarioNaoEncontradoException se não existir). */
    Usuario findByLogin(String login);
}
