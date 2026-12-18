package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import java.util.List;

/** Contrato das operações e regras do domínio de produtos. */
public interface ProdutoIService {

    /** Cadastra um novo produto. */
    Produto save(Produto produto);

    /** Atualiza nome, descrição, preço e categoria (o estoque só muda por ajustarEstoque). */
    Produto update(Produto produto);

    /** Remove o produto (recusa se ele já aparece em algum pedido). */
    void delete(Produto produto);

    /** Busca por parte do nome e categoria (vazio = todas). */
    List<Produto> buscar(String nome, String categoria);

    /** Categorias já cadastradas. */
    List<String> categorias();

    /** Define o novo estoque do produto. */
    Produto ajustarEstoque(Long id, int novoEstoque);
}
