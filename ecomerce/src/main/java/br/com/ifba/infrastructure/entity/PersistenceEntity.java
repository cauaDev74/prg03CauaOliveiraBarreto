package br.com.ifba.infrastructure.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

//Reúne o que toda entidade tem em comum: o id.
//@MappedSuperclass: não vira tabela, mas o campo desce para a tabela de cada
//entidade que herda desta classe (escreve o id uma vez, vale para todas).
@MappedSuperclass
public abstract class PersistenceEntity {

    //Chave primária gerada pelo banco (coluna identity das migrations).
    //A atividade pede só @Getter no id, mas o @Setter fica: o FakeUsuarioDao e o
    //UsuarioServiceTest chamam setId() e a suíte de testes não pode ser alterada (Task 03).
    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
