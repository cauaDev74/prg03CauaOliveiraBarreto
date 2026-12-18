package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import java.util.List;

/** Operações de produto que a View pode pedir. */
public interface ProdutoIController {

    Produto save(Produto produto);

    Produto update(Produto produto);

    void delete(Produto produto);

    List<Produto> buscar(String nome, String categoria);

    List<String> categorias();

    Produto ajustarEstoque(Long id, int novoEstoque);
}
