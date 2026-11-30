package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.service.UsuarioIService;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Controller;

/** Encaminha as solicitações da View ao Service, sem regras de negócio. */
@Controller
public class UsuarioController implements UsuarioIController {
    private final UsuarioIService service;

    /** Cria o controller usando o serviço informado. */
    public UsuarioController(UsuarioIService service) {
        this.service = Objects.requireNonNull(service);
    }

    /** Encaminha o cadastro do usuário ao serviço. */
    @Override
    public Usuario save(Usuario usuario) {
        return service.save(usuario);
    }

    /** Encaminha a atualização do usuário ao serviço. */
    @Override
    public Usuario update(Usuario usuario) {
        return service.update(usuario);
    }

    /** Encaminha a remoção do usuário ao serviço. */
    @Override
    public void delete(Usuario usuario) {
        service.delete(usuario);
    }

    /** Encaminha a busca por id ao serviço. */
    @Override
    public Usuario findById(Long id) {
        return service.findById(id);
    }

    /** Encaminha a busca de todos os usuários ao serviço. */
    @Override
    public List<Usuario> findAll() {
        return service.findAll();
    }

    /** Encaminha a busca por nome ao serviço. */
    @Override
    public List<Usuario> findByNome(String termo) {
        return service.findByNome(termo);
    }

    /** Encaminha a autenticação ao serviço. */
    @Override
    public boolean autenticar(String login, String senha) {
        return service.autenticar(login, senha);
    }
}
