/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package br.com.ifba.prg03cauaoliveirabarreto;

import br.com.ifba.infrastructure.util.FlywayUtil;
import br.com.ifba.prg03cauaoliveirabarreto.view.LoginView;

/**
 *
 * @author Admin
 */
public class Prg03CauaOliveiraBarreto {

    public static void main(String[] args) {
        //1º: o Flyway garante que o banco está atualizado (antes de qualquer tela)
        FlywayUtil.migrar();

        //2º: só depois a aplicação sobe
        java.awt.EventQueue.invokeLater(() -> new LoginView().setVisible(true));
    }
}
