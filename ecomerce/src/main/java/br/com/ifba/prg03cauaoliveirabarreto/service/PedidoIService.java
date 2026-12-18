package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import java.util.List;

/** Contrato das operações e regras do domínio de pedidos. */
public interface PedidoIService {

    /** Grava o pedido e dá baixa no estoque, tudo ou nada (recusa se faltar estoque). */
    Pedido finalizar(Usuario usuario, List<ItemPedido> itensDoCarrinho, String enderecoEntrega);
}
