package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.dao.UsuarioIDao;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.exception.UsuarioNaoEncontradoException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** DAO em memória para testar regras sem EntityManager ou banco. */
class FakeUsuarioDao implements UsuarioIDao {
    private final List<Usuario> usuarios = new ArrayList<>();
    private final AtomicLong ids = new AtomicLong(1);

    /** Atribui um ID e adiciona o usuário à lista em memória. */
    @Override
    public Usuario save(Usuario usuario) {
        usuario.setId(ids.getAndIncrement());
        usuarios.add(usuario);
        return usuario;
    }

    /** Substitui o usuário existente com o mesmo ID. */
    @Override
    public Usuario update(Usuario usuario) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId().equals(usuario.getId())) {
                usuarios.set(i, usuario);
                return usuario;
            }
        }

        throw new UsuarioNaoEncontradoException(String.valueOf(usuario.getId()));
    }

    /** Remove da lista o usuário que possui o mesmo ID. */
    @Override
    public void delete(Usuario usuario) {
        usuarios.removeIf(
                existente -> existente.getId().equals(usuario.getId())
        );
    }

    /** Retorna o usuário com o ID informado ou null se não existir. */
    @Override
    public Usuario findById(Long id) {
        return usuarios.stream()
                .filter(usuario -> usuario.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /** Retorna uma cópia da lista para evitar alterações externas. */
    @Override
    public List<Usuario> findAll() {
        return new ArrayList<>(usuarios);
    }

    /** Procura um usuário pelo login ou lança exceção se não for encontrado. */
    @Override
    public Usuario findByLogin(String login) {
        return usuarios.stream()
                .filter(usuario -> usuario.getLogin().equals(login))
                .findFirst()
                .orElseThrow(() -> new UsuarioNaoEncontradoException(login));
    }

    /** Retorna os usuários cujo nome contém o termo informado. */
    @Override
    public List<Usuario> findByNome(String termo) {
        String termoBusca = termo == null ? "" : termo.toLowerCase();
        return usuarios.stream()
                .filter(usuario -> usuario.getNome().toLowerCase().contains(termoBusca))
                .toList();
    }
}
