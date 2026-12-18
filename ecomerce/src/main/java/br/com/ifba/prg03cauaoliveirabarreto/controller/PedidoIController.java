package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.StatusPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

/** Operações de pedido que a View pode pedir. */
public interface PedidoIController {

    Pedido finalizar(Usuario usuario, List<ItemPedido> itensDoCarrinho, String enderecoEntrega);

    List<Pedido> listarDoUsuario(Usuario usuario);

    List<Pedido> listarTodos();

    Pedido alterarStatus(Long pedidoId, StatusPedido novoStatus);
}
