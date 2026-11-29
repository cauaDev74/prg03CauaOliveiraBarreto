package br.com.ifba.prg03cauaoliveirabarreto.dao;

import br.com.ifba.infrastructure.dao.GenericIDao;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

//O CRUD comum vem do GenericIDao; aqui só entra o que é próprio de Usuario.
public interface UsuarioIDao extends GenericIDao<Usuario> {

    //Busca pelo login (identificador do usuário).
    //Não achou: lança UsuarioNaoEncontradoException, em vez de devolver null.
    Usuario findByLogin(String login);

    //Busca por parte do nome (sem diferenciar maiúsculas), ordenado por nome.
    //Termo vazio devolve todos.
    List<Usuario> findByNome(String termo);
}
