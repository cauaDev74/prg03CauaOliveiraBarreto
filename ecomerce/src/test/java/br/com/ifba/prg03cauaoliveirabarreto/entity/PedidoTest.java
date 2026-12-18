package br.com.ifba.prg03cauaoliveirabarreto.entity;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Usuario criarUsuario() {
        Usuario usuario = new Usuario();
        usuario.setNome("Cauã");
        usuario.setLogin("caua");
        usuario.setSenha("1234");
        return usuario;
    }

    private Pedido criarPedido() {
        return new Pedido(criarUsuario(), "Rua A, 10");
    }

    private Produto criarProduto(String preco) {
        return new Produto("Óleo 5W30", "Óleo sintético", new BigDecimal(preco), "Lubrificantes", 10);
    }

    @Test
    void pedidoRecemCriado_deveNascerComStatusAberto() {
        assertEquals(StatusPedido.ABERTO, criarPedido().getStatus());
    }

    @Test
    void adicionarItem_deveAumentarOTamanhoDaLista() {
        Pedido pedido = criarPedido();

        assertEquals(0, pedido.getItens().size());

        pedido.adicionarItem(new ItemPedido(criarProduto("60.00"), 2));

        assertEquals(1, pedido.getItens().size());
    }

    @Test
    void getUsuario_deveRetornarOObjetoRelacionadoPeloGetter() {
        Usuario usuario = criarUsuario();
        Pedido pedido = new Pedido(usuario, "Rua A, 10");

        assertEquals(usuario, pedido.getUsuario());
    }

    @Test
    void getItens_naoDeveExporALitaInternaDoPedido() {
        Pedido pedido = criarPedido();
        pedido.adicionarItem(new ItemPedido(criarProduto("60.00"), 1));

        //Tenta alterar a lista retornada pelo getter
        pedido.getItens().clear();

        //A lista interna do pedido não pode ter sido afetada
        assertEquals(1, pedido.getItens().size());
    }

    @Test
    void adicionarItem_deveLancarExcecao_quandoItemForNulo() {
        assertThrows(IllegalArgumentException.class, () -> criarPedido().adicionarItem(null));
    }

    @Test
    void getValorTotal_deveSomarOsSubtotaisDosItens() {
        Pedido pedido = criarPedido();
        pedido.adicionarItem(new ItemPedido(criarProduto("60.00"), 2));
        pedido.adicionarItem(new ItemPedido(criarProduto("10.50"), 1));

        assertEquals(0, new BigDecimal("130.50").compareTo(pedido.getValorTotal()));
    }
}
