package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CarrinhoComprasTest {

    private CarrinhoCompras carrinho;
    private Produto produto;

    @BeforeEach
    void setup() {
        carrinho = new CarrinhoCompras();
        produto = new Produto("Filtro", "Filtro de óleo", new BigDecimal("40.00"), "Filtros", 10);
        produto.setId(1L);
    }

    @Test
    void adicionar_omesmoProdutoDuasVezes_deveSomarAQuantidade() {
        carrinho.adicionar(produto, 1);
        carrinho.adicionar(produto, 2);

        assertEquals(1, carrinho.getItens().size());
        assertEquals(3, carrinho.getItens().get(0).getQuantidade());
        assertEquals(0, new BigDecimal("120.00").compareTo(carrinho.getTotal()));
    }

    @Test
    void alterarQuantidadeERemover_devemAtualizarOCarrinho() {
        carrinho.adicionar(produto, 1);

        carrinho.alterarQuantidade(1L, 5);
        assertEquals(0, new BigDecimal("200.00").compareTo(carrinho.getTotal()));

        carrinho.remover(1L);
        assertTrue(carrinho.estaVazio());
    }

    @Test
    void adicionar_deveRecusarQuantidadeZeroOuNegativa() {
        assertThrows(NegocioException.class, () -> carrinho.adicionar(produto, 0));
    }
}
