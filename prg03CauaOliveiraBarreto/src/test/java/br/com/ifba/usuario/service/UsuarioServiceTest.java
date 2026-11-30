package br.com.ifba.usuario.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Testa as regras de negócio do Service usando um DAO em memória: nenhum teste toca o banco. */
class UsuarioServiceTest {
    private FakeUsuarioDao dao;
    private UsuarioIService service;

    /** Monta o Service entregando o dublê pelo construtor (injeção de dependência). */
    @BeforeEach
    void setup() {
        dao = new FakeUsuarioDao();
        service = new UsuarioService(dao);
    }

    /** Cria um usuário válido; cada teste altera só o que quer verificar. */
    private Usuario usuario(String senha) {
        Usuario usuario = new Usuario();
        usuario.setNome("Caua Barreto");
        usuario.setCpf("12345678901");
        usuario.setEmail("caua@example.com");
        usuario.setLogin("caua");
        usuario.setSenha(senha);
        return usuario;
    }

    // ---------- cadastro: campos obrigatórios ----------

    @Test
    void naoDeveAceitarLoginEmBranco() {
        Usuario u = usuario("forte456");
        u.setLogin("   ");

        assertThrows(NegocioException.class, () -> service.save(u));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void naoDeveAceitarNomeVazio() {
        Usuario u = usuario("forte456");
        u.setNome("");

        assertThrows(NegocioException.class, () -> service.save(u));
    }

    @Test
    void naoDeveAceitarEmailNulo() {
        Usuario u = usuario("forte456");
        u.setEmail(null);

        assertThrows(NegocioException.class, () -> service.save(u));
    }

    @Test
    void naoDeveAceitarUsuarioNulo() {
        assertThrows(NegocioException.class, () -> service.save(null));
    }

    // ---------- cadastro: regras de conteúdo ----------

    @Test
    void naoDeveAceitarSenhaCurta() {
        assertThrows(NegocioException.class, () -> service.save(usuario("123")));
        assertTrue(dao.findAll().isEmpty());
    }

    @Test
    void naoDeveAceitarSenhaComPalavraProibida() {
        assertThrows(NegocioException.class, () -> service.save(usuario("minhaadmin1")));
    }

    @Test
    void naoDeveAceitarNomeComPalavraProibida() {
        Usuario u = usuario("forte456");
        u.setNome("root da silva");

        assertThrows(NegocioException.class, () -> service.save(u));
    }

    @Test
    void naoDeveAceitarCpfInvalido() {
        Usuario u = usuario("forte456");
        u.setCpf("123");

        assertThrows(NegocioException.class, () -> service.save(u));
    }

    @Test
    void naoDeveRepetirLogin() {
        service.save(usuario("forte456"));

        NegocioException erro = assertThrows(NegocioException.class,
                () -> service.save(usuario("outra456")));
        assertEquals("Este login já está cadastrado.", erro.getMessage());
        assertEquals(1, dao.findAll().size());
    }

    @Test
    void deveRemoverEspacosDosCamposAoSalvar() {
        Usuario u = usuario("forte456");
        u.setLogin("  caua  ");

        Usuario salvo = service.save(u);

        assertEquals("caua", salvo.getLogin());
    }

    // ---------- atualização ----------

    @Test
    void devePermitirAtualizarMantendoOProprioLogin() {
        Usuario salvo = service.save(usuario("forte456"));
        salvo.setNome("Cauã atualizado");

        service.update(salvo);

        assertEquals("Cauã atualizado", service.findByNome("atualizado").get(0).getNome());
    }

    @Test
    void naoDeveAtualizarParaLoginDeOutroUsuario() {
        service.save(usuario("forte456"));

        Usuario outro = usuario("forte456");
        outro.setLogin("maria");
        outro.setCpf("98765432100");
        outro.setEmail("maria@example.com");
        Usuario salvo = service.save(outro);

        salvo.setLogin("caua");
        assertThrows(NegocioException.class, () -> service.update(salvo));
    }

    @Test
    void naoDeveAtualizarComCpfInvalido() {
        Usuario salvo = service.save(usuario("forte456"));
        salvo.setCpf("abc");

        assertThrows(NegocioException.class, () -> service.update(salvo));
    }

    // ---------- leitura, exclusão e autenticação ----------

    @Test
    void deveBuscarPorId() {
        Usuario salvo = service.save(usuario("forte456"));

        assertNotNull(service.findById(salvo.getId()));
        assertNull(service.findById(999L));
    }

    @Test
    void deveListarEExcluir() {
        Usuario salvo = service.save(usuario("forte456"));
        assertEquals(1, service.findAll().size());

        service.delete(salvo);

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void buscaPorNomeComTermoNuloDevolveTodos() {
        service.save(usuario("forte456"));

        assertEquals(1, service.findByNome(null).size());
    }

    @Test
    void deveSalvarEAutenticarUsuario() {
        service.save(usuario("forte456"));

        assertTrue(service.autenticar("caua", "forte456"));
        assertFalse(service.autenticar("caua", "errada"));
        assertFalse(service.autenticar("inexistente", "forte456"));
        assertFalse(service.autenticar("", ""));
        assertFalse(service.autenticar(null, null));
    }
}
