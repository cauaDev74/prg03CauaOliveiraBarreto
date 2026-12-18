package br.com.ifba.prg03cauaoliveirabarreto.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Testes das consultas novas da Atividade 23 (Tasks 04 e 05), sem banco. */
class UsuarioServiceConsultasTest {

    /** Fake que falha se alguém buscar o usuário inteiro pelo login. */
    private static class DaoQueProibeFindByLogin extends FakeUsuarioDao {
        @Override
        public Usuario findByLogin(String login) {
            throw new AssertionError("A validação do login deveria usar exists, não findByLogin");
        }
    }

    private FakeUsuarioDao dao;
    private UsuarioService service;

    @BeforeEach
    void setup() {
        dao = new DaoQueProibeFindByLogin();
        service = new UsuarioService(dao);
    }

    /** Monta um usuário válido com login, CPF e e-mail próprios. */
    private Usuario usuario(String nome, String login, String cpf, String telefone) {
        Usuario u = new Usuario(nome, cpf, login, login + "@example.com", "forte456");
        u.setTelefone(telefone);
        return u;
    }

    // ---------- Task 04: login em uso, perguntando só se existe ----------

    @Test
    void cadastroComLoginLivreNaoBuscaOUsuarioInteiro() {
        //se o Service chamasse findByLogin, o dublê lançaria AssertionError
        assertDoesNotThrow(() -> service.save(usuario("Caua", "caua", "12345678901", null)));
    }

    @Test
    void cadastroComLoginEmUsoEhRecusado() {
        service.save(usuario("Caua", "caua", "12345678901", null));

        NegocioException erro = assertThrows(NegocioException.class,
                () -> service.save(usuario("Outro", "caua", "98765432100", null)));
        assertEquals("Este login já está cadastrado.", erro.getMessage());
    }

    @Test
    void edicaoPodeManterOProprioLogin() {
        Usuario salvo = service.save(usuario("Caua", "caua", "12345678901", null));
        salvo.setNome("Caua Barreto");

        assertDoesNotThrow(() -> service.update(salvo));
    }

    @Test
    void edicaoNaoPodeUsarLoginDeOutroUsuario() {
        service.save(usuario("Caua", "caua", "12345678901", null));
        Usuario maria = service.save(usuario("Maria", "maria", "98765432100", null));

        maria.setLogin("caua");

        assertThrows(NegocioException.class, () -> service.update(maria));
    }

    // ---------- Task 05: lista de contatos (@Query) ----------

    @Test
    void contatosTrazSoQuemTemTelefoneOrdenadoPorNome() {
        service.save(usuario("Zeca Souza", "zeca", "11111111111", "75999990000"));
        service.save(usuario("Ana Souza", "ana", "22222222222", "75988880000"));
        service.save(usuario("Bruno Souza", "bruno", "33333333333", null));   // sem telefone
        service.save(usuario("Carla Lima", "carla", "44444444444", "75977770000")); // outro nome

        List<Usuario> contatos = service.listarContatos("souza");

        //Bruno fica de fora (sem telefone), Carla também (nome não bate), e vem em ordem
        assertEquals(List.of("Ana Souza", "Zeca Souza"),
                contatos.stream().map(Usuario::getNome).toList());
    }

    @Test
    void contatosComTrechoNuloTrazTodosQueTemTelefone() {
        service.save(usuario("Caua", "caua", "12345678901", "75999990000"));
        service.save(usuario("Maria", "maria", "98765432100", null));

        List<Usuario> contatos = service.listarContatos(null);

        assertEquals(1, contatos.size());
        assertTrue(contatos.get(0).getTelefone() != null);
    }
}
