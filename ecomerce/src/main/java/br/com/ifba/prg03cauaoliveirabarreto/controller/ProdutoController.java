package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import br.com.ifba.prg03cauaoliveirabarreto.service.ProdutoIService;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/** Encaminha as solicitações da View ao Service, sem regras de negócio. */
@Controller
@RequiredArgsConstructor
public class ProdutoController implements ProdutoIController {

    @NonNull
    private final ProdutoIService service;

    @Override
    public Produto save(Produto produto) {
        return service.save(produto);
    }

    @Override
    public Produto update(Produto produto) {
        return service.update(produto);
    }

    @Override
    public void delete(Produto produto) {
        service.delete(produto);
    }

    @Override
    public List<Produto> buscar(String nome, String categoria) {
        return service.buscar(nome, categoria);
    }

    @Override
    public List<String> categorias() {
        return service.categorias();
    }

    @Override
    public Produto ajustarEstoque(Long id, int novoEstoque) {
        return service.ajustarEstoque(id, novoEstoque);
    }
}
