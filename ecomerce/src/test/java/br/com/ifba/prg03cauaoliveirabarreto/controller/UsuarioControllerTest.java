package br.com.ifba.prg03cauaoliveirabarreto.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.service.UsuarioIService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O Controller só repassa: não valida, não altera e deixa a exceção do Service subir. */
class UsuarioControllerTest {

    /** Service de mentira que registra o que recebeu. */
    private static class ServiceEspiao implements UsuarioIService {
        final List<String> chamadas = new ArrayList<>();
        boolean rejeitar;

        @Override
        public Usuario save(Usuario u) {
            chamadas.add("save");
            if (rejeitar) {
                throw new NegocioException("rejeitado");
            }
            return u;
        }

        @Override
        public Usuario update(Usuario u) {
            chamadas.add("update");
            return u;
        }

        @Override
        public void delete(Usuario u) {
            chamadas.add("delete");
        }

        @Override
        public Usuario findById(Long id) {
            chamadas.add("findById");
            return null;
        }

        @Override
        public List<Usuario> findAll() {
            chamadas.add("findAll");
            return List.of();
        }

        @Override
        public List<Usuario> findByNome(String termo) {
            chamadas.add("findByNome");
            return List.of();
        }

        //Task 05: o contrato do Service ganhou este método (o Controller não o usa)
        @Override
        public List<Usuario> listarContatos(String trecho) {
            return List.of();
        }

        @Override
        public boolean autenticar(String login, String senha) {
            chamadas.add("autenticar");
            return true;
        }

        //Módulo 1: o contrato ganhou findByLogin (a sessão usa depois do login)
        @Override
        public Usuario findByLogin(String login) {
            return null;
        }
    }

    @Test
    void deveEncaminharTodasAsOperacoesAoService() {
        ServiceEspiao service = new ServiceEspiao();
        UsuarioIController controller = new UsuarioController(service);
        Usuario u = new Usuario();

        assertSame(u, controller.save(u));
        controller.update(u);
        controller.delete(u);
        controller.findById(1L);
        controller.findAll();
        controller.findByNome("a");
        assertTrue(controller.autenticar("a", "b"));

        assertEquals(List.of("save", "update", "delete", "findById", "findAll", "findByNome", "autenticar"),
                service.chamadas);
    }

    @Test
    void naoDeveEngolirExcecaoDeNegocio() {
        ServiceEspiao service = new ServiceEspiao();
        service.rejeitar = true;
        UsuarioIController controller = new UsuarioController(service);

        assertThrows(NegocioException.class, () -> controller.save(new Usuario()));
    }

    @Test
    void naoDeveAceitarServiceNulo() {
        assertThrows(NullPointerException.class, () -> new UsuarioController(null));
    }
}
