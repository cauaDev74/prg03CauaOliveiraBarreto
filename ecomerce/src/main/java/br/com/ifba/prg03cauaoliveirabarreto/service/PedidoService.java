package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.infrastructure.exception.NegocioException;
import br.com.ifba.prg03cauaoliveirabarreto.entity.ItemPedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Pedido;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Produto;
import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import br.com.ifba.prg03cauaoliveirabarreto.repository.PedidoRepository;
import br.com.ifba.prg03cauaoliveirabarreto.repository.ProdutoRepository;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de negócio de pedido. */
@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoService implements PedidoIService {

    @NonNull
    private final PedidoRepository pedidoRepository;
    @NonNull
    private final ProdutoRepository produtoRepository;

    //@Transactional: se qualquer item falhar (NegocioException), o Spring desfaz tudo,
    //inclusive as baixas de estoque dos itens anteriores.
    @Override
    @Transactional
    public Pedido finalizar(Usuario usuario, List<ItemPedido> itensDoCarrinho, String enderecoEntrega) {
        if (usuario == null) {
            throw new NegocioException("Faça login para finalizar o pedido.");
        }
        if (itensDoCarrinho == null || itensDoCarrinho.isEmpty()) {
            throw new NegocioException("O carrinho está vazio.");
        }
        if (enderecoEntrega == null || enderecoEntrega.isBlank()) {
            throw new NegocioException("Informe o endereço de entrega.");
        }
        Pedido pedido = new Pedido(usuario, enderecoEntrega.trim());
        for (ItemPedido itemCarrinho : itensDoCarrinho) {
            //relê o produto: usa o preço atual do banco, não o que estava na tela
            Produto produto = produtoRepository.findById(itemCarrinho.getProduto().getId())
                    .orElseThrow(() -> new NegocioException("O produto \""
                            + itemCarrinho.getProduto().getNome() + "\" não está mais disponível."));
            if (produtoRepository.baixarEstoque(produto.getId(), itemCarrinho.getQuantidade()) == 0) {
                throw new NegocioException("Estoque insuficiente para \"" + produto.getNome()
                        + "\". Disponível: " + produto.getEstoque() + ".");
            }
            pedido.adicionarItem(new ItemPedido(produto, itemCarrinho.getQuantidade()));
        }
        log.info("Pedido do usuário {} gravado com {} item(ns)", usuario.getLogin(), itensDoCarrinho.size());
        return pedidoRepository.save(pedido);
    }
}
