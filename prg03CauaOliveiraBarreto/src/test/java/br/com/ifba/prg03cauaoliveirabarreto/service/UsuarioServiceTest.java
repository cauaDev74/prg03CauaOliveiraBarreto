package br.com.ifba.prg03cauaoliveirabarreto.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;

class UsuarioServiceTest {
    private FakeUsuarioDao dao;
    private UsuarioService service;

    /** Cria um DAO em memória e o serviço usado nos testes. */
    @BeforeEach
    void setup() {
        dao = new FakeUsuarioDao();
        service = new UsuarioService(dao);
    }

    /** Cria um usuário de teste com os dados necessários. */
    private Usuario usuario(String senha) {
        Usuario usuario = new Usuario();
        usuario.setNome("Caua Barreto");
        usuario.setCpf("12345678901");
        usuario.setEmail("caua@example.com");
        usuario.setLogin("caua");
        usuario.setSenha(senha);
        return usuario;
    }

    /** Confirma que uma senha curta impede o cadastro. */
    @Test
    void naoDeveAceitarSenhaCurta() {
        assertThrows(IllegalArgumentException.class, () -> service.save(usuario("123")));
        assertTrue(dao.findAll().isEmpty());
    }

    /** Confirma que um CPF inválido impede o cadastro. */
    @Test
    void naoDeveAceitarCpfInvalido() {
        Usuario usuario = usuario("forte456");
        usuario.setCpf("123");

        assertThrows(IllegalArgumentException.class, () -> service.save(usuario));
    }

    /** Confirma o cadastro e a autenticação com credenciais corretas ou incorretas. */
    @Test
    void deveSalvarEAutenticarUsuario() {
        service.save(usuario("forte456"));
        assertTrue(service.autenticar("caua", "forte456"));
        assertFalse(service.autenticar("caua", "errada"));
    }

    /** Confirma que não é possível cadastrar dois usuários com o mesmo login. */
    @Test
    void naoDeveRepetirLogin() {
        service.save(usuario("forte456"));
        assertThrows(IllegalArgumentException.class, () -> service.save(usuario("outra456")));
    }

    /** Confirma a listagem, atualização e remoção de um usuário. */
    @Test
    void deveListarAtualizarEExcluir() {
        Usuario usuario = service.save(usuario("forte456"));
        usuario.setNome("Cauã atualizado");
        service.update(usuario);

        assertEquals(
                "Cauã atualizado",
                service.findByNome("atualizado").get(0).getNome()
        );

        service.delete(usuario);
        assertTrue(service.findAll().isEmpty());
    }
}
