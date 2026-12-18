package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.repository.PedidoRepository;
import br.com.ifba.prg03cauaoliveirabarreto.repository.ProdutoRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//Repositórios simulados com Mockito: a regra de estoque é testada sem banco
class PedidoServiceTest {

    private PedidoRepository pedidoRepository;
    private ProdutoRepository produtoRepository;
    private PedidoService service;
    private Produto produto;
    private final Usuario usuario = new Usuario();

    @BeforeEach
    void setup() {
        pedidoRepository = mock(PedidoRepository.class);
        produtoRepository = mock(ProdutoRepository.class);
        service = new PedidoService(pedidoRepository, produtoRepository);
        produto = new Produto("Pneu", "Aro 15", new BigDecimal("300.00"), "Pneus", 5);
        produto.setId(1L);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void finalizar_deveGravarOPedidoEDarBaixaNoEstoque() {
        when(produtoRepository.baixarEstoque(1L, 2)).thenReturn(1);

        Pedido pedido = service.finalizar(usuario, List.of(new ItemPedido(produto, 2)), "Rua A, 10");

        assertEquals(0, new BigDecimal("600.00").compareTo(pedido.getValorTotal()));
        verify(produtoRepository).baixarEstoque(1L, 2);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void finalizar_deveRecusar_quandoNaoHouverEstoqueSuficiente() {
        //0 linhas alteradas = o UPDATE não achou estoque suficiente
        when(produtoRepository.baixarEstoque(1L, 9)).thenReturn(0);

        NegocioException e = assertThrows(NegocioException.class,
                () -> service.finalizar(usuario, List.of(new ItemPedido(produto, 9)), "Rua A, 10"));

        assertTrue(e.getMessage().contains("Estoque insuficiente"));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void finalizar_deveRecusar_carrinhoVazioOuSemEndereco() {
        assertThrows(NegocioException.class, () -> service.finalizar(usuario, List.of(), "Rua A, 10"));
        assertThrows(NegocioException.class,
                () -> service.finalizar(usuario, List.of(new ItemPedido(produto, 1)), "  "));
    }
}
