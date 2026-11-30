package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.usuario.dao.UsuarioIDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.exception.UsuarioNaoEncontradoException;
import java.util.List;
import java.util.Objects;

/** Regras de negócio de usuário. A infraestrutura é recebida pelo construtor. */
public class UsuarioService implements UsuarioIService {
    private final UsuarioIDao dao;

    /** Cria o serviço usando o DAO informado. */
    public UsuarioService(UsuarioIDao dao) {
        this.dao = Objects.requireNonNull(dao, "DAO é obrigatório");
    }

    /** Valida e salva um novo usuário. */
    @Override
    public Usuario save(Usuario usuario) {
        validarDados(usuario, true);
        validarLoginDisponivel(usuario);
        usuario.setNome(usuario.getNome().trim());
        usuario.setCpf(usuario.getCpf().trim());
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setLogin(usuario.getLogin().trim());
        return dao.save(usuario);
    }

    /** Valida e atualiza os dados de um usuário existente. */
    @Override
    public Usuario update(Usuario usuario) {
        validarDados(usuario, false);
        validarLoginDisponivel(usuario);
        usuario.setNome(usuario.getNome().trim());
        usuario.setCpf(usuario.getCpf().trim());
        usuario.setEmail(usuario.getEmail().trim());
        usuario.setLogin(usuario.getLogin().trim());
        return dao.update(usuario);
    }

    /** Verifica os campos obrigatórios e as regras de nome, CPF e senha. */
    private void validarDados(Usuario u, boolean validarSenha) {
        if (u == null || vazio(u.getNome()) || vazio(u.getCpf()) || vazio(u.getEmail())
                || vazio(u.getLogin()) || (validarSenha && vazio(u.getSenha()))) {
            throw new NegocioException("Preencha todos os campos obrigatórios.");
        }
        if (!ValidarUsuario.cpfValido(u.getCpf())) {
            throw new NegocioException("CPF inválido.");
        }
        if (validarSenha && !ValidarUsuario.senhaForte(u.getSenha())) {
            throw new NegocioException("Senha muito fraca (mínimo 6 caracteres).");
        }
        if (validarSenha && ValidarUsuario.contemPalavraProibida(u.getSenha())) {
            throw new NegocioException("A senha contém uma palavra não permitida.");
        }
        if (ValidarUsuario.contemPalavraProibida(u.getNome())) {
            throw new NegocioException("O nome contém uma palavra não permitida.");
        }
    }

    /** Informa se o valor é nulo, vazio ou contém apenas espaços. */
    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    /** Verifica se o login já está sendo usado por outro usuário. */
    private void validarLoginDisponivel(Usuario usuario) {
        try {
            Usuario existente = dao.findByLogin(usuario.getLogin().trim());
            if (usuario.getId() == null || !usuario.getId().equals(existente.getId())) {
                throw new NegocioException("Este login já está cadastrado.");
            }
        } catch (UsuarioNaoEncontradoException esperado) {
            // Login disponível.
        }
    }

    /** Remove o usuário informado. */
    @Override
    public void delete(Usuario usuario) {
        dao.delete(usuario);
    }

    /** Busca um usuário pelo identificador. */
    @Override
    public Usuario findById(Long id) {
        return dao.findById(id);
    }

    /** Retorna todos os usuários cadastrados. */
    @Override
    public List<Usuario> findAll() {
        return dao.findAll();
    }

    /** Busca usuários pelo nome informado. */
    @Override
    public List<Usuario> findByNome(String termo) {
        return dao.findByNome(termo == null ? "" : termo);
    }

    /** Confere as credenciais do usuário e informa se a autenticação foi bem-sucedida. */
    @Override
    public boolean autenticar(String login, String senha) {
        if (login == null || login.isBlank() || senha == null || senha.isEmpty()) {
            return false;
        }

        try {
            Usuario usuario = dao.findByLogin(login.trim());
            return usuario.autenticar(login.trim(), senha);
        } catch (UsuarioNaoEncontradoException e) {
            return false;
        }
    }
}
