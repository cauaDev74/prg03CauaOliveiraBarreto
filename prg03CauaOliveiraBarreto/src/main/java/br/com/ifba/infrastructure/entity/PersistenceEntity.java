package br.com.ifba.infrastructure.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

//Reúne o que toda entidade tem em comum: o id.
//@MappedSuperclass: não vira tabela, mas o campo desce para a tabela de cada
//entidade que herda desta classe (escreve o id uma vez, vale para todas).
@MappedSuperclass
public abstract class PersistenceEntity {

    //Chave primária gerada pelo banco (coluna identity das migrations)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
