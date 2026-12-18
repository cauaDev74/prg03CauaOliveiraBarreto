package br.com.ifba.prg03cauaoliveirabarreto.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Produto do catálogo. Tabela "produtos" (migration V5); o id vem de PersistenceEntity.
@Entity
@Table(name = "produtos")
@NoArgsConstructor
@Getter
@Setter
public class Produto extends PersistenceEntity {

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 500)
    private String descricao;

    //BigDecimal: dinheiro não pode ter erro de arredondamento (double teria)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    //categoria é só um texto (sem tela nem tabela de categorias)
    @Column(nullable = false, length = 50)
    private String categoria;

    @Column(nullable = false)
    private int estoque;

    public Produto(String nome, String descricao, BigDecimal preco, String categoria, int estoque) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
        this.estoque = estoque;
    }
}
