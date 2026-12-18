package br.com.ifba.prg03cauaoliveirabarreto.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Pedido do cliente (tabela "pedidos", migration V6).
@Entity
@Table(name = "pedidos")
@NoArgsConstructor
public class Pedido extends PersistenceEntity {

    @Getter
    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime data;

    @Getter
    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusPedido status;

    @Getter
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    //Endereço confirmado na hora de finalizar (pode ser diferente do cadastro)
    @Getter
    @Column(name = "endereco_entrega", nullable = false, length = 255)
    private String enderecoEntrega;

    //cascade ALL: gravar o pedido grava os itens junto
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido(Usuario usuario, String enderecoEntrega) {
        this.usuario = usuario;
        this.enderecoEntrega = enderecoEntrega;
        this.status = StatusPedido.ABERTO;
        this.data = LocalDateTime.now();
    }

    //Adiciona um item à lista sem expor a lista original para fora da classe
    public void adicionarItem(ItemPedido item) {
        if (item == null) {
            throw new IllegalArgumentException("O item não pode ser nulo.");
        }
        item.setPedido(this);
        this.itens.add(item);
    }

    //Retorna uma cópia da lista, para que ninguém consiga alterar
    //os itens do pedido diretamente por fora da classe
    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    public BigDecimal getValorTotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
