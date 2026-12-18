package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.service.UsuarioIService;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/** Encaminha as solicitações da View ao Service, sem regras de negócio. */
@Controller
//Lombok gera o construtor com os atributos final (o Spring injeta o service por ele)
@RequiredArgsConstructor
public class UsuarioController implements UsuarioIController {
    //@NonNull: o construtor gerado lança NullPointerException se vier null (como o requireNonNull fazia)
    @NonNull
    private final UsuarioIService service;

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

    /** Encaminha a busca por login ao serviço. */
    @Override
    public Usuario findByLogin(String login) {
        return service.findByLogin(login);
    }
}
