package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.StatusPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

/** Contrato das operações e regras do domínio de pedidos. */
public interface PedidoIService {

    /** Grava o pedido e dá baixa no estoque, tudo ou nada (recusa se faltar estoque). */
    Pedido finalizar(Usuario usuario, List<ItemPedido> itensDoCarrinho, String enderecoEntrega);

    /** Pedidos do cliente, do mais recente para o mais antigo. */
    List<Pedido> listarDoUsuario(Usuario usuario);

    /** Todos os pedidos (uso do admin), do mais recente para o mais antigo. */
    List<Pedido> listarTodos();

    /** Muda o status; CANCELADO devolve o estoque. Pedido ENTREGUE ou CANCELADO não muda mais. */
    Pedido alterarStatus(Long pedidoId, StatusPedido novoStatus);
}
