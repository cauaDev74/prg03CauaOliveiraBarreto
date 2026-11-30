package br.com.ifba.prg03cauaoliveirabarreto.dao;

import br.com.ifba.infrastructure.dao.GenericDao;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.exception.UsuarioNaoEncontradoException;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.stereotype.Repository;

//save, update, delete, findById e findAll vêm do GenericDao.
//A única coisa que este DAO diz é qual entidade manipula e o que é próprio dela.
@Repository
public class UsuarioDao extends GenericDao<Usuario> implements UsuarioIDao {

    public UsuarioDao() {
        super(Usuario.class);
    }

    //Permite entregar outra fonte de EntityManager (usado nos testes, sem banco)
    public UsuarioDao(Supplier<EntityManager> fabrica) {
        super(Usuario.class, fabrica);
    }

    @Override
    public Usuario findByLogin(String login) {
        EntityManager em = novoEntityManager();
        try {
            List<Usuario> encontrados = em.createQuery(
                    "select u from Usuario u where u.login = :login", Usuario.class)
                    .setParameter("login", login)
                    .getResultList();

            if (encontrados.isEmpty()) {
                throw new UsuarioNaoEncontradoException(login);
            }
            return encontrados.get(0);
        } catch (UsuarioNaoEncontradoException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível consultar o usuário.", e);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Usuario> findByNome(String termo) {
        EntityManager em = novoEntityManager();
        try {
            return em.createQuery(
                    "select u from Usuario u where lower(u.nome) like :termo order by u.nome", Usuario.class)
                    .setParameter("termo", "%" + termo.trim().toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            throw new PersistenciaException("Não foi possível consultar os usuários.", e);
        } finally {
            em.close();
        }
    }
}
