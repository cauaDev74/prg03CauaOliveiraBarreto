package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import br.com.ifba.prg03cauaoliveirabarreto.entity.StatusPedido;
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
import static org.mockito.ArgumentMatchers.anyInt;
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

    //Monta um pedido de 2 unidades do produto e o deixa "gravado" no repositório simulado
    private Pedido pedidoGravado(StatusPedido status) {
        Pedido pedido = new Pedido(usuario, "Rua A, 10");
        pedido.adicionarItem(new ItemPedido(produto, 2));
        pedido.setStatus(status);
        when(pedidoRepository.findWithItensById(7L)).thenReturn(Optional.of(pedido));
        return pedido;
    }

    @Test
    void alterarStatus_deveMudarOStatus_semMexerNoEstoque() {
        Pedido pedido = pedidoGravado(StatusPedido.ABERTO);

        service.alterarStatus(7L, StatusPedido.PAGO);

        assertEquals(StatusPedido.PAGO, pedido.getStatus());
        verify(produtoRepository, never()).devolverEstoque(any(), anyInt());
    }

    @Test
    void alterarStatus_cancelar_deveDevolverOEstoqueDosItens() {
        Pedido pedido = pedidoGravado(StatusPedido.PAGO);

        service.alterarStatus(7L, StatusPedido.CANCELADO);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        verify(produtoRepository).devolverEstoque(1L, 2);
    }

    @Test
    void alterarStatus_deveRecusar_pedidoJaCanceladoOuEntregue() {
        pedidoGravado(StatusPedido.CANCELADO);
        //cancelar de novo devolveria o estoque em dobro
        assertThrows(NegocioException.class, () -> service.alterarStatus(7L, StatusPedido.CANCELADO));
        pedidoGravado(StatusPedido.ENTREGUE);
        assertThrows(NegocioException.class, () -> service.alterarStatus(7L, StatusPedido.ABERTO));
        verify(produtoRepository, never()).devolverEstoque(any(), anyInt());
    }

    @Test
    void alterarStatus_deveRecusar_pedidoInexistente() {
        when(pedidoRepository.findWithItensById(99L)).thenReturn(Optional.empty());

        assertThrows(NegocioException.class, () -> service.alterarStatus(99L, StatusPedido.PAGO));
    }

    @Test
    void listarDoUsuario_deveExigirUsuarioLogado() {
        assertThrows(NegocioException.class, () -> service.listarDoUsuario(null));
    }

    @Test
    void finalizar_deveRecusar_carrinhoVazioOuSemEndereco() {
        assertThrows(NegocioException.class, () -> service.finalizar(usuario, List.of(), "Rua A, 10"));
        assertThrows(NegocioException.class,
                () -> service.finalizar(usuario, List.of(new ItemPedido(produto, 1)), "  "));
    }
}
