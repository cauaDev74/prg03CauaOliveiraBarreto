package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Carrinho em memória (não vai ao banco). Cada SessaoUsuario tem o seu; some ao sair.
//A chave do mapa é o id do produto: adicionar o mesmo produto de novo soma a quantidade.
public class CarrinhoCompras {

    private final Map<Long, ItemPedido> itens = new LinkedHashMap<>();

    public void adicionar(Produto produto, int quantidade) {
        validarQuantidade(quantidade);
        ItemPedido existente = itens.get(produto.getId());
        if (existente == null) {
            itens.put(produto.getId(), new ItemPedido(produto, quantidade));
        } else {
            existente.setQuantidade(existente.getQuantidade() + quantidade);
        }
    }

    public void alterarQuantidade(Long produtoId, int quantidade) {
        validarQuantidade(quantidade);
        ItemPedido item = itens.get(produtoId);
        if (item != null) {
            item.setQuantidade(quantidade);
        }
    }

    public void remover(Long produtoId) {
        itens.remove(produtoId);
    }

    public void limpar() {
        itens.clear();
    }

    public boolean estaVazio() {
        return itens.isEmpty();
    }

    //Cópia da lista: quem chama não mexe nos itens por fora
    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens.values());
    }

    public BigDecimal getTotal() {
        return itens.values().stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void validarQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
    }
}
