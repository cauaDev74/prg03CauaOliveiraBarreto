package br.com.ifba.prg03cauaoliveirabarreto.entity;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ItemPedidoTest {

    private Produto criarProduto(String preco) {
        return new Produto("Produto", "Descrição", new BigDecimal(preco), "Peças", 10);
    }

    @Test
    void construtor_devePreencherPrecoUnitario_apartirDoPrecoDoProduto() {
        ItemPedido item = new ItemPedido(criarProduto("45.90"), 3);

        assertEquals(new BigDecimal("45.90"), item.getPrecoUnitario());
    }

    @Test
    void getProduto_deveRetornarOObjetoRelacionadoPeloGetter() {
        Produto produto = criarProduto("120.00");

        ItemPedido item = new ItemPedido(produto, 1);

        assertEquals(produto, item.getProduto());
    }

    @Test
    void getSubtotal_deveMultiplicarQuantidadePeloPrecoUnitario() {
        ItemPedido item = new ItemPedido(criarProduto("25.00"), 4);

        assertEquals(0, new BigDecimal("100.00").compareTo(item.getSubtotal()));
    }
}
