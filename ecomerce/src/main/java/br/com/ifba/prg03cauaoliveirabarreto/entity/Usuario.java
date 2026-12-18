/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.prg03cauaoliveirabarreto.entity;
import br.com.ifba.infrastructure.entity.PersistenceEntity;
import br.com.ifba.prg03cauaoliveirabarreto.interfaces.Autenticavel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author Admin
 */
//Classe Usuário
//Mapeada como tabela "usuarios" (plural, convenção de nome de tabela no banco)
@Entity
@Table(name = "usuarios")
//Lombok: construtor vazio (o JPA exige) e construtor com todos os atributos
@NoArgsConstructor
@AllArgsConstructor
//toString, equals e hashCode gerados sem a senha: ela não vaza em log nem entra na comparação.
//Sem @Data: ele colocaria @Setter/@Getter em tudo e o equals com todos os campos, sem controle.
@ToString(exclude = "senha")
@EqualsAndHashCode(exclude = "senha")
//O id vem de PersistenceEntity (herança), não é declarado aqui
public class Usuario extends PersistenceEntity implements Autenticavel {

    //Atributos (getter e setter gerados pelo Lombok, um a um)
    @Getter @Setter
    @Column(nullable = false, length = 100)
    private String nome;

    @Getter @Setter
    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    //unique: espelha a V3 (uk_usuarios_email)
    @Getter @Setter
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    //Opcional: espelha a V2 (coluna telefone, aceita NULL)
    @Getter @Setter
    @Column(length = 20)
    private String telefone;

    //Endereço de entrega (espelha a V4, aceita NULL: o admin não precisa de endereço)
    @Getter @Setter
    @Column(length = 255)
    private String endereco;

    //Perfil de acesso (espelha a V4). Todo usuário novo nasce cliente.
    @Getter @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Perfil perfil = Perfil.CLIENTE;

    //Atributos de login
    //login é único: é o que identifica o usuário
    @Getter @Setter
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Getter @Setter
    @Column(nullable = false)
    private String senha;

    //Construtor sem telefone: continua escrito à mão porque Admin, Cliente e os testes usam
    public Usuario(String nome, String cpf, String login, String email, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.email = email;
        this.senha = senha;
    }

    //Métodos

    //Método da interface java
    @Override
    public boolean autenticar(String login, String senha){
        //Compara os dados e retorna verdadeiro ou falso
        return this.login.equals(login) && this.senha.equals(senha);
    }

    //Quem vem do banco é sempre Usuario (Admin/Cliente não são entidades), então o perfil decide.
    //Admin sobrescreve e continua sempre true.
    public boolean isAdministrador() {
        return perfil == Perfil.ADMIN;
    }
}
