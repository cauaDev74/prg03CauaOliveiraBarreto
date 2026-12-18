package br.com.ifba.prg03cauaoliveirabarreto.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Item de um pedido (tabela "itens_pedido", migration V6).
//Também é usado fora do banco: o carrinho em memória guarda ItemPedido sem pedido.
@Entity
@Table(name = "itens_pedido")
@NoArgsConstructor
public class ItemPedido extends PersistenceEntity {

    @Getter
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Getter
    @Setter
    @Column(nullable = false)
    private int quantidade;

    //Preço guardado no item: se o produto mudar de preço depois, o pedido antigo não muda
    @Getter
    @Column(name = "preco_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoUnitario;

    //Lado "dono" da ligação com o pedido (preenchido por Pedido.adicionarItem)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    public ItemPedido(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitario = produto.getPreco();
    }

    void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
