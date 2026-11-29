/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.ifba.prg03cauaoliveirabarreto.entity;
import br.com.ifba.prg03cauaoliveirabarreto.interfaces.Autenticavel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 *
 * @author Admin
 */
//Classe Usuário
//Mapeada como tabela "usuarios" (plural, convenção de nome de tabela no banco)
@Entity
@Table(name = "usuarios")
public class Usuario implements Autenticavel {

    //Chave primária gerada pelo banco (auto-incremento)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Atributos
    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    //unique: espelha a V3 (uk_usuarios_email)
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    //Opcional: espelha a V2 (coluna telefone, aceita NULL)
    @Column(length = 20)
    private String telefone;

    //Atributos de login
    //login é único: é o que identifica o usuário (e o que o equals() compara)
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    @Column(nullable = false)
    private String senha;

    //Construtor


    public Usuario() {

    }

    public Usuario(String nome, String cpf, String login, String email, String senha) {
        this.nome = nome;
        this.cpf = cpf;
        this.login = login;
        this.email = email;
        this.senha = senha;
    }

    //Getters e Setters
    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
    
    //Métodos
    
    //Método da interface java
    @Override
    public boolean autenticar(String login, String senha){
        //Compara os dados e retorna verdadeiro ou falso
        return this.login.equals(login) && this.senha.equals(senha);
    }

    //Método pensado pra ser sobrescrito pelas subclasses (Cliente, Admin).
    //Por padrão, um usuário genérico não tem permissão de administrador.
    public boolean isAdministrador() {
        return false;
    }

    //Dois usuários são "iguais" se têm o mesmo login: é o identificador que o
    //próprio sistema já usa pra autenticar, então faz sentido ser também o que
    //define identidade numa coleção (diferente de nome, que pode se repetir).
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario)) return false;
        Usuario usuario = (Usuario) o;
        return java.util.Objects.equals(login, usuario.login);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(login);
    }
}
