package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Admin;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Cliente;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Perfil;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ControleAcessoTest {
    private UsuarioIService service;

    //DAO em memória: os testes de senha e perfil não tocam o banco
    @BeforeEach
    void setup() {
        service = new UsuarioService(new FakeUsuarioDao());
    }

    //Usuário válido para cadastro
    private Usuario novo() {
        Usuario u = new Usuario();
        u.setNome("Caua Barreto");
        u.setCpf("12345678901");
        u.setEmail("caua@example.com");
        u.setLogin("caua");
        u.setSenha("forte456");
        return u;
    }

    @Test
    void cliente_naoTemAcessoAdministrativo() {
        //Tipo geral à esquerda: o método não sabe que é um Cliente
        Usuario pessoa = new Cliente("Cauã", "111.111.111-11", "caua@email.com", "caua", "1234", "Rua A, 123");

        assertFalse(ControleAcesso.temAcessoAdministrativo(pessoa));
    }

    @Test
    void admin_temAcessoAdministrativo() {
        //Mesmo método, mesmo tipo de parâmetro (Usuario) - resposta diferente
        Usuario pessoa = new Admin("Maria", "222.222.222-22", "maria@email.com", "maria", "senha123", 5);

        assertTrue(ControleAcesso.temAcessoAdministrativo(pessoa));
    }

    @Test
    void clienteEAdmin_devemGerarSaidasDiferentesParaOMesmoMetodo() {
        Usuario cliente = new Cliente("Cauã", "111.111.111-11", "caua@email.com", "caua", "1234", "Rua A, 123");
        Usuario admin = new Admin("Maria", "222.222.222-22", "maria@email.com", "maria", "senha123", 5);

        String saidaCliente = ControleAcesso.descreverAcesso(cliente);
        String saidaAdmin = ControleAcesso.descreverAcesso(admin);

        assertNotEquals(saidaCliente, saidaAdmin);
        assertEquals("Cauã - acesso administrativo: false", saidaCliente);
        assertEquals("Maria - acesso administrativo: true", saidaAdmin);
    }

    @Test
    void save_guardaSenhaEmHash_eLoginFuncionaComASenhaOriginal() {
        Usuario salvo = service.save(novo());

        assertNotEquals("forte456", salvo.getSenha());
        assertTrue(salvo.getSenha().startsWith("$2"));          // formato BCrypt
        assertTrue(service.autenticar("caua", "forte456"));
        assertFalse(service.autenticar("caua", "errada"));
        assertFalse(service.autenticar("caua", salvo.getSenha())); // o hash não serve como senha
    }

    @Test
    void usuarioNovoNasceCliente_semPermissaoDeAdmin() {
        Usuario salvo = service.save(novo());

        assertEquals(Perfil.CLIENTE, salvo.getPerfil());
        assertFalse(salvo.isAdministrador());
    }

    @Test
    void usuarioComPerfilAdmin_temAcessoAdministrativo() {
        Usuario u = novo();
        u.setPerfil(Perfil.ADMIN);

        assertTrue(ControleAcesso.temAcessoAdministrativo(u));
    }

    @Test
    void sessao_entraESai() {
        SessaoUsuario sessao = new SessaoUsuario();
        assertFalse(sessao.estaLogado());
        assertFalse(sessao.isAdmin());

        Usuario admin = novo();
        admin.setPerfil(Perfil.ADMIN);
        sessao.entrar(admin);
        assertTrue(sessao.estaLogado());
        assertTrue(sessao.isAdmin());

        sessao.sair();
        assertFalse(sessao.estaLogado());
        assertFalse(sessao.isAdmin());
    }
}
