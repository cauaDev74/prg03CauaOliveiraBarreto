package br.com.ifba.prg03cauaoliveirabarreto.service;

import br.com.ifba.prg03cauaoliveirabarreto.entity.Usuario;
import org.springframework.stereotype.Component;

//Guarda quem está logado. É singleton do Spring: todas as telas enxergam a mesma sessão.
@Component
public class SessaoUsuario {

    private Usuario usuarioLogado;

    //Carrinho ligado à sessão: cada login começa com ele vazio (sair() esvazia)
    private final CarrinhoCompras carrinho = new CarrinhoCompras();

    public void entrar(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    //logout: esquece o usuário
    public void sair() {
        this.usuarioLogado = null;
        this.carrinho.limpar();
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public CarrinhoCompras getCarrinho() {
        return carrinho;
    }

    public boolean estaLogado() {
        return usuarioLogado != null;
    }

    public boolean isAdmin() {
        return usuarioLogado != null && usuarioLogado.isAdministrador();
    }
}
