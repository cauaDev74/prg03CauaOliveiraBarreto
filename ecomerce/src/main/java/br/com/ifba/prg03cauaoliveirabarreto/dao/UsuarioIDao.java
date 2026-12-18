package br.com.ifba.prg03cauaoliveirabarreto.dao;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

//O contrato pequeno: só o que o Service precisa (I do SOLID).
//O Service depende desta interface e não sabe que o Spring Data existe.
//Em produção quem cumpre é o UsuarioRepository; nos testes, o FakeUsuarioDao.
public interface UsuarioIDao {

    Usuario save(Usuario usuario);      // grava um novo

    Usuario update(Usuario usuario);    // atualiza um existente

    void delete(Usuario usuario);       // remove

    Usuario findById(Long id);          // busca por id (null se não existir)

    List<Usuario> findAll();            // lista todos

    //Busca pelo login (identificador do usuário).
    //Não achou: lança UsuarioNaoEncontradoException, em vez de devolver null.
    Usuario findByLogin(String login);

    //Busca por parte do nome (sem diferenciar maiúsculas), ordenado por nome.
    //Termo vazio devolve todos.
    List<Usuario> findByNome(String termo);

    //Task 04: só diz se o login já existe, sem trazer o usuário do banco
    boolean existsByLogin(String login);

    //Task 04: o login existe em OUTRO usuário (id diferente)? Usado na edição
    boolean existsByLoginAndIdNot(String login, Long id);

    //Task 05: usuários com telefone cadastrado cujo nome contém o trecho, ordenados por nome
    //(a lista de contatos da loja, para avisar sobre pedidos e promoções)
    List<Usuario> buscarContatosComTelefone(String trecho);
}
