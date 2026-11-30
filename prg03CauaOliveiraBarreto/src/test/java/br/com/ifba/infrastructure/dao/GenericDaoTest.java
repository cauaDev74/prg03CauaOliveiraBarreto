package br.com.ifba.infrastructure.dao;

import br.com.ifba.infrastructure.exception.PersistenciaException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//Testa o GenericDao sem banco: o EntityManager é o falso, que registra as chamadas
//e falha quando mandamos.
class GenericDaoTest {

    private Usuario novoUsuario() {
        Usuario usuario = new Usuario("Cauã", "111.111.111-11", "caua", "caua@email.com", "1234");
        usuario.setId(1L);
        return usuario;
    }

    private GenericDao<Usuario> daoCom(EntityManagerFalso falso) {
        return new GenericDao<>(Usuario.class, () -> falso.em);
    }

    //---------- save ----------

    @Test
    void save_caminhoNormal_naoLancaECommita() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();

        assertDoesNotThrow(() -> daoCom(falso).save(usuario));

        assertTrue(falso.chamou("persist"));
        assertTrue(falso.chamou("tx.commit"));
        assertFalse(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void save_quandoOPersistFalha_lancaPersistenciaException_comRollbackEClose() {
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.falharEm = "persist";

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> daoCom(falso).save(novoUsuario()));

        assertTrue(excecao.getMessage().contains("salvar"));
        assertNotNull(excecao.getCause(), "a causa original precisa ir junto");
        assertTrue(falso.chamou("tx.rollback"));
        assertFalse(falso.chamou("tx.commit"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void save_quandoOCommitFalha_lancaPersistenciaException_comRollbackEClose() {
        //Ex.: CPF duplicado: o erro só aparece no commit, com a transação ainda ativa
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.falharNoCommit = true;

        assertThrows(PersistenciaException.class, () -> daoCom(falso).save(novoUsuario()));

        assertTrue(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    //---------- update ----------

    @Test
    void update_caminhoNormal_naoLancaECommita() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDoFind = usuario;

        Usuario atualizado = assertDoesNotThrow(() -> daoCom(falso).update(usuario));

        assertSame(usuario, atualizado);
        assertTrue(falso.chamou("merge"));
        assertTrue(falso.chamou("tx.commit"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void update_registroInexistente_lancaPersistenciaException_semFazerMerge() {
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.resultadoDoFind = null; //já foi removido por outra tela

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> daoCom(falso).update(novoUsuario()));

        assertTrue(excecao.getMessage().contains("não encontrado"));
        assertFalse(falso.chamou("merge"), "sem a checagem, o merge inseriria um registro novo");
        assertTrue(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void update_quandoOMergeFalha_lancaPersistenciaException_comRollbackEClose() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDoFind = usuario;
        falso.falharEm = "merge";

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> daoCom(falso).update(usuario));

        assertTrue(excecao.getMessage().contains("atualizar"));
        assertTrue(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    //---------- delete ----------

    @Test
    void delete_caminhoNormal_removeECommita() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDoFind = usuario;

        assertDoesNotThrow(() -> daoCom(falso).delete(usuario));

        assertTrue(falso.chamou("remove"));
        assertTrue(falso.chamou("tx.commit"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void delete_registroInexistente_lancaPersistenciaException_semRemover() {
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.resultadoDoFind = null;

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> daoCom(falso).delete(novoUsuario()));

        assertTrue(excecao.getMessage().contains("não encontrado"));
        assertFalse(falso.chamou("remove"));
        assertTrue(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void delete_quandoORemoveFalha_lancaPersistenciaException_comRollbackEClose() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDoFind = usuario;
        falso.falharEm = "remove";

        PersistenciaException excecao = assertThrows(PersistenciaException.class,
                () -> daoCom(falso).delete(usuario));

        assertTrue(excecao.getMessage().contains("remover"));
        assertTrue(falso.chamou("tx.rollback"));
        assertTrue(falso.chamou("close"));
    }

    //---------- leituras ----------

    @Test
    void findById_devolveOQueOEntityManagerAchou_eFecha() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDoFind = usuario;

        assertSame(usuario, daoCom(falso).findById(1L));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void findById_quandoOFindFalha_lancaPersistenciaException_eFecha() {
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.falharEm = "find";

        assertThrows(PersistenciaException.class, () -> daoCom(falso).findById(1L));
        assertTrue(falso.chamou("close"));
    }

    @Test
    void findAll_devolveOResultadoDaConsulta() {
        EntityManagerFalso falso = new EntityManagerFalso();
        Usuario usuario = novoUsuario();
        falso.resultadoDaConsulta = List.of(usuario);

        assertEquals(List.of(usuario), daoCom(falso).findAll());
        assertTrue(falso.chamou("close"));
    }

    @Test
    void findAll_quandoAConsultaFalha_lancaPersistenciaException_eFecha() {
        EntityManagerFalso falso = new EntityManagerFalso();
        falso.falharEm = "createQuery";

        assertThrows(PersistenciaException.class, () -> daoCom(falso).findAll());
        assertTrue(falso.chamou("close"));
    }
}
