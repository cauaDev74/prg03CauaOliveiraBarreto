package br.com.ifba.prg03cauaoliveirabarreto.dao;

import br.com.ifba.infrastructure.dao.GenericIDao;
import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.exception.UsuarioNaoEncontradoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//Testa o que é próprio do UsuarioDao (o CRUD comum já é testado no GenericDaoTest).
//Sem banco: o EntityManager é montado na hora e devolve a lista que o teste mandar.
class UsuarioDaoTest {

    //Fecha-contador: confirma que o EntityManager foi fechado
    private final List<String> chamadas = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private UsuarioDao daoQueDevolve(List<Usuario> resultado, boolean falhar) {
        TypedQuery<Usuario> consulta = (TypedQuery<Usuario>) Proxy.newProxyInstance(
                TypedQuery.class.getClassLoader(), new Class<?>[]{TypedQuery.class},
                (proxy, metodo, args) -> {
                    switch (metodo.getName()) {
                        case "setParameter":
                            return proxy;
                        case "getResultList":
                            if (falhar) throw new RuntimeException("banco fora do ar");
                            return resultado;
                        default:
                            return null;
                    }
                });
        EntityManager em = (EntityManager) Proxy.newProxyInstance(
                EntityManager.class.getClassLoader(), new Class<?>[]{EntityManager.class},
                (proxy, metodo, args) -> {
                    chamadas.add(metodo.getName());
                    return metodo.getName().equals("createQuery") ? consulta : null;
                });
        return new UsuarioDao(() -> em);
    }

    private Usuario usuario(String nome, String login) {
        return new Usuario(nome, "111.111.111-11", login, login + "@email.com", "1234");
    }

    @Test
    void findByLogin_loginExistente_devolveOUsuario() {
        Usuario caua = usuario("Cauã", "caua");
        UsuarioDao dao = daoQueDevolve(List.of(caua), false);

        assertSame(caua, dao.findByLogin("caua"));
        assertTrue(chamadas.contains("close"));
    }

    @Test
    void findByLogin_loginInexistente_lancaUsuarioNaoEncontradoException() {
        UsuarioDao dao = daoQueDevolve(List.of(), false);

        UsuarioNaoEncontradoException excecao = assertThrows(UsuarioNaoEncontradoException.class,
                () -> dao.findByLogin("ninguem"));

        assertTrue(excecao.getMessage().contains("ninguem"));
        assertTrue(chamadas.contains("close"));
    }

    @Test
    void findByLogin_quandoOBancoFalha_lancaPersistenciaException() {
        UsuarioDao dao = daoQueDevolve(List.of(), true);

        assertThrows(PersistenciaException.class, () -> dao.findByLogin("caua"));
        assertTrue(chamadas.contains("close"));
    }

    @Test
    void findByNome_devolveOResultadoDaConsulta() {
        Usuario maria = usuario("Maria", "maria");
        UsuarioDao dao = daoQueDevolve(List.of(maria), false);

        assertEquals(List.of(maria), dao.findByNome("mar"));
        assertTrue(chamadas.contains("close"));
    }

    @Test
    void findByNome_quandoOBancoFalha_lancaPersistenciaException() {
        UsuarioDao dao = daoQueDevolve(List.of(), true);

        assertThrows(PersistenciaException.class, () -> dao.findByNome("mar"));
        assertTrue(chamadas.contains("close"));
    }

    //A tela depende do contrato, não da classe: o UsuarioDao cumpre o GenericIDao
    @Test
    void usuarioDao_cumpreOContratoGenerico() {
        assertTrue(GenericIDao.class.isAssignableFrom(UsuarioIDao.class));
        assertTrue(UsuarioIDao.class.isAssignableFrom(UsuarioDao.class));
    }
}
