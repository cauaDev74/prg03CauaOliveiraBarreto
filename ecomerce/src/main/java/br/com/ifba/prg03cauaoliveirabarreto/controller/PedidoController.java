package br.com.ifba.prg03cauaoliveirabarreto.controller;

import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.StatusPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.service.PedidoIService;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

/** Encaminha as solicitações da View ao Service, sem regras de negócio. */
@Controller
@RequiredArgsConstructor
public class PedidoController implements PedidoIController {

    @NonNull
    private final PedidoIService service;

    @Override
    public Pedido finalizar(Usuario usuario, List<ItemPedido> itensDoCarrinho, String enderecoEntrega) {
        return service.finalizar(usuario, itensDoCarrinho, enderecoEntrega);
    }

    @Override
    public List<Pedido> listarDoUsuario(Usuario usuario) {
        return service.listarDoUsuario(usuario);
    }

    @Override
    public List<Pedido> listarTodos() {
        return service.listarTodos();
    }

    @Override
    public Pedido alterarStatus(Long pedidoId, StatusPedido novoStatus) {
        return service.alterarStatus(pedidoId, novoStatus);
    }
}
