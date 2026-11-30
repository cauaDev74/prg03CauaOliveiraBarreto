package br.com.ifba;

import br.com.ifba.infrastructure.util.FlywayUtil;
import br.com.ifba.prg03cauaoliveirabarreto.view.LoginView;
import java.awt.EventQueue;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Classe de entrada: sobe o contêiner do Spring e pede a tela inicial.
 * Nenhum {@code new} de DAO, Service ou Controller: o Spring lê os construtores,
 * descobre quem precisa de quem e monta tudo antes da primeira tela abrir.
 */
@SpringBootApplication
public class Prg03CauaOliveiraBarretoApplication {

    public static void main(String[] args) {
        //As migrations rodam antes de qualquer bean que use o banco
        FlywayUtil.migrar();

        //headless(false): é uma aplicação desktop, o Spring precisa saber que haverá interface gráfica
        ConfigurableApplicationContext context =
                new SpringApplicationBuilder(Prg03CauaOliveiraBarretoApplication.class)
                        .headless(false)
                        .run(args);

        //A tela vem pronta do contêiner, com controller, service e dao já dentro
        LoginView login = context.getBean(LoginView.class);
        EventQueue.invokeLater(() -> login.setVisible(true));
    }
}
